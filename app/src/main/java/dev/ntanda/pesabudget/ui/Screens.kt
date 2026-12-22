package dev.ntanda.pesabudget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.ntanda.pesabudget.domain.BudgetStatus
import dev.ntanda.pesabudget.domain.Category
import dev.ntanda.pesabudget.domain.CategoryRow
import dev.ntanda.pesabudget.domain.Entry
import dev.ntanda.pesabudget.domain.Kind
import dev.ntanda.pesabudget.domain.Money
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dayFormat = DateTimeFormatter.ofPattern("EEE d MMM")

@Composable
fun OverviewScreen(state: UiState, padding: PaddingValues) {
    val r = state.report
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Hero(r) }
        if (state.shop.isNotEmpty()) {
            item { ShoppingCard(state) }
        }
        if (r.overBudget.isNotEmpty()) {
            item {
                Text(
                    "Over budget: " + r.overBudget.joinToString { it.category.label },
                    color = Bad,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        item {
            Text(
                "Spending by category",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (r.rows.isEmpty()) {
                        Text("Nothing spent yet this month. Add an expense with the + button.", style = MaterialTheme.typography.bodyMedium)
                    }
                    r.rows.forEach { CategoryProgress(it) }
                }
            }
        }
    }
}

@Composable
private fun Hero(r: dev.ntanda.pesabudget.domain.MonthReport) {
    val onHero = Color.White
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(Color(0xFFF76B1C), Color(0xFFD9480F))))
            .padding(20.dp)
    ) {
        Text("Left this month", style = MaterialTheme.typography.labelLarge, color = onHero.copy(alpha = 0.85f))
        Text(
            Money.format(r.net),
            style = MaterialTheme.typography.headlineLarge.merge(Figures),
            fontWeight = FontWeight.ExtraBold,
            color = onHero,
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            HeroFigure("In", Money.format(r.income))
            HeroFigure("Out", Money.format(r.spent))
            HeroFigure("Budget", if (r.totalBudget > 0) Money.format(r.totalBudget) else "—")
        }
        r.dailyAllowance?.let {
            Spacer(Modifier.height(14.dp))
            Text(
                "${Money.format(it)} a day left to spend",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = onHero,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(onHero.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun HeroFigure(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.bodyMedium.merge(Figures), fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun ShoppingCard(state: UiState) {
    val s = state.shopSummary
    val homeRow = state.report.rows.firstOrNull { it.category == Category.HOME_SETUP }
    val over = s.overBudgetBy(homeRow?.spent ?: 0, state.budgets[Category.HOME_SETUP])
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Shopping list", style = MaterialTheme.typography.labelLarge)
            Text(
                if (s.toBuy == 0) "All ${s.bought} bought"
                else "${s.toBuy} to buy" + if (s.stillNeeded > 0) ", about ${Money.format(s.stillNeeded)}" else "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (s.bought > 0 && s.toBuy > 0) {
                Text("${s.bought} bought for ${Money.format(s.spent)}", style = MaterialTheme.typography.bodySmall)
            }
            over?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Buying the rest goes about ${Money.format(it)} over your Home setup budget.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warn,
                )
            }
        }
    }
}

@Composable
private fun CategoryProgress(row: CategoryRow) {
    val color = when (row.status) {
        BudgetStatus.OVER -> Bad
        BudgetStatus.NEAR_LIMIT -> Warn
        BudgetStatus.ON_TRACK -> Good
        BudgetStatus.NO_BUDGET -> MaterialTheme.colorScheme.outline
    }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(row.category.label, style = MaterialTheme.typography.titleSmall)
            Text(
                if (row.budget != null) "${Money.format(row.spent)} of ${Money.format(row.budget)}" else Money.format(row.spent),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { row.used.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        row.remaining?.let {
            Text(
                if (it >= 0) "${Money.format(it)} left" else "${Money.format(-it)} over",
                style = MaterialTheme.typography.labelSmall,
                color = color,
            )
        }
    }
}

@Composable
fun EntriesScreen(state: UiState, padding: PaddingValues, onEdit: (Entry) -> Unit, onDelete: (Entry) -> Unit) {
    var confirm by remember { mutableStateOf<Entry?>(null) }
    if (state.entries.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Text("No entries this month.")
        }
        return
    }
    val byDay = state.entries.groupBy { it.date }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)) {
        byDay.forEach { (day, entries) ->
            item(key = "day-$day") {
                Text(
                    day.format(dayFormat),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            items(entries, key = { it.id }) { e ->
                Row(
                    Modifier.fillMaxWidth().clickable { onEdit(e) }.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(e.category.label, fontWeight = FontWeight.Medium)
                        if (e.note.isNotBlank()) {
                            Text(e.note, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text(
                        (if (e.kind == Kind.INCOME) "+" else "−") + Money.format(e.amount),
                        color = if (e.kind == Kind.INCOME) Good else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(onClick = { confirm = e }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            item(key = "div-$day") { HorizontalDivider() }
        }
    }
    confirm?.let { e ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text("Delete this entry?") },
            text = { Text("${e.category.label}, ${Money.format(e.amount)} on ${e.date.format(dayFormat)}") },
            confirmButton = { TextButton(onClick = { onDelete(e); confirm = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Keep") } },
        )
    }
}

@Composable
fun BudgetsScreen(
    state: UiState,
    padding: PaddingValues,
    onSet: (Category, Long?) -> Unit,
    onCopyLastMonth: () -> Unit,
) {
    var editing by remember { mutableStateOf<Category?>(null) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
        item {
            Text(
                "Set a limit for each kind of spending. Tap a category to change it.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onCopyLastMonth) { Text("Copy last month's budgets") }
            Spacer(Modifier.height(8.dp))
        }
        items(Category.of(Kind.EXPENSE), key = { it }) { c ->
            val limit = state.budgets[c]
            Row(
                Modifier.fillMaxWidth().clickable { editing = c }.padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(c.label, style = MaterialTheme.typography.bodyLarge)
                Text(
                    limit?.let(Money::format) ?: "No limit",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (limit != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (limit != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
    editing?.let { c ->
        AmountDialog(
            title = "${c.label} budget",
            initial = state.budgets[c],
            allowClear = true,
            onDismiss = { editing = null },
            onSave = { onSet(c, it); editing = null },
        )
    }
}

@Composable
fun AmountDialog(title: String, initial: Long?, allowClear: Boolean, onDismiss: () -> Unit, onSave: (Long?) -> Unit) {
    var text by remember { mutableStateOf(initial?.toString() ?: "") }
    val parsed = Money.parse(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Amount (UGX)") },
                supportingText = { Text(parsed?.let(Money::format) ?: "e.g. 150000, 150k or 1.2m") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
        },
        confirmButton = { TextButton(onClick = { onSave(parsed) }, enabled = parsed != null) { Text("Save") } },
        dismissButton = {
            Row {
                if (allowClear && initial != null) TextButton(onClick = { onSave(null) }) { Text("Remove") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEntryDialog(initial: Entry? = null, onDismiss: () -> Unit, onSave: (Long, Category, String, LocalDate) -> Unit) {
    var kind by remember { mutableStateOf(initial?.kind ?: Kind.EXPENSE) }
    var category by remember { mutableStateOf(initial?.category ?: Category.FOOD) }
    var amount by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: LocalDate.now()) }
    var picking by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val parsed = Money.parse(amount)
    val amountFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (initial == null) amountFocus.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text((if (initial != null) "Edit " else "Add ") + if (kind == Kind.EXPENSE) "expense" else "income") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Kind.EXPENSE, Kind.INCOME).forEach { k ->
                        FilterChip(
                            selected = kind == k,
                            onClick = { kind = k; category = Category.of(k).first() },
                            label = { Text(if (k == Kind.EXPENSE) "Expense" else "Income") },
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (UGX)") },
                    supportingText = { Text(parsed?.let(Money::format) ?: "e.g. 12500 or 12.5k") },
                    singleLine = true,
                    modifier = Modifier.focusRequester(amountFocus),
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                ChipGrid(Category.of(kind), category) { category = it }
                OutlinedTextField(value = note, onValueChange = { note = it.take(80) }, label = { Text("Note (optional)") }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = date == today, onClick = { date = today }, label = { Text("Today") })
                    FilterChip(selected = date == today.minusDays(1), onClick = { date = today.minusDays(1) }, label = { Text("Yesterday") })
                    FilterChip(
                        selected = date != today && date != today.minusDays(1),
                        onClick = { picking = true },
                        label = { Text(if (date != today && date != today.minusDays(1)) date.format(dayFormat) else "Other day") },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsed?.let { onSave(it, category, note, date) } },
                enabled = parsed != null,
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
    if (picking) {
        val zone = java.time.ZoneOffset.UTC
        val picker = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay(zone).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { date = java.time.Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
                    picking = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } },
        ) { DatePicker(picker) }
    }
}

@Composable
private fun ChipGrid(options: List<Category>, selected: Category, onPick: (Category) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { c ->
                    FilterChip(selected = c == selected, onClick = { onPick(c) }, label = { Text(c.label) })
                }
                if (pair.size == 1) Spacer(Modifier.width(1.dp))
            }
        }
    }
}
