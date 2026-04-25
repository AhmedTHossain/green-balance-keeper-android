# Green Machine — Native Android

A Java + XML port of the React/Capacitor web app at `../src`. Preserves the
storage schema (SharedPreferences JSON with the same `gm.paycheck` /
`gm.expenses` keys), the visual system (dark forest theme, money green
accent, Space Grotesk / Inter), and all three screens.

## Open in Android Studio

1. Launch Android Studio.
2. `File → Open...` and select this folder (`android-native`).
3. Wait for Gradle sync. First sync downloads AGP 8.5 and Gradle 8.7.
4. Run on a device/emulator with **min SDK 24 (Android 7.0)**,
   compiles against SDK 34.

No `gradlew` wrapper jar is committed — Android Studio regenerates it on
first sync. If you want to build headless: run `gradle wrapper` once,
then `./gradlew assembleDebug`.

## Project layout

```
app/src/main/
  AndroidManifest.xml
  java/com/greenmachine/app/
    GreenMachineApp.java
    data/       Paycheck, Expense, Category, Storage
    ui/         Activities, bottom sheet, dialogs, RecyclerView adapters
    util/       Format, Haptics, ImageUtil
  res/
    layout/     One XML per screen/row/dialog
    drawable/   Gradients, shapes, vector icons
    values/     colors, strings, dimens, themes, styles
    font/       Google downloadable fonts (Space Grotesk, Inter)
```

## Screen → file map

| Web source | Android destination |
| --- | --- |
| `src/pages/Index.tsx` | `ui/MainActivity` + `res/layout/activity_main.xml` |
| `src/pages/Receipts.tsx` | `ui/ReceiptsActivity` + `res/layout/activity_receipts.xml` |
| `src/components/PaycheckSetup.tsx` | `ui/PaycheckSetupActivity` + `activity_paycheck_setup.xml` |
| `src/components/BalanceHero.tsx` | `ui/BalanceHero` binder + `view_balance_hero.xml` |
| `src/components/ExpenseList.tsx` | `ui/ExpenseAdapter` + `item_expense.xml`, `item_expense_empty.xml` |
| `src/components/AddExpense.tsx` | `ui/AddExpenseSheet` + `sheet_add_expense.xml`, `item_category_tile.xml` |
| `src/components/ExpenseDetail.tsx` | `ui/ExpenseDetailDialog` + `dialog_expense_detail.xml` |
| `src/components/Logo.tsx` | `view_logo.xml` |
| `src/lib/storage.ts` | `data/Storage.java` (`gm.paycheck`, `gm.expenses` keys preserved) |
| Capacitor Camera | `ActivityResultContracts.TakePicture` + `PickVisualMedia` via `util/ImageUtil` |
| Capacitor Haptics | `util/Haptics` (VibratorManager / Vibrator) |
| Capacitor SplashScreen | `androidx.core:core-splashscreen` + `Theme.GreenMachine.Splash` |

## Design tokens

Colors in `res/values/colors.xml` are the HSL tokens from `src/index.css`
converted to hex. Gradients live in `drawable/bg_*.xml` (cards, the hero
button, progress bars, category tiles). Fonts come from the Google Fonts
downloadable-font provider, so no TTF files are checked in.

## Data compatibility

`Storage.java` writes to `SharedPreferences("greenmachine")` using the same
two keys and the same Gson-compatible JSON shape the web app wrote to
`localStorage`. The ISO date formats (`yyyy-MM-dd` for `nextPayday`, UTC
`yyyy-MM-dd'T'HH:mm:ss.SSS'Z'` for `createdAt`/`startedAt`) are preserved
so you can snapshot data between the two apps if needed.

## Things deliberately left out

- **NotFound page** — Android has no route-not-found analog.
- **TanStack Query, shadcn Toaster, Sonner** — replaced by native `Toast`.
- **Route-based animations** — replaced with Material activity transitions.
- **Dynamic color (Material You)** — disabled; the green identity is fixed.
