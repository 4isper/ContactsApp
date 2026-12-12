package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import com.m4isper.contactsapp.ui.adaptive.ReadingColumn
import com.m4isper.contactsapp.ui.components.SwipeActions
import com.m4isper.contactsapp.ui.components.SwipeSides
import com.m4isper.contactsapp.ui.components.accentColor
import com.m4isper.contactsapp.ui.components.icon
import com.m4isper.contactsapp.ui.components.labelRes
import com.m4isper.contactsapp.ui.components.sides
import com.m4isper.contactsapp.ui.theme.BrandIcon
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Сторона, которую выбирает пользователь: палец влево или палец вправо. */
private enum class SwipeSide {
    LEFT,
    RIGHT,
}

/**
 * Действия свайпа: превью жеста и выбор действия для каждой стороны.
 *
 * Превью показывает кадр «в процессе»: панель открывается с противоположного
 * края от движения пальца, и без этой картинки подписи «вправо»/«влево»
 * приходится переводить в голове.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeActionsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val sides =
        remember(settings.swipeStartAction, settings.swipeEndAction, rtl) {
            SwipeActions(start = settings.swipeStartAction, end = settings.swipeEndAction).sides(rtl)
        }
    var openSide by remember { mutableStateOf<SwipeSide?>(null) }
    val spacing = LocalSpacing.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_swipe_actions)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("swipe_actions_back_button"),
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
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .testTag("swipe_actions_screen")
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = spacing.s),
            ) {
                SwipePreview(
                    sides = sides,
                    modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs),
                )
                // Без заголовка секции: он повторил бы заголовок экрана, а две строки
                // под превью и так читаются как одна группа.
                Card(
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.m, vertical = spacing.xs),
                ) {
                    Column(modifier = Modifier.padding(vertical = spacing.s)) {
                        SettingsChoiceRow(
                            icon = Icons.Filled.ArrowForward,
                            title = stringResource(R.string.settings_swipe_right),
                            value = stringResource(sides.right.labelRes()),
                            onClick = { openSide = SwipeSide.RIGHT },
                            testTag = "settings_swipe_right",
                        )
                        SettingsChoiceRow(
                            icon = Icons.Filled.ArrowBack,
                            title = stringResource(R.string.settings_swipe_left),
                            value = stringResource(sides.left.labelRes()),
                            onClick = { openSide = SwipeSide.LEFT },
                            testTag = "settings_swipe_left",
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.settings_swipe_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .padding(horizontal = spacing.m)
                            .padding(top = spacing.xs)
                            .testTag("swipe_actions_hint"),
                )
            }
        }
    }

    openSide?.let { side ->
        SettingsChoiceSheet(
            title =
                stringResource(
                    if (side == SwipeSide.RIGHT) R.string.settings_swipe_right else R.string.settings_swipe_left,
                ),
            options =
                SwipeAction.entries.map { action ->
                    SettingsChoice(
                        action,
                        stringResource(action.labelRes()),
                        "swipe_${side.name.lowercase()}_${action.name}",
                    )
                },
            selected = if (side == SwipeSide.RIGHT) sides.right else sides.left,
            onSelect = { action ->
                // Правый край — это «начало» только в LTR; в RTL края зеркалятся.
                val editsStart = (side == SwipeSide.RIGHT) == sides.rightIsStart
                if (editsStart) {
                    viewModel.onSwipeStartSelected(action)
                } else {
                    viewModel.onSwipeEndSelected(action)
                }
                openSide = null
            },
            onDismiss = { openSide = null },
        )
    }
}

/** Два кадра: свайп вправо открывает панель слева и наоборот. */
@Composable
private fun SwipePreview(
    sides: SwipeSides,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    Column(modifier = modifier.fillMaxWidth()) {
        SwipePreviewFrame(
            action = sides.right,
            panelAtStart = true,
            caption = stringResource(R.string.settings_swipe_right),
            testTag = "swipe_preview_right",
        )
        Spacer(modifier = Modifier.height(spacing.m))
        SwipePreviewFrame(
            action = sides.left,
            panelAtStart = false,
            caption = stringResource(R.string.settings_swipe_left),
            testTag = "swipe_preview_left",
        )
    }
}

/**
 * Кадр «карточка сдвинута, панель открылась»: так видно и сторону, и действие.
 * [panelAtStart] — панель у начала строки; карточка при этом уезжает к концу.
 */
@Composable
private fun SwipePreviewFrame(
    action: SwipeAction,
    panelAtStart: Boolean,
    caption: String,
    testTag: String,
) {
    val spacing = LocalSpacing.current
    val icon = action.icon()
    val panelColor =
        if (icon == null) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            action.accentColor().copy(alpha = 0.16f)
        }

    Column(modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(PREVIEW_HEIGHT)
                    .clip(MaterialTheme.shapes.medium)
                    .background(panelColor),
        ) {
            Box(
                modifier =
                    Modifier
                        .align(if (panelAtStart) Alignment.CenterStart else Alignment.CenterEnd)
                        .width(PREVIEW_PANEL_WIDTH)
                        .fillMaxHeight()
                        .padding(horizontal = spacing.s),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    BrandIcon(
                        imageVector = icon,
                        contentDescription = null,
                        color = action.accentColor(),
                        modifier = Modifier.size(PREVIEW_ICON),
                    )
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                // Без рамки карточка сливается с фоном экрана: в списке контраст даёт
                // соседняя строка, а в превью его нет.
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (panelAtStart) PREVIEW_PANEL_WIDTH else 0.dp,
                            end = if (panelAtStart) 0.dp else PREVIEW_PANEL_WIDTH,
                        ),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = spacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(PREVIEW_AVATAR)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                    )
                    Spacer(modifier = Modifier.width(spacing.m))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        PreviewBar(widthFraction = 0.5f, height = 7.dp)
                        PreviewBar(widthFraction = 0.3f, height = 5.dp)
                    }
                }
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = spacing.xs),
        )
    }
}

/** Полоска вместо имени и телефона: превью не должно зависеть от длины локали. */
@Composable
private fun PreviewBar(
    widthFraction: Float,
    height: Dp,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth(widthFraction)
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
    )
}

private val PREVIEW_HEIGHT = 52.dp
private val PREVIEW_PANEL_WIDTH = 60.dp
private val PREVIEW_AVATAR = 28.dp
private val PREVIEW_ICON = 20.dp
