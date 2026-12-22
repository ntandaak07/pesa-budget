package dev.ntanda.pesabudget

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.ntanda.pesabudget.ui.AddEntryDialog
import dev.ntanda.pesabudget.ui.AddShopItemDialog
import dev.ntanda.pesabudget.ui.BudgetViewModel
import dev.ntanda.pesabudget.ui.BudgetsScreen
import dev.ntanda.pesabudget.ui.EntriesScreen
import dev.ntanda.pesabudget.ui.OverviewScreen
import dev.ntanda.pesabudget.ui.PesaTheme
import dev.ntanda.pesabudget.ui.ShoppingScreen
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PesaTheme { App() } }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Filled.Home),
    ENTRIES("Entries", Icons.AutoMirrored.Filled.List),
    BUDGETS("Budgets", Icons.Filled.Edit),
    LIST("List", Icons.Filled.ShoppingCart),
}

private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App(vm: BudgetViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val shopping by vm.shopping.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.OVERVIEW) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (tab == Tab.LIST) "Shopping list" else state.month.format(monthFormat)) },
                navigationIcon = {
                    if (tab != Tab.LIST) IconButton(onClick = vm::previousMonth) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                },
                actions = {
                    if (tab != Tab.LIST) IconButton(onClick = vm::nextMonth) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab != Tab.BUDGETS) FloatingActionButton(
                onClick = { adding = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) { Icon(Icons.Filled.Add, contentDescription = if (tab == Tab.LIST) "Add to list" else "Add entry") }
        },
    ) { padding ->
        when (tab) {
            Tab.OVERVIEW -> OverviewScreen(state, padding)
            Tab.ENTRIES -> EntriesScreen(state, padding) { vm.delete(it.id) }
            Tab.BUDGETS -> BudgetsScreen(state, padding, vm::setBudget) {
                vm.copyLastMonth { n ->
                    Toast.makeText(context, if (n == 0) "Nothing to copy" else "Copied $n budgets", Toast.LENGTH_SHORT).show()
                }
            }
            Tab.LIST -> ShoppingScreen(
                items = shopping.first,
                summary = shopping.second,
                padding = padding,
                onStarter = vm::addStarterList,
                onEstimate = vm::setShopEstimate,
                onBought = vm::markBought,
                onUnbought = vm::unmarkBought,
                onDelete = vm::deleteShopItem,
            )
        }
    }

    if (adding && tab == Tab.LIST) {
        AddShopItemDialog(onDismiss = { adding = false }) { name, estimate ->
            vm.addShopItem(name, estimate)
            adding = false
        }
    } else if (adding) {
        AddEntryDialog(onDismiss = { adding = false }) { amount, category, note, date ->
            vm.add(amount, category, note, date)
            adding = false
        }
    }
}
