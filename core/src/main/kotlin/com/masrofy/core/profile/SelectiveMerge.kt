package com.masrofy.core.profile

import com.masrofy.core.domain.StateValidator
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import kotlinx.collections.immutable.toImmutableList

/**
 * Granular merge decisions for conflicting or incoming elements (Rule 8).
 */
sealed interface MergeDecision {
    /** Keep the target profile's existing item */
    data object UseTarget : MergeDecision
    /** Use the incoming source item */
    data object UseSource : MergeDecision
    /** Treat as a brand new item with a guaranteed unique ID (Rule 28) */
    data object CreateNew : MergeDecision
    /** Skip this element completely */
    data object Skip : MergeDecision
}

/**
 * Selective and Smart Merge Engine for Profiles (Rule 7 & Rule 8).
 * Builds an ID remapping dictionary to ensure all child references (expenses)
 * point to resolved parent entities (categories) without creating orphaned references.
 */
object ProfileMerger {
    const val FALLBACK_CATEGORY = "غير مصنف"

    /**
     * Merges a source state into a target state safely.
     *
     * @param target The destination state.
     * @param source The incoming data bundle state.
     * @param categoryDecisions Optional specific user decisions per category name.
     */
    fun merge(
        target: MasrofyState,
        source: MasrofyState,
        categoryDecisions: Map<String, MergeDecision> = emptyMap(),
    ): MasrofyState {
        // Step 1: Build Category ID Remapping Map (Rule 7)
        val categoryRemap = mutableMapOf<String, String>()
        val targetCategoriesSet = target.categories.map { it.trim().lowercase() }.toSet()
        val mergedCategories = target.categories.toMutableList()

        for (sourceCat in source.categories) {
            val decision = categoryDecisions[sourceCat]
            when (decision) {
                is MergeDecision.UseTarget -> {
                    // Match with existing target category if available, or keep as is
                    val matchedTarget = target.categories.firstOrNull { it.trim().equals(sourceCat.trim(), ignoreCase = true) }
                        ?: sourceCat
                    categoryRemap[sourceCat] = matchedTarget
                }
                is MergeDecision.UseSource, null -> {
                    // Smart Merge (Default): match by name or add new
                    val matchedTarget = target.categories.firstOrNull { it.trim().equals(sourceCat.trim(), ignoreCase = true) }
                    if (matchedTarget != null) {
                        categoryRemap[sourceCat] = matchedTarget
                    } else {
                        categoryRemap[sourceCat] = sourceCat
                        if (sourceCat !in mergedCategories) {
                            mergedCategories.add(sourceCat)
                        }
                    }
                }
                is MergeDecision.CreateNew -> {
                    // Create distinctly named category
                    val newName = if (sourceCat.trim().lowercase() in targetCategoriesSet) {
                        "${sourceCat} (مستورد)"
                    } else {
                        sourceCat
                    }
                    categoryRemap[sourceCat] = newName
                    if (newName !in mergedCategories) {
                        mergedCategories.add(newName)
                    }
                }
                is MergeDecision.Skip -> {
                    categoryRemap[sourceCat] = FALLBACK_CATEGORY
                    if (FALLBACK_CATEGORY !in mergedCategories) {
                        mergedCategories.add(FALLBACK_CATEGORY)
                    }
                }
            }
        }

        // Step 2: Merge and Remap Person Tags
        val personTagRemap = mutableMapOf<String, String>()
        val mergedPersonTags = target.personTags.toMutableList()
        val existingTargetTagIds = target.personTags.map { it.id }.toSet()

        for (sourceTag in source.personTags) {
            val matchedTarget = target.personTags.firstOrNull {
                it.id == sourceTag.id || it.name.trim().equals(sourceTag.name.trim(), ignoreCase = true)
            }
            if (matchedTarget != null) {
                personTagRemap[sourceTag.id] = matchedTarget.id
            } else {
                val resolvedId = if (sourceTag.id in existingTargetTagIds) {
                    IdGenerator.generatePersonTagId(sourceTag.name)
                } else {
                    sourceTag.id
                }
                val newTag = sourceTag.copy(id = resolvedId)
                personTagRemap[sourceTag.id] = resolvedId
                mergedPersonTags.add(newTag)
            }
        }

        // Step 3: Merge and Remap Expenses (Rule 7 & Rule 24)
        val existingSignatures = target.expenses.map { expenseSignature(it) }.toSet()
        val existingIds = target.expenses.map { it.id }.toSet()

        val remappedExpenses = mutableListOf<Expense>()
        for (expense in source.expenses) {
            val resolvedCategory = categoryRemap[expense.category] ?: FALLBACK_CATEGORY
            val resolvedId = if (expense.id in existingIds) {
                IdGenerator.generateExpenseId(expense.amount, resolvedCategory, expense.note, expense.createdAt)
            } else {
                expense.id
            }
            val resolvedPersonId = expense.personId?.let { personTagRemap[it] ?: it }

            val remapped = expense.copy(
                id = resolvedId,
                category = resolvedCategory,
                personId = resolvedPersonId,
            )

            // Deduplicate if identical signature already exists
            if (expenseSignature(remapped) !in existingSignatures) {
                remappedExpenses.add(remapped)
            }
        }

        val allExpenses = remappedExpenses + target.expenses

        // Step 4: Merge Budgets
        val mergedBudgets = target.settings.categoryBudgets.toMutableMap()
        for ((cat, amount) in source.settings.categoryBudgets) {
            val remappedCat = categoryRemap[cat] ?: cat
            if (remappedCat !in mergedBudgets && remappedCat in mergedCategories) {
                mergedBudgets[remappedCat] = amount
            }
        }

        val updatedSettings = target.settings.copy(
            categoryBudgets = mergedBudgets.filterKeys(mergedCategories::contains),
        )

        return StateValidator.validate(
            target.copy(
                categories = mergedCategories.distinct().toImmutableList(),
                expenses = allExpenses.toImmutableList(),
                settings = updatedSettings,
                personTags = mergedPersonTags.distinctBy { it.id }.toImmutableList(),
            ),
        )
    }

    private fun expenseSignature(e: Expense): String =
        "${e.createdAt.toEpochMilli()}_${e.amount}_${e.category.trim().lowercase()}_${e.note?.trim().orEmpty()}"
}
