# Pesa Budget

An Android app for keeping a monthly budget in Uganda shillings. You record money in and out as it happens and set a limit for each kind of spending. The app then shows what is left and how much you can still spend per day for the rest of the month.

Kotlin · Jetpack Compose (Material 3) · Room · ViewModel + StateFlow · JUnit

<p>
  <img src="docs/intro.jpg" width="200" alt="Intro screen with the logo and slogan: Every shilling, planned.">
  <img src="docs/overview.jpg" width="200" alt="Month overview: what is left, daily allowance, shopping list and spending per category">
  <img src="docs/list.jpg" width="200" alt="Shopping list for the month with rough prices, bought items ticked off">
</p>
<p>
  <img src="docs/entries.jpg" width="200" alt="Entries grouped by day">
  <img src="docs/add.jpg" width="200" alt="Adding an expense with an amount typed as 12.5k">
  <img src="docs/budgets.jpg" width="200" alt="Monthly budgets per category">
</p>

<sub>Screenshots from an Android 16 emulator with sample data, December 2026.</sub>

## Features

- **Month overview.** Shows income, spending, what's left and the total budget. Each category gets a progress bar that turns amber at 80% of its limit and red once it goes over.
- **Daily allowance.** The budget left is divided over the days remaining, today included, so you know what a normal day can cost.
- **Quick entry.** Amounts can be typed the way people say them: `12500`, `12,500`, `12.5k` or `1.2m`. The parsed figure is shown as you type, and fractions of a shilling are refused.
- **Budgets per month.** Set or remove a limit for any category, and copy last month's limits forward in one tap without overwriting any already set.
- **Shopping list per month.** Keep a list of things to buy for each month, such as a move-in list, with rough prices and a running total still to buy. Ticking an item asks what it cost and records it as a Home setup expense in the same transaction; un-ticking (or Undo right after) takes the expense back out. Unbought items can move on to next month, and the Overview warns when the list would go past the Home setup budget.
- **Everything editable.** Tap an entry to change its amount, category, note or date (any day, from a calendar). Tap a list item to rename it, re-price it or move it to another month; a bought item's price fix carries through to its expense, and deleting that expense puts the item back on the list.
- **Offline and private.** Everything is stored on the phone in a Room (SQLite) database. There is no account and no network access.

## Design

Orange brand with a wallet-in-a-budget-ring icon (adaptive, with a themed-icon layer), a splash and intro with the slogan *Every shilling, planned.*, and Plus Jakarta Sans throughout, with tabular figures for money. The font is bundled under the SIL Open Font License (`FONT_LICENSE_OFL.txt`).

## How it's built

```
domain/   Pure Kotlin: categories, MonthReport (totals, per-category status, daily allowance), Money (format/parse)
data/     Room entities and DAOs, and a Repository that maps rows to domain objects and exposes Flows
ui/       BudgetViewModel (selected month → combined entries + budgets → MonthReport), Compose screens, theme
```

The budget rules live in `domain/` with no Android dependencies, so they are covered by plain JVM unit tests. The ViewModel uses `flatMapLatest` on the selected month, so moving between months switches the database queries, and the screens redraw whenever data changes.

## Build and test

Requires JDK 17 and the Android SDK (compileSdk 35).

```bash
./gradlew testDebugUnitTest   # unit tests: report maths, budget status, daily allowance, money parsing
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
```
