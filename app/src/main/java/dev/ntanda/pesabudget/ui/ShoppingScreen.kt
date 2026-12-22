package dev.ntanda.pesabudget.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.ntanda.pesabudget.domain.Money
import dev.ntanda.pesabudget.domain.ShopItem
import dev.ntanda.pesabudget.domain.ShopSummary

@Composable
fun ShoppingScreen(
    items: List<ShopItem>,
    summary: ShopSummary,
    padding: PaddingValues,
    monthLabel: String,
    nextMonthLabel: String,
    onMoveOn: () -> Unit,
    onStarter: () -> Unit,
    onEstimate: (Long, Long?) -> Unit,
    onBought: (Long, Long) -> Unit,
    onUnbought: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var paying by remember { mutableStateOf<ShopItem?>(null) }
    var pricing by remember { mutableStateOf<ShopItem?>(null) }
    var undoing by remember { mutableStateOf<ShopItem?>(null) }
    var deleting by remember { mutableStateOf<ShopItem?>(null) }
    var moving by remember { mutableStateOf(false) }

    if (items.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Nothing planned for $monthLabel.", style = MaterialTheme.typography.titleMedium)
            Text(
                "Add things to buy with the + button. When you tick one off, what you paid is recorded as a Home setup expense.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = onStarter) { Text("Start with the move-in list") }
        }
        return
    }

    val (open, done) = items.partition { !it.bought }
    LazyColumn(
        Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
    ) {
        item {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Still to buy", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (summary.stillNeeded > 0) "about ${Money.format(summary.stillNeeded)}" else "${summary.toBuy} items",
                        style = MaterialTheme.typography.headlineSmall.merge(Figures),
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        "${summary.toBuy} items" + if (summary.unpriced > 0) ", ${summary.unpriced} without a price yet" else "",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Bought ${summary.bought}: ${Money.format(summary.spent)} spent",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Tick an item when you buy it. Tap its name to set a rough price.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        items(open, key = { it.id }) { i ->
            ShopRow(i, onCheck = { paying = i }, onTap = { pricing = i }, onDelete = { deleting = i })
        }
        if (done.isNotEmpty()) {
            item {
                Text(
                    "Bought",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                )
            }
            items(done, key = { it.id }) { i ->
                ShopRow(i, onCheck = { undoing = i }, onTap = { undoing = i }, onDelete = { deleting = i })
            }
        }
        if (open.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = { moving = true }) { Text("Move ${open.size} unbought to $nextMonthLabel") }
            }
        }
    }

    if (moving) {
        AlertDialog(
            onDismissRequest = { moving = false },
            title = { Text("Move to $nextMonthLabel?") },
            text = { Text("The ${open.size} items not bought yet move to $nextMonthLabel's list. Bought items stay in $monthLabel.") },
            confirmButton = { TextButton(onClick = { onMoveOn(); moving = false }) { Text("Move") } },
            dismissButton = { TextButton(onClick = { moving = false }) { Text("Cancel") } },
        )
    }

    paying?.let { i ->
        AmountDialog(
            title = "What did ${i.name.lowercase()} cost?",
            initial = i.estimate,
            allowClear = false,
            onDismiss = { paying = null },
            onSave = { paid -> paid?.let { onBought(i.id, it) }; paying = null },
        )
    }
    pricing?.let { i ->
        AmountDialog(
            title = "Rough price for ${i.name.lowercase()}",
            initial = i.estimate,
            allowClear = true,
            onDismiss = { pricing = null },
            onSave = { onEstimate(i.id, it); pricing = null },
        )
    }
    undoing?.let { i ->
        AlertDialog(
            onDismissRequest = { undoing = null },
            title = { Text("Put ${i.name.lowercase()} back on the list?") },
            text = { Text("This also removes the ${Money.format(i.paid ?: 0)} Home setup expense.") },
            confirmButton = { TextButton(onClick = { onUnbought(i.id); undoing = null }) { Text("Put back") } },
            dismissButton = { TextButton(onClick = { undoing = null }) { Text("Keep") } },
        )
    }
    deleting?.let { i ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Remove ${i.name.lowercase()} from the list?") },
            text = {
                Text(
                    if (i.bought) "The ${Money.format(i.paid ?: 0)} you spent stays in your entries."
                    else "It hasn't been bought, so nothing else changes."
                )
            },
            confirmButton = { TextButton(onClick = { onDelete(i.id); deleting = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep") } },
        )
    }
}

@Composable
private fun ShopRow(item: ShopItem, onCheck: () -> Unit, onTap: () -> Unit, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = item.bought, onCheckedChange = { onCheck() })
        Column(Modifier.weight(1f).clickable(onClick = onTap).padding(vertical = 10.dp)) {
            Text(
                item.name,
                fontWeight = FontWeight.Medium,
                textDecoration = if (item.bought) TextDecoration.LineThrough else null,
                color = if (item.bought) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                when {
                    item.bought -> "Paid ${Money.format(item.paid ?: 0)}"
                    item.estimate != null -> "About ${Money.format(item.estimate)}"
                    else -> "No price yet"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.outline)
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun AddShopItemDialog(onDismiss: () -> Unit, onSave: (String, Long?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val parsed = Money.parse(price)
    val priceOk = price.isBlank() || parsed != null
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to list") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("What to buy") },
                    singleLine = true,
                    modifier = Modifier.focusRequester(focus),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Rough price (optional)") },
                    supportingText = { Text(parsed?.let(Money::format) ?: if (priceOk) "e.g. 350k" else "Not an amount") },
                    isError = !priceOk,
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), parsed) }, enabled = name.isNotBlank() && priceOk) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
