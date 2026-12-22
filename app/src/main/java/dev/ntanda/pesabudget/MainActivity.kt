package dev.ntanda.pesabudget

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dev.ntanda.pesabudget.ui.Intro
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import dev.ntanda.pesabudget.domain.Money
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        setContent {
            PesaTheme {
                var intro by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                Crossfade(targetState = intro, animationSpec = tween(350), label = "intro") { showing ->
                    if (showing) Intro { intro = false } else App()
                }
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Filled.Home),
    ENTRIES("Entries", Icons.AutoMirrored.Filled.List),
    BUDGETS("Budgets", Icons.Filled.Edit),
    LIST("List", Icons.Filled.ShoppingCart),
}

private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")
private val monthOnly = DateTimeFormatter.ofPattern("MMMM")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App(vm: BudgetViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.OVERVIEW) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<dev.ntanda.pesabudget.domain.Entry?>(null) }
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(state.month.format(monthFormat), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = vm::previousMonth) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                },
                actions = {
                    IconButton(onClick = vm::nextMonth) {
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
            Tab.ENTRIES -> EntriesScreen(state, padding, onEdit = { editingEntry = it }) { vm.delete(it.id) }
            Tab.BUDGETS -> BudgetsScreen(state, padding, vm::setBudget) {
                vm.copyLastMonth { n ->
                    Toast.makeText(context, if (n == 0) "Nothing to copy" else "Copied $n budgets", Toast.LENGTH_SHORT).show()
                }
            }
            Tab.LIST -> ShoppingScreen(
                items = state.shop,
                summary = state.shopSummary,
                monthLabel = state.month.format(monthOnly),
                nextMonthLabel = state.month.plusMonths(1).format(monthOnly),
                onMoveOn = {
                    vm.moveUnboughtToNext { n ->
                        Toast.makeText(context, "Moved $n to ${state.month.plusMonths(1).format(monthOnly)}", Toast.LENGTH_SHORT).show()
                    }
                },
                padding = padding,
                onStarter = vm::addStarterList,
                month = state.month,
                onEdit = vm::updateShopItem,
                onEditBought = vm::updateBought,
                onBought = { id, paid ->
                    val name = state.shop.firstOrNull { it.id == id }?.name ?: "Item"
                    val saved = vm.markBought(id, paid)
                    scope.launch {
                        saved.join()
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = "$name bought for ${Money.format(paid)}",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) vm.unmarkBought(id)
                    }
                },
                onUnbought = vm::unmarkBought,
                onDelete = vm::deleteShopItem,
            )
        }
    }

    if (adding && tab == Tab.LIST) {
        AddShopItemDialog(onDismiss = { adding = false }, onSave = { name, estimate, _ ->
            vm.addShopItem(name, estimate)
            adding = false
        })
    } else if (adding) {
        AddEntryDialog(onDismiss = { adding = false }) { amount, category, note, date ->
            vm.add(amount, category, note, date)
            adding = false
        }
    }
    editingEntry?.let { e ->
        AddEntryDialog(initial = e, onDismiss = { editingEntry = null }) { amount, category, note, date ->
            vm.updateEntry(e.id, amount, category, note, date)
            editingEntry = null
        }
    }
}
