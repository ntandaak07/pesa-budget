package dev.ntanda.pesabudget.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.ntanda.pesabudget.data.PesaDb
import dev.ntanda.pesabudget.data.Repository
import dev.ntanda.pesabudget.domain.Category
import dev.ntanda.pesabudget.domain.Entry
import dev.ntanda.pesabudget.domain.MonthReport
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val month: YearMonth,
    val entries: List<Entry>,
    val budgets: Map<Category, Long>,
    val report: MonthReport,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(PesaDb.get(app))
    private val month = MutableStateFlow(YearMonth.now())

    val state: StateFlow<UiState> = month.flatMapLatest { m ->
        combine(repo.entries(m), repo.budgets(m)) { entries, budgets ->
            UiState(m, entries, budgets, MonthReport.build(m, entries, budgets, LocalDate.now()))
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        YearMonth.now().let { UiState(it, emptyList(), emptyMap(), MonthReport.build(it, emptyList(), emptyMap(), LocalDate.now())) },
    )

    fun previousMonth() { month.value = month.value.minusMonths(1) }
    fun nextMonth() { month.value = month.value.plusMonths(1) }

    fun add(amount: Long, category: Category, note: String, date: LocalDate) = viewModelScope.launch {
        repo.add(amount, category, note, date)
    }

    fun delete(id: Long) = viewModelScope.launch { repo.delete(id) }

    fun setBudget(category: Category, amount: Long?) = viewModelScope.launch {
        repo.setBudget(month.value, category, amount)
    }

    fun copyLastMonth(onDone: (Int) -> Unit) = viewModelScope.launch {
        onDone(repo.copyBudgetsFromPrevious(month.value))
    }
}
