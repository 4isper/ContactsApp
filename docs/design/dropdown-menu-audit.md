# Аудит выпадающих меню

Дата: 2026-12-11. Сборка: debug, эмулятор 1080×2364 @390 dpi.
Проверено: светлая и тёмная тема, `fontScale` 1.0 и 2.0, локали EN и DE (длинные подписи).
Скриншоты: `docs/screenshots/audit/`.

Статус: находки 3.1–3.12 исправлены, что именно сделано — в §8.

## 1. Инвентаризация

В приложении 8 меню на `DropdownMenu`, разбросанных по 7 файлам. Общего компонента нет: каждый экран
сам держит `var expanded by remember`, `Box`, якорь и список пунктов.

| № | Меню | Файл:строка | Якорь | Пунктов |
|---|---|---|---|---|
| 1 | Overflow главного экрана | `HomeTopBar.kt:106` | ⋮ в строке поиска | 7–8 |
| 2 | Overflow режима выделения | `SelectionTopBar.kt:147` | ⋮ в контекстном баре | 4 |
| 3 | Overflow карточки контакта | `DetailsTopBar.kt:94` | ⋮ в тулбаре деталей | 4 |
| 4 | Быстрые действия строки | `ContactCard.kt:437` | ⋮ в строке списка | 3–5 |
| 5 | Действия поля | `FieldRowMenu.kt:59` | ⋮ в строке поля | 3–4 |
| 6 | Тип поля | `KindMenu.kt:47` | тап по «Mobile ▾» | 4–9 |
| 7 | Фильтр по группам | `ContactsFilterHeader.kt:193` | чип «Groups» | N + 3 |
| 8 | Фильтр по аккаунтам | `ContactsFilterHeader.kt:313` | чип «Accounts» | N + 1 |

## 2. Сводка

| Меню | Иконки у всех | Отметка выбора | Разделители | Destructive | `selected` для TalkBack |
|---|---|---|---|---|---|
| 1 Home overflow | да | — | 2 | — | — |
| 2 Selection overflow | да | — | 1 | текст + иконка | — |
| 3 Details overflow | нет | — | нет | — | — |
| 4 Row quick actions | **нет (2 из 5)** | — | нет | — | — |
| 5 Field actions | да | ведущая галочка (disabled) | 2 | **только иконка** | нет |
| 6 Kind | нет | **нет** | нет | — | нет |
| 7 Groups | только у действий | вед. галочка | 1 | — | нет |
| 8 Accounts | только у retry | вед. галочка | нет | — | нет |

## 3. Находки

### P1 — ломает выбор или путает действие

**3.1. В меню типа поля не видно, что уже выбрано.**
`KindMenu.kt:51-59` рисует пункты без `trailingIcon` и без семантики `selected`. На скриншоте
`menu-kind-light.png` открыт список из 9 типов, текущий «Mobile» ничем не отличается от остальных.
Пользователь не может проверить выбор, а при 9 пунктах легко промахнуться.

**3.2. Текст в меню быстрых действий разъезжается на 36 dp.**
`ContactCard.kt:441-520`: у «Call» и «SMS» есть `leadingIcon`, у «Email», «Copy email», «Copy phone» — нет.
Замер `uiautomator`: тексты начинаются на x=575 и x=487 соответственно (88 px = 36 dp).
`DropdownMenu` резервирует слот иконки только когда `leadingIcon != null`.

**3.3. «Import from file» и «Export to file» — одна и та же иконка.**
`HomeTopBar.kt:157` и `:177` обе используют `ImportExportIcon()` (`BrandIcons.ImportExport`).
Два противоположных по смыслу действия в одном списке выглядят одинаково.

**3.4. Меню типа при открытой клавиатуре накрывает тулбар и полформы.**
`menu-kind-keyboard-light.png`: 9 пунктов × 48 dp = 444 dp; меню открывается вверх от якоря,
перекрывает заголовок «Alice Johnson» и поля имени. Якорь (подпись «Mobile») остаётся внизу,
связь между якорем и меню теряется. Дополнительно: открытие меню закрывает IME, экран прыгает.

### P2 — несогласованность и доступность

**3.5. Single-select меню не сообщают текущее значение TalkBack.**
Ни в одном меню (`Kind`, `Groups`, `Accounts`) пункты не помечены `Modifier.semantics { selected = ... }`.
Галочка — декоративная иконка с `contentDescription = null`, поэтому озвучивается только текст пункта.
Для чипа групп `stateDescription` есть (`ContactsFilterHeader.kt:167`), для чипа аккаунтов — нет.

**3.6. Destructive-пункт оформлен по-разному.**
`SelectionTopBar.kt:195-213` — красный и текст, и иконка. `FieldRowMenu.kt:112-124` — красная только
иконка, текст обычный. Одно и то же действие выглядит как разное по опасности.

**3.7. Меню карточки контакта выпадает из стиля остальных overflow.**
`DetailsTopBar.kt:94-130`: 4 пункта без иконок и без разделителя, хотя действия делятся на две группы
(поделиться / перенести в другой аккаунт). В меню Home и Selection иконки есть у всех пунктов.

**3.8. В меню строки нет группировки и произвольные акценты.**
Call — `primary`, SMS — `onSurfaceVariant` (`ContactCard.kt:448-475`), хотя это равнозначные действия.
«Связаться» и «копировать» идут одним списком без разделителя.

**3.9. «Local» под каждым пунктом списка групп — шум.**
`ContactsFilterHeader.kt:209-216` всегда рисует вторую строку с аккаунтом. Пока аккаунт один,
подпись не несёт информации и удваивает высоту каждого пункта.

**3.10. «Retry sync» читается как ещё один аккаунт.**
`ContactsFilterHeader.kt:347-362` вставляет пункт сразу под аккаунтом с ошибкой, без отступа
и без визуальной привязки к нему.

**3.11. Радиус меню не из системы.**
`DropdownMenu` берёт `shapes.extraSmall` = 6 dp, тогда как рабочий радиус приложения — 16 dp
(`docs/design/visual-rules.md`: cards, fields, sheets). Меню выглядят «острее» остального UI.

**3.12. Подпись типа поля окрашена в `primary`.**
`KindMenu.kt:36-40`: подпись каждой строки поля окрашена в `primary`. На форме с пятью телефонами это
пять синих подписей рядом с синими «Add» и «Save». По правилам проекта акцент — один на экран;
сейчас акцент размывается, а подпись читается как ссылка.

### P3 — полировка

**3.13.** В тёмной теме грань меню почти не видна: контейнер `surfaceContainer` близок к фону, тень не читается
(`menu-groups-dark.png`). Кандидат — `surfaceContainerHigh` + `tonalElevation`.
**3.14.** При `fontScale` 2.0 ряд чипов уезжает за правый край без индикации прокрутки; третье меню
(«Accounts») не видно, пока не свайпнуть.
**3.15.** «Manage groups» с карандашом читается как «переименовать группу», а не «управлять».
**3.16.** «Select all» в overflow — переключатель режима, а не действие над данными; стоит последним,
после импорта и экспорта, и легко нажимается случайно.
**3.17.** Восемь копий `Box { IconButton; DropdownMenu }` — причина расхождений выше. Пока нет общего
компонента, каждое новое меню повторяет те же ошибки.

## 4. Что уже сделано хорошо

- Меню выделения (`SelectionTopBar`) — эталон: иконки у всех пунктов, разделитель перед destructive,
  красный текст и иконка.
- В меню групп фильтры отделены разделителем от действий «New group» / «Manage groups».
- Все меню переживают `fontScale` 2.0 без обрезки: длинные немецкие подписи переносятся на две строки,
  меню остаётся в экране (`menu-details-font200.png`).
- Контраст текста в меню в светлой и тёмной теме в норме.
- У каждого пункта есть `testTag` — меню покрываемы UI-тестами.

## 5. Варианты улучшения

### Вариант A — точечные правки (полдня)

1. `KindMenu`: галочка у текущего типа + семантика.
   ```kotlin
   options.forEach { option ->
       val isSelected = option == current
       DropdownMenuItem(
           text = { Text(label(option)) },
           onClick = { onSelect(option); expanded = false },
           trailingIcon = if (isSelected) {
               { Icon(Icons.Filled.Check, contentDescription = null) }
           } else {
               null
           },
           modifier = Modifier.semantics { selected = isSelected },
       )
   }
   ```
2. `QuickActionsMenu`: иконки для всех пунктов (`Icons.Filled.Email`, `ContentCopy`) либо ни для одного.
3. `HomeTopBar`: `Icons.Filled.FileUpload` для импорта, `Icons.Filled.FileDownload` для экспорта.
4. `FieldRowMenu`: `color = MaterialTheme.colorScheme.error` для текста удаления.
5. `ContactsFilterHeader`: вторую строку с аккаунтом показывать только при `accounts.size > 1`.
6. `DetailsTopBar`: ведущие иконки (`Share`, `QrCode`, `DriveFileMove`, `ContentCopy`) + разделитель
   между «поделиться» и «перенести».

### Вариант B — общий компонент (1–2 дня)

Один файл `ui/components/AppMenu.kt` и миграция всех 8 меню. Тогда пункты 3.2, 3.5, 3.6, 3.11, 3.17
закрываются системно, а не по одному.

```kotlin
@Composable
fun AppMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(min = 200.dp),
        shape = MaterialTheme.shapes.small,                       // 10 dp вместо 6 dp
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        content = content,
    )
}

@Composable
fun AppMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    selected: Boolean = false,
) {
    val contentColor =
        if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(text, color = contentColor) },
        onClick = onClick,
        enabled = enabled,
        // Слот всегда занят: текст всех пунктов начинается на одной вертикали.
        leadingIcon = {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (destructive) MaterialTheme.colorScheme.error else LocalContentColor.current,
                )
            } else {
                Spacer(Modifier.size(24.dp))
            }
        },
        trailingIcon = if (selected) {
            { Icon(Icons.Filled.Check, contentDescription = null) }
        } else {
            null
        },
        modifier = modifier,
    )
}
```

Важная поправка по итогам реализации: `Modifier.semantics { selected = ... }` на `DropdownMenuItem`
не работает. Внутри Material3 1.5 пункт строится на `Surface(selected = ...)`, который всегда
помечает узел как `selected = false` — внешняя семантика перетирается. Для меню-выбора нужен
`SelectableDropdownMenuItem` (стабильный API 1.5): он ставит `role = RadioButton` и настоящее
`selected`, а заливку «таблетки» и скругление можно нейтрализовать через `colors`/`shapes`.

Плюс хелпер для якоря, чтобы состояние читалось вслух:

```kotlin
@Composable
fun Modifier.menuAnchorSemantics(expanded: Boolean): Modifier {
    val stateText = stringResource(if (expanded) R.string.a11y_expanded else R.string.a11y_collapsed)
    return semantics { stateDescription = stateText }
}
```

(строки — из `R.string.a11y_expanded` / `a11y_collapsed`, они уже есть в проекте).

### Вариант C — пересмотр взаимодействий (2–3 дня)

- **Тип поля → bottom sheet.** Девять типов в сетке 2×5 (`AppBottomSheet` уже есть) решают 3.1 и 3.4:
  лист не привязан к якорю, не перекрывает форму и не закрывает клавиатуру, попадать в пункты проще.
  Компромисс: на один тап больше для возврата к полю.
- **Группы → лист с поиском.** Как только групп больше 8, меню превращается в простыню. Лист с полем
  поиска и закреплённым «All contacts» масштабируется, меню — нет.
- **Фильтры → один `FilterMenuChip`.** Общий компонент для «Groups» и «Accounts»: одинаковая семантика
  (expanded/collapsed), одинаковая галочка, одинаковое поведение при пустом списке.

## 6. Порядок работ

| Шаг | Что | Эффект | Оценка |
|---|---|---|---|
| 1 | A: 3.1–3.4 | Убирает ошибки выбора и путаницу импорт/экспорт | 0.5 дня |
| 2 | B: `AppMenu` + миграция 8 меню | Единый вид, семантика, радиус, выравнивание | 1–2 дня |
| 3 | A: 3.5–3.7 | TalkBack, единый destructive, стиль details | 0.5 дня |
| 4 | C: sheet для типа поля | Меню перестаёт перекрывать форму | 1 день |
| 5 | C: лист групп с поиском | Масштабирование на 20+ групп | 1 день |

## 7. Как проверять

- `./gradlew :app:compileDebugKotlin :app:detekt :app:ktlintCheck`
- UI-тест: открыть меню типа, проверить, что у текущего пункта есть галочка и `selected` в семантике.
- UI-тест: меню строки — все пункты с иконкой (проверять по `testTag`, не по координатам).
- Вручную: `fontScale` 1.0 / 1.5 / 2.0, EN и DE, светлая и тёмная тема, клавиатура открыта.
- TalkBack: меню групп и типов должны произносить «выбрано» для текущего пункта.

## 8. Что сделано (варианты A и B)

Ветка: текущая рабочая копия, 2026-12-11.

- **`ui/components/AppMenu.kt`** — общий слой: `AppMenu` (радиус `shapes.small`, `surfaceContainerHigh`),
  `AppMenuItem` (слот иконки занят всегда, `subtitle`, `destructive`, `selected`, `selectable`),
  `AppMenuDivider`, `AppMenuState`/`rememberAppMenuState`, `Modifier.menuAnchorSemantics`.
- Все меню-списки переведены на него; прямых `DropdownMenu` в `presentation` больше нет.
- **Тип поля → лист выбора** (`KindPicker`, бывший `KindMenu`): сетка 2×5 в `AppBottomSheet` вместо
  меню из девяти пунктов. Шапка формы и поле остаются на виду, клавиатура не отрывает меню от якоря.
- **Тип поля**: у текущего значения галочка и `selected` для TalkBack; подпись больше не `primary`
  (девять синих подписей спорили с акцентами), добавлен ellipsis.
- **Быстрые действия строки**: иконки у всех пяти пунктов (`Email`, `ContentCopy`), разделитель
  между «связаться» и «копировать», убраны произвольные акценты (Call больше не `primary`).
- **Главный overflow**: импорт — `FileUpload`, экспорт — `FileDownload` (были одинаковые).
- **Карточка контакта**: иконки у всех пунктов + разделитель между «поделиться» и «перенести».
- **Действия поля**: текст удаления теперь `error`-цвета, как в меню выделения.
- **Группы**: подпись аккаунта показывается только когда группы из разных аккаунтов.
- **Группы → лист с поиском при 8+ группах** (`GroupsSheet`): до семи групп остаётся меню
  (один тап, без модального затемнения), дальше открывается лист с поиском по названию,
  закреплённым «All contacts» и действиями «New group» / «Manage groups». Фильтрация использует
  `normalizeContactTextForMatch`, поэтому регистр и лишние пробелы не мешают.
- **Доступность**: `selected` + `role = RadioButton` в меню-выборах (`SelectableDropdownMenuItem`
  с нейтральными `colors`/`shapes`), `stateDescription` на якорях; в листе строки на `Modifier.selectable`.

Тесты: `AppMenuItemTest` (5 кейсов: selected-семантика, `testTag`, подзаголовок, выравнивание текста
без иконки), `GroupsFilterTest` (5 кейсов фильтрации), `GroupsSheetTest` (4 кейса: список, выбранная
группа, поиск, выбор и закрытие).

Проверено вручную: EN/DE, светлая и тёмная тема, `fontScale` 2.0, лист типа при открытой клавиатуре,
лист групп на планшетной раскладке (контент ограничен читаемой колонкой 640 dp).

## 9. Повторный аудит: цвет и геометрия (2026-12-12)

Сборка 1.0.7-dev-455646c, эмулятор 2076×2152 @390 dpi, dynamic color.
Проверено: светлая и тёмная тема, `fontScale` 1.0 и 2.0. Замеры — по пикселям скриншотов
(контраст по WCAG), не на глаз.

### 9.1. Меню совпадало по цвету с полем поиска

`AppMenu` и `ContactsSearchField` берут один и тот же токен — `surfaceContainerHigh`.
Замер: светлая тема — меню `#E7E7F1`, поле поиска `#E7E7F1`, контраст **1.00:1**;
тёмная — `#1D1F26` и `#1D1F26`, тоже 1.00:1. Якорь «⋮» сидит внутри поля, поэтому меню
всегда перекрывает поверхность своего же цвета, и разделяла их только тень.

Тень не спасает: в светлой теме меню темнее фона (1.17:1) и темнее строк списка (1.11:1),
поэтому под ним она не читается — край выглядел как прорезь, а не как поднятая поверхность.
Соседний тон тоже не решение: `surfaceContainerHighest` vs `High` в брендовой схеме — 1.05:1.

Пробовали волосяную границу `BorderStroke(1.dp, outlineVariant)` — она работает на любом фоне
и в любой схеме, но вокруг меню читается как лишний элемент, поэтому **убрана по решению
владельца**. Меню осталось на `surfaceContainerHigh` без рамки.

Проверенные альтернативы без рамки: `tonalElevation` для этого не работает — в Material3 тон
подмешивается только когда контейнер равен `colorScheme.surface`, для контейнерных токенов
он no-op (проверено: цвет меню не изменился). `surfaceContainerHighest` даёт шаг в 6 единиц
(225,226,237 против 231,231,241) — на стыке почти не видно, в тёмной теме заметно.
Оставлено как есть: у стыка меню и поля разделяет только тень, это осознанный компромисс.

### 9.2. Радиус меню был единственным 10 dp в приложении

`shapes.small` использовался ровно один раз — в `AppMenu`; всё остальное — `medium`
(16 dp, 35 обращений) либо пилюля/круг. Комментарий в компоненте при этом обещал
«ту же геометрию, что карточки и поля». На `fontScale` 2.0 меню растёт до ~242 dp и с 10 dp
выглядит ещё квадратнее.

Сделано: `shape = MaterialTheme.shapes.medium`. `visual-rules.md` дополнен — меню в списке
поверхностей с рабочим радиусом.

### 9.3. Форма подсветки нажатия

У `selectable`-пунктов (`Groups`, `Accounts`) был задан `RectangleShape` и для нажатия,
и для выбранного состояния; у обычных пунктов — M3-ные 6 dp. Поскольку заливка выбранного
и так убрана через `Color.Transparent`, переопределение формы ничего не давало, кроме разной
подсветки в одном меню.

Сделано: аргумент `shapes` убран, форма нажатия общая с обычными пунктами.

### 9.4. Что осталось как есть

- `surfaceContainerHigh` как контейнер — тон верный, проблема была только в отсутствии границы.
- Галочка вместо заливки `secondaryContainer` у выбранного пункта.
- Слот ведущей иконки 24 dp, `subtitle` на `bodySmall`, full-bleed разделители.
- `tonalElevation` по-прежнему 0 и нигде в приложении не используется: единственный сигнал
  поднятия — тень 3 dp. Если меню и поисковое поле начнут сливаться на стыке, вопрос придётся
  решать системно — токеном контейнера или offset, а не рамкой.
