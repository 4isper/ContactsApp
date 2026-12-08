package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.adaptive.ReadingColumn
import com.m4isper.contactsapp.ui.components.EmptyState
import com.m4isper.contactsapp.ui.components.SearchField
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import dev.zacsweers.metrox.viewmodel.metroViewModel
import java.text.Collator
import java.util.Locale

/** Языки приложения: пустой код — язык системы. Подписи на самих языках. */
internal val APP_LANGUAGES =
    listOf(
        "" to null,
        "en" to "English",
        "ru" to "Русский",
        "es" to "Español",
        "de" to "Deutsch",
        "fr" to "Français",
        "pt-BR" to "Português (Brasil)",
        "it" to "Italiano",
        "pl" to "Polski",
        "uk" to "Українська",
        "tr" to "Türkçe",
        "zh-CN" to "简体中文",
        "ja" to "日本語",
        "ko" to "한국어",
        "ar" to "العربية",
        "hi" to "हिन्दी",
        "in" to "Bahasa Indonesia",
        "nl" to "Nederlands",
        "sv" to "Svenska",
        "cs" to "Čeština",
        "ro" to "Română",
        "el" to "Ελληνικά",
        "iw" to "עברית",
        "vi" to "Tiếng Việt",
        "th" to "ไทย",
        "bn" to "বাংলা",
        "fa" to "فارسی",
        "nb" to "Norsk bokmål",
        "da" to "Dansk",
        "fi" to "Suomi",
        "hu" to "Magyar",
        "sk" to "Slovenčina",
        "bg" to "Български",
        "hr" to "Hrvatski",
        "ca" to "Català",
        "zh-TW" to "繁體中文",
        "ur" to "اردو",
        "ms" to "Bahasa Melayu",
        "fil" to "Filipino",
        "ta" to "தமிழ்",
        "te" to "తెలుగు",
        "ka" to "ქართული",
        "hy" to "Հայերեն",
        "kk" to "Қазақша",
        "az" to "Azərbaycanca",
        "sw" to "Kiswahili",
        "af" to "Afrikaans",
        "sl" to "Slovenščina",
        "et" to "Eesti",
        "lv" to "Latviešu",
        "lt" to "Lietuvių",
        "is" to "Íslenska",
        "ga" to "Gaeilge",
        "cy" to "Cymraeg",
        "eu" to "Euskara",
        "gl" to "Galego",
        "sr" to "Српски",
        "bs" to "Bosanski",
        "mk" to "Македонски",
        "sq" to "Shqip",
        "mt" to "Malti",
        "km" to "ខ្មែរ",
        "lo" to "ລາວ",
        "my" to "မြန်မာ",
        "ne" to "नेपाली",
        "si" to "සිංහල",
        "pa" to "ਪੰਜਾਬੀ",
        "be" to "Беларуская",
        "ky" to "Кыргызча",
        "uz" to "Oʻzbekcha",
        "tg" to "Тоҷикӣ",
        "tk" to "Türkmençe",
        "mn" to "Монгол",
        "oc" to "Occitan",
        "lb" to "Lëtzebuergesch",
        "sah" to "Саха тыла",
        "cv" to "Чӑвашла",
        "am" to "አማርኛ",
        "ha" to "Hausa",
        "yo" to "Yorùbá",
        "ig" to "Igbo",
        "zu" to "isiZulu",
        "xh" to "isiXhosa",
        "st" to "Sesotho",
        "tn" to "Setswana",
        "ts" to "Xitsonga",
        "ss" to "siSwati",
        "ve" to "Tshivenda",
        "so" to "Soomaali",
        "om" to "Oromoo",
        "ti" to "ትግርኛ",
        "rw" to "Ikinyarwanda",
        "rn" to "Kirundi",
        "ee" to "Eʋegbe",
        "ak" to "Akan",
        "wo" to "Wolof",
        "ff" to "Fulfulde",
        "lg" to "Luganda",
        "gn" to "Avañe'ẽ",
        "qu" to "Runa Simi",
        "haw" to "Hawaiʻi",
        "sm" to "Gagana Sāmoa",
        "to" to "Lea faka-Tonga",
        "fj" to "Na Vosa Vakaviti",
        "mi" to "Te Reo Māori",
        "iu" to "ᐃᓄᒃᑎᑐᑦ",
        "kl" to "Kalaallisut",
        "ceb" to "Sinugbuanong Binisaya",
        "jv" to "Jawa",
        "su" to "Sunda",
        "tet" to "Tetun",
        "ban" to "Bali",
        "gu" to "ગુજરાતી",
        "kn" to "ಕನ್ನಡ",
        "ml" to "മലയാളം",
        "mr" to "मराठी",
        "or" to "ଓଡ଼ିଆ",
        "as" to "অসমীয়া",
        "sa" to "संस्कृतम्",
        "mai" to "मैथिली",
        "dv" to "ދިވެހި",
        "ps" to "پښتو",
        "ug" to "ئۇيغۇرچە",
        "sd" to "سنڌي",
        "shn" to "လိၵ်ႈတႆး",
        "bo" to "བོད་སྐད་",
        "dz" to "རྫོང་ཁ",
        "ab" to "Abkhaz",
        "ace" to "Acehnese",
        "ach" to "Acholi",
        "aa" to "Afar",
        "alz" to "Alur",
        "av" to "Avar",
        "awa" to "Awadhi",
        "ay" to "Aymara",
        "bal" to "Baluchi",
        "bm" to "Bambara",
        "bci" to "Baoulé",
        "ba" to "Bashkir",
        "btx" to "Batak Karo",
        "bts" to "Batak Simalungun",
        "bbc" to "Batak Toba",
        "bem" to "Bemba",
        "bew" to "Betawi",
        "bho" to "Bhojpuri",
        "bik" to "Bikol",
        "br" to "Breton",
        "bua" to "Buryat",
        "yue" to "Cantonese",
        "ch" to "Chamorro",
        "ce" to "Chechen",
        "ny" to "Chichewa",
        "chk" to "Chuukese",
        "co" to "Corsican",
        "crh" to "Crimean Tatar (Cyrillic)",
        "crh-Latn" to "Crimean Tatar (Latin)",
        "fa-AF" to "Dari",
        "din" to "Dinka",
        "doi" to "Dogri",
        "dov" to "Dombe",
        "dyu" to "Dyula",
        "eo" to "Esperanto",
        "fo" to "Faroese",
        "fon" to "Fon",
        "fr-CA" to "French (Canada)",
        "fy" to "Frisian",
        "fur" to "Friulian",
        "gaa" to "Ga",
        "ht" to "Haitian Creole",
        "cnh" to "Hakha Chin",
        "hil" to "Hiligaynon",
        "hmn" to "Hmong",
        "hrx" to "Hunsrik",
        "iba" to "Iban",
        "ilo" to "Ilocano",
        "iu-Latn" to "Inuktut (Latin)",
        "jam" to "Jamaican Patois",
        "kac" to "Jingpo",
        "kr" to "Kanuri",
        "pam" to "Kapampangan",
        "kha" to "Khasi",
        "cgg" to "Kiga",
        "kg" to "Kikongo",
        "ktu" to "Kituba",
        "trp" to "Kokborok",
        "kv" to "Komi",
        "gom" to "Konkani",
        "kri" to "Krio",
        "ku" to "Kurdish (Kurmanji)",
        "ckb" to "Kurdish (Sorani)",
        "ltg" to "Latgalian",
        "la" to "Latin",
        "lij" to "Ligurian",
        "li" to "Limburgish",
        "ln" to "Lingala",
        "lmo" to "Lombard",
        "luo" to "Luo",
        "mad" to "Madurese",
        "mak" to "Makassar",
        "mg" to "Malagasy",
        "ms-Arab" to "Malay (Jawi)",
        "mam" to "Mam",
        "gv" to "Manx",
        "mh" to "Marshallese",
        "mwr" to "Marwadi",
        "mfe" to "Mauritian Creole",
        "chm" to "Meadow Mari",
        "mni-Mtei" to "Meiteilon (Manipuri)",
        "min" to "Minang",
        "lus" to "Mizo",
        "nhe" to "Nahuatl (Eastern Huasteca)",
        "ndc-ZW" to "Ndau",
        "nr" to "Ndebele (South)",
        "new" to "Nepalbhasa (Newari)",
        "bm-Nkoo" to "NKo",
        "nus" to "Nuer",
        "os" to "Ossetian",
        "pag" to "Pangasinan",
        "pap" to "Papiamento",
        "pt-PT" to "Portuguese (Portugal)",
        "pa-Arab" to "Punjabi (Shahmukhi)",
        "kek" to "Qʼeqchiʼ",
        "rom" to "Romani",
        "se" to "Sami (North)",
        "sg" to "Sango",
        "sat-Latn" to "Santali (Latin)",
        "sat" to "Santali (Ol Chiki)",
        "gd" to "Scots Gaelic",
        "nso" to "Sepedi",
        "crs" to "Seychellois Creole",
        "sn" to "Shona",
        "scn" to "Sicilian",
        "szl" to "Silesian",
        "sus" to "Susu",
        "ty" to "Tahitian",
        "ber-Latn" to "Tamazight",
        "ber" to "Tamazight (Tifinagh)",
        "tt" to "Tatar",
        "tiv" to "Tiv",
        "tpi" to "Tok Pisin",
        "lua" to "Tshiluba",
        "tcy" to "Tulu",
        "tum" to "Tumbuka",
        "tyv" to "Tuvan",
        "udm" to "Udmurt",
        "vec" to "Venetian",
        "war" to "Waray",
        "ji" to "Yiddish",
        "yua" to "Yucatec Maya",
        "zap" to "Zapotec",
    )

/** Подписи языков, выбранных явно: строка настроек показывает выбранный язык. */
internal val LANGUAGE_LABELS: Map<String, String> =
    APP_LANGUAGES.mapNotNull { (tag, label) -> label?.let { tag to it } }.toMap()

/**
 * Строка списка языков: название на языке интерфейса и, если оно отличается,
 * название на самом языке. Пустой [tag] — язык системы.
 */
internal data class LanguageOption(
    val tag: String,
    val title: String,
    val subtitle: String?,
) {
    /** Пустой запрос показывает всё; ищем по обоим названиям и по коду языка. */
    fun matches(query: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return true
        return title.contains(trimmed, ignoreCase = true) ||
            subtitle?.contains(trimmed, ignoreCase = true) == true ||
            tag.contains(trimmed, ignoreCase = true)
    }
}

/**
 * Список для экрана выбора языка: системный вариант первым, остальные — по алфавиту
 * языка интерфейса, чтобы «Deutsch» стоял там, где его ищут.
 */
internal fun languageOptions(
    locale: Locale,
    systemTitle: String,
): List<LanguageOption> {
    val collator = Collator.getInstance(locale)
    val system = LanguageOption(tag = "", title = systemTitle, subtitle = null)
    val languages =
        APP_LANGUAGES
            .mapNotNull { (tag, native) -> native?.let { tag to it } }
            .map { (tag, native) ->
                val localized = Locale.forLanguageTag(tag).getDisplayName(locale).ifBlank { native }
                LanguageOption(
                    tag = tag,
                    title = localized.replaceFirstChar { it.titlecase(locale) },
                    // «Português (Brasil)» и «португальский (Бразилия)» — не дублируем одно и то же.
                    subtitle = native.takeIf { !it.contains(localized, ignoreCase = true) },
                )
            }.sortedWith { first, second -> collator.compare(first.title, second.title) }
    return listOf(system) + languages
}

/**
 * Выбор языка отдельным экраном: список длинный, поэтому его ищут по названию.
 * Выбранный язык применяется сразу, экран остаётся на месте и показывает результат.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguageScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onRestartRequired: () -> Unit = {},
    viewModel: SettingsViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selected = uiState.settings.appLanguage
    val systemLabel = stringResource(R.string.settings_language_system)
    val locale = LocalConfiguration.current.locales[0]
    val options = remember(locale, systemLabel) { languageOptions(locale, systemLabel) }
    var query by rememberSaveable { mutableStateOf("") }
    val visible = remember(options, query) { options.filter { it.matches(query) } }
    val spacing = LocalSpacing.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_language)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("language_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        ReadingColumn(modifier = Modifier.padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Поиск закреплён, под ним проезжает карточка: непрозрачная подложка
                // скрывает край уезжающих строк, иначе они обрезаются на границе поля.
                Surface(color = MaterialTheme.colorScheme.surface) {
                    SearchField(
                        value = query,
                        onValueChange = { query = it },
                    )
                }
                if (visible.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.Language,
                        title = stringResource(R.string.language_search_empty, query.trim()),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    // Прокручивается сама карточка, как секция настроек, а не список внутри неё:
                    // неподвижная рамка с внутренним скроллом — чужой для приложения паттерн.
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .testTag("language_list")
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = spacing.m),
                    ) {
                        Card(
                            colors =
                                CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.m)
                                    .padding(top = spacing.s),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = spacing.s)
                                        .selectableGroup(),
                            ) {
                                visible.forEach { option ->
                                    LanguageRow(
                                        option = option,
                                        selected = option.tag == selected,
                                        onSelect = {
                                            viewModel.onLanguageSelected(option.tag)
                                            // Язык применяется при создании Activity: ниже Android 13
                                            // окно пересоздаёт хост, выше — система после setApplicationLocales.
                                            if (viewModel.languageChangeRestarts) onRestartRequired()
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    option: LanguageOption,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val spacing = LocalSpacing.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("language_${option.tag.ifBlank { "system" }}")
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onSelect,
                ).heightIn(min = spacing.xxl + spacing.xl)
                .padding(horizontal = spacing.m, vertical = spacing.xs),
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
        )
        Column(
            modifier =
                Modifier
                    .padding(start = spacing.m)
                    .weight(1f),
        ) {
            Text(
                text = option.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            option.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
