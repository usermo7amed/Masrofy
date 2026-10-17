package com.masrofy.app.di

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.usecase.AddCategoryUseCase
import com.masrofy.core.usecase.AddExpenseUseCase
import com.masrofy.core.usecase.DeleteExpenseUseCase
import com.masrofy.core.usecase.RemoveCategoryUseCase
import com.masrofy.core.usecase.SetAvailableBalanceUseCase
import com.masrofy.core.usecase.SetBalanceModeUseCase
import com.masrofy.core.usecase.SetCategoryBudgetUseCase
import com.masrofy.core.usecase.SetMonthlyBudgetUseCase
import com.masrofy.core.usecase.SetOnboardingCompletedUseCase
import com.masrofy.core.usecase.SetThemeUseCase
import com.masrofy.core.usecase.StartBudgetCycleUseCase
import com.masrofy.core.usecase.UpdateExpenseUseCase

/**
 * مجموعة UseCases المحقونة لكل ViewModel — مكافئ @ViewModelScoped.
 *
 * Constructor Injection نظيف: جميع dependencies تأتي من الخارج،
 * مما يجعل الاختبار سهلاً بـ Fake/Mock Repository.
 */
data class ViewModelUseCases(
    val addExpense: AddExpenseUseCase,
    val updateExpense: UpdateExpenseUseCase,
    val deleteExpense: DeleteExpenseUseCase,
    val removeCategory: RemoveCategoryUseCase,
    val addCategory: AddCategoryUseCase,
    val setMonthlyBudget: SetMonthlyBudgetUseCase,
    val setCategoryBudget: SetCategoryBudgetUseCase,
    val startBudgetCycle: StartBudgetCycleUseCase,
    val setTheme: SetThemeUseCase,
    val setBalanceMode: SetBalanceModeUseCase,
    val setAvailableBalance: SetAvailableBalanceUseCase,
    val setOnboardingCompleted: SetOnboardingCompletedUseCase,
) {
    constructor(repository: MasrofyRepository) : this(
        addExpense = AddExpenseUseCase(repository),
        updateExpense = UpdateExpenseUseCase(repository),
        deleteExpense = DeleteExpenseUseCase(repository),
        removeCategory = RemoveCategoryUseCase(repository),
        addCategory = AddCategoryUseCase(repository),
        setMonthlyBudget = SetMonthlyBudgetUseCase(repository),
        setCategoryBudget = SetCategoryBudgetUseCase(repository),
        startBudgetCycle = StartBudgetCycleUseCase(repository),
        setTheme = SetThemeUseCase(repository),
        setBalanceMode = SetBalanceModeUseCase(repository),
        setAvailableBalance = SetAvailableBalanceUseCase(repository),
        setOnboardingCompleted = SetOnboardingCompletedUseCase(repository),
    )
}
