# feat: let the user choose or disable the row swipe actions

**Priority:** P2 — the gesture is hardcoded and has no escape hatch
**Area:** contacts list / settings / swipe

## Problem

The row swipe is fixed in code: start-to-end sends SMS, end-to-start calls (`ContactCard.kt`), and an edge is enabled only when the contact has a phone. Settings never mention the gesture, and there is no way to change or turn it off. Contacts apps users come from let them pick the swipe action or disable swiping; the missing switch turns a harmless shortcut into a permanent annoyance for anyone who triggers it by accident.

Issue 47 established that the swipe is an accelerator, not the interaction model: every swipe action is also in the row's overflow menu. That is what makes the gesture safe to reconfigure or remove — nothing becomes unreachable.

## Proposed scope

- Two settings, one per edge: swipe from start and swipe from end, each one of Call, SMS, Email, No action.
- Defaults preserve today's behavior: start → SMS, end → Call.
- An edge is enabled only when the configured action has data for that contact: Call and SMS need a phone, Email needs an address. No fallback to another action — the user asked for a call, not an email.
- Both edges set to No action removes the swipe wrapper entirely, leaving a plain card.
- The reveal behind the card shows the icon, label, and accent of the configured action instead of the hardcoded call/message pair, so the user sees what will fire before releasing the finger.
- The row menu stays the accessible alternative, and selection mode keeps ignoring swipes.
- The recents list follows the same setting: one gesture language across the app.

## Acceptance criteria

- [x] Settings → Behavior has two rows showing the current action; each opens a sheet with Call / SMS / Email / No action.
- [x] A new choice persists and the list picks it up without a restart.
- [x] A contact without a phone does not react to a Call or SMS edge; a contact without an email does not react to the Email edge.
- [x] Both edges set to No action leaves the row with no swipe gesture at all.
- [x] Defaults match the previous hardcoded behavior (start SMS, end Call).
- [x] Reset settings returns both edges to the defaults.
- [x] Unknown stored values fall back to the default of that edge.
- [x] The reveal shows the configured action's icon and labelled content description.

## Technical notes

- `domain/src/main/java/com/m4isper/contactsapp/domain/model/settings/SwipeAction.kt` — `CALL`, `SMS`, `EMAIL`, `NONE` plus `DEFAULT_START`/`DEFAULT_END`, so the defaults live in one place.
- `AppSettings` gained `swipeStartAction`/`swipeEndAction`; `ListSettings` gained two setters; `SettingsDataSourceImpl` stores `swipe_start_action`/`swipe_end_action`, maps unknown values through `toSwipeAction(fallback)`, and clears both keys on reset.
- `app/src/main/java/com/m4isper/contactsapp/ui/components/SwipeActions.kt` — `SwipeActions` value, `LocalSwipeActions` (provided once in `MainActivity` next to `LocalNameOrder`), `labelRes()`, and `availableWith()` which turns an action without data into `NONE`.
- `ContactCard.kt` — `RowContent` resolves both edges, `SwipeableContactCard` owns the dismiss box and the reveal, `performSwipeAction` performs the chosen action (call keeps `ConfirmCallDialog` via the existing handler, email reuses `openEmail`).
- `SettingsScreen.kt` / `SettingsViewModel.kt` — two `SettingsChoiceRow`s, two `SettingsChoiceSheet`s, and one handler per edge.
- A `CompositionLocal` avoids threading two parameters through `ContactsUiState`, `ContactList`, `GroupedContacts`, and `RecentsScreen`; it also gives the recents list the same behavior for free.
- RTL: the labels are edge-based ("from start"/"from end") because `SwipeToDismissBox` is layout-direction aware and the app ships 248 locales, including RTL ones. "Swipe left/right" would be wrong there.

## Out of scope

- Favorite as a swipe action: a silent state change that is easy to trigger and hard to notice; it needs an undo path, and the row's star already covers it.
- Per-contact overrides.
- Custom accessibility actions for swiping — covered by issue 48; the menu already exposes every action.
- Reveal-then-confirm (swipe opens a button instead of performing the action).

## Verification

- `:domain:test`, `:data:testDebugUnitTest`, `:app:testDebugUnitTest` — green, including new coverage for the edge fallback, the stored-value round trip, reset, both use cases, the view-model handlers, and `availableWith`.
- `:app:ktlintCheck`, `:app:detekt`, `:data:ktlintCheck`, `checkArchitecture` — green.
- `:app:lintDebug` — green. `MissingTranslation` is an error for `:app`, so the three new strings exist in all 249 locale files.
- `:app:connectedDebugAndroidTest` with `SettingsUiTest` on the Pixel 10 Pro Fold AVD — 21/21, including choosing an action from the sheet.
- Manual checks that remain useful: swipe both edges on a phone-only, an email-only, and a contact with neither; check the reveal icon; verify the gesture is gone after setting both edges to No action.

## Status

### What was implemented

- Both edges are configurable and default to the old behavior, so existing users see no change until they open Settings.
- `SwipeAction.NONE` is a real value rather than a nullable action: an edge is either enabled with an action it can perform, or disabled. There is no third state to handle in the row.
- The reveal color is per action (call — primary, SMS — tertiary, email — secondary) and the content description uses the same label as the menu, so TalkBack announces the swipe action in the same words.
- Haptics keep their old meanings: the call edge uses a medium impact, everything else a light one.
- The instrumented test asserts the user-visible result: after choosing Email in the sheet, the row's value reads "Email".

### Localization

Three strings were added: `settings_swipe_start`, `settings_swipe_end`, `settings_swipe_none`. English and the five non-English shipped locales (ru, es, de, fr, pt-rBR) are hand-written; the other 243 files were machine-assisted with the same public endpoint the group strings used (`d59a056`).

Two caveats, both matching the precedent of issue 66:

- Seventeen locales keep the English wording because the endpoint returns blanks for them (`gu`, `haw`, `hmn`, `iu`, `ku`, `kv`, `la`, `lg`, `lmo`) or does not support the script variant at all (the eight `b+…` tags). `jam` is English-based and reads naturally.
- Nine locales were written by hand because the machine output was wrong: Arabic said "criticize from the start", Persian "pull fast from the start", Ukrainian and Turkish produced full imperative sentences, Hindi, Croatian and Korean came back blank. A native-speaker review of the rest is still worthwhile, as issue 66 already notes for every machine-assisted batch.

## Known pre-existing gate noise

Unrelated to this change, and present at `HEAD`:

- `:domain:ktlintCheck` fails on `GroupLayout.kt:37` and `GroupStyle.kt:68` ("first line of body expression fits on same line").
- `:data:detekt` fails on `GroupStyleDataSourceImpl.kt:52` (`ReturnCount`).

The documented gates for this project (`:app:ktlintCheck`, `:app:detekt`) are green.
