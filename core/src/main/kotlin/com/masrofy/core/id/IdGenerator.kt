package com.masrofy.core.id

import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

/**
 * 5-Part Composite Stable ID System (Rule 26 & Rule 27):
 * Format: "$prefix-$VERSION_TAG-$timestampHex-$hash-$uuidShort"
 *
 * 1. PREFIX: Self-describing entity type (PRF, EXP, CAT, TMP)
 * 2. VERSION_TAG: Format generation version (v1)
 * 3. timestampHex: Approximate creation time in hex
 * 4. hash: 8-char hex derived from semantic content (name, amount, timestamp) for semantic duplicate detection
 * 5. uuidShort: 8-char random chunk to guarantee uniqueness
 */
object IdGenerator {
    const val VERSION_TAG = "v1"

    const val PREFIX_PROFILE = "PRF"
    const val PREFIX_EXPENSE = "EXP"
    const val PREFIX_CATEGORY = "CAT"
    const val PREFIX_TEMPLATE = "TMP"
    const val PREFIX_PERSON = "PER"

    /**
     * Generates a composite self-describing stable ID for a Person Tag.
     */
    fun generatePersonTagId(
        name: String,
        timestamp: Instant = Instant.now(),
    ): String {
        val semantic = name.trim().lowercase()
        return buildCompositeId(PREFIX_PERSON, semantic, timestamp)
    }

    /**
     * Generates a composite self-describing stable ID for a Profile.
     */
    fun generateProfileId(
        name: String,
        colorHex: String? = null,
        timestamp: Instant = Instant.now(),
    ): String {
        val semantic = "${name.trim().lowercase()}_${colorHex?.trim()?.lowercase().orEmpty()}"
        return buildCompositeId(PREFIX_PROFILE, semantic, timestamp)
    }

    /**
     * Generates a composite self-describing stable ID for an Expense.
     */
    fun generateExpenseId(
        amount: Double,
        category: String,
        note: String? = null,
        timestamp: Instant = Instant.now(),
    ): String {
        val semantic = "${timestamp.toEpochMilli()}_${amount}_${category.trim().lowercase()}_${note?.trim()?.lowercase().orEmpty()}"
        return buildCompositeId(PREFIX_EXPENSE, semantic, timestamp)
    }

    /**
     * Generates a composite self-describing stable ID for a Category.
     */
    fun generateCategoryId(
        name: String,
        timestamp: Instant = Instant.now(),
    ): String {
        val semantic = name.trim().lowercase()
        return buildCompositeId(PREFIX_CATEGORY, semantic, timestamp)
    }

    /**
     * Generates a composite self-describing stable ID for a Template.
     */
    fun generateTemplateId(
        name: String,
        columns: List<String>,
        timestamp: Instant = Instant.now(),
    ): String {
        val semantic = "${name.trim().lowercase()}_${columns.joinToString(",") { it.trim().lowercase() }}"
        return buildCompositeId(PREFIX_TEMPLATE, semantic, timestamp)
    }

    /**
     * Fast raw UUID for scenarios requiring absolute immediate distinct separation (Rule 28).
     */
    fun generateRawUniqueId(): String = UUID.randomUUID().toString()

    /**
     * Validates whether an ID matches the strict 5-part composite specification (Rule 27).
     */
    fun isValidId(id: String, expectedPrefix: String? = null): Boolean {
        if (id.isBlank()) return false
        val prefixPart = expectedPrefix ?: "[A-Z]{3}"
        val regex = Regex("^$prefixPart-$VERSION_TAG-[0-9a-fA-F]+-[0-9a-fA-F]{8}-[0-9a-fA-F]{8}$")
        return regex.matches(id)
    }

    /**
     * Extracts semantic hash from a valid 5-part composite ID.
     */
    fun extractSemanticHash(id: String): String? {
        val parts = id.split('-')
        return if (parts.size >= 5) parts[3] else null
    }

    private fun buildCompositeId(prefix: String, semanticContent: String, timestamp: Instant): String {
        val timestampHex = java.lang.Long.toHexString(timestamp.epochSecond)
        val hash = md5Hex(semanticContent).take(8)
        val uuidShort = UUID.randomUUID().toString().replace("-", "").take(8)
        return "$prefix-$VERSION_TAG-$timestampHex-$hash-$uuidShort"
    }

    private fun md5Hex(content: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(content.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
