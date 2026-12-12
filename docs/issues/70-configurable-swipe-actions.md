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
- `:app:lintDebug` — green. `MissingTranslation` is an error for `:app`, so the six swipe strings exist in all 249 locale files.
- `:app:connectedDebugAndroidTest` with `SettingsUiTest` on the Pixel 10 Pro Fold AVD — 21/21, including choosing an action on the swipe screen.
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

## Follow-up: making the setting understandable (2026-12-12)

The first cut put two rows in Behavior — "Swipe from start" and "Swipe from end". A UX pass rejected it on four counts:

- "From start"/"from end" is layout vocabulary, not user language: the user has to translate it into left/right with nothing on screen to map it to.
- Two rows never say what is being swiped. They sit between sort order and favorites, so the object of the gesture lives only in the reader's head.
- Turning swipes off is emergent: the user has to pick "No action" twice, and nothing says so.
- There is no feedback: the chosen action cannot be seen or tried without leaving Settings.

What changed:

- Behavior holds a single row, "Swipe actions", whose value summarises both sides (`Right — SMS, left — Call`) and which opens a dedicated screen — the same shape Gmail uses for the same feature.
- `SwipeActionsScreen` shows two mid-swipe frames: the card pushed aside with the panel revealed. The panel always appears on the opposite side of the gesture, so a static "left zone, right zone" picture would teach the wrong thing; the frame shows the motion instead.
- Labels are direction-based now — "Swipe right"/"Swipe left" — and swapped for RTL through `LocalLayoutDirection`, so the wording matches the gesture in every locale instead of describing an invisible edge.
- One line under the selectors states the rule: "No action on both edges turns the swipes off". A separate toggle was rejected: it would create a second source of truth next to the two stored actions.
- `SwipeSides` (left/right actions plus `rightIsStart`) is the single mapping between stored edges and visible sides; a unit test pins both LTR and RTL so the mirroring cannot rot.
- The icon and accent mapping moved into `ui/components/SwipeActions.kt`, so the card's reveal and the preview cannot drift apart.

Keys changed with the wording: `settings_swipe_start`/`settings_swipe_end` were replaced by `settings_swipe_actions`, `settings_swipe_summary`, `settings_swipe_right`, `settings_swipe_left` and `settings_swipe_hint`, retranslated through the same pass. The first mockup placed the SMS panel on the right of a rightward swipe — backwards — and the screenshot of the built screen caught the same class of error before commit, which is why the preview is now part of the acceptance check.

## Gate noise seen during the work

Two failures were red at the start of this change and unrelated to it:

- `:domain:ktlintCheck` on `GroupLayout.kt:37` and `GroupStyle.kt:68` ("first line of body expression fits on same line").
- `:data:detekt` on `GroupStyleDataSourceImpl.kt:52` (`ReturnCount`).

Both were fixed separately while this feature was in review — `cb1f805` for the domain bodies and `38eb5e2` for the style decoder. With those in place the whole gate set is green on the current tree: `:app:ktlintCheck`, `:app:detekt`, `:data:ktlintCheck`, `:domain:ktlintCheck`, `:data:detekt`, `checkArchitecture`, `:app:lintDebug`.
