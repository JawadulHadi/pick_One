package com.example

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.PickOneTheme
import kotlinx.coroutines.launch

@Composable
fun PickOneRoute(
    viewModel: PickOneViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    PickOneScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onInputChanged = viewModel::onInputChanged,
        onAddOption = viewModel::addOption,
        onLoadPreset = { preset ->
            val previousOptions = viewModel.loadPreset(preset)
            if (previousOptions.isNotEmpty() && uiState.activePresetId != preset.id) {
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(
                            R.string.preset_loaded_message,
                            context.getString(preset.titleRes),
                        ),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreOptions(previousOptions)
                    }
                }
            }
        },
        onRemoveOption = viewModel::removeOption,
        onClearAll = viewModel::clearAll,
        onPickOne = viewModel::pickOne,
        onToggleSound = viewModel::toggleSound,
        modifier = modifier,
    )
}

@Composable
fun PickOneScreen(
    uiState: PickOneUiState,
    onInputChanged: (String) -> Unit,
    onAddOption: () -> Unit,
    onLoadPreset: (OptionPreset) -> Unit,
    onRemoveOption: (Long) -> Unit,
    onClearAll: () -> Unit,
    onPickOne: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val soundPlayer = rememberSoundEffectsPlayer()

    LaunchedEffect(uiState.highlightedOptionId, uiState.isShuffling) {
        if (uiState.isShuffling && uiState.highlightedOptionId != null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (uiState.isSoundEnabled) {
                soundPlayer.playShuffleTick()
            }
        }
    }

    LaunchedEffect(uiState.pickCount) {
        if (uiState.pickCount > 0 && !uiState.isShuffling && uiState.winnerOptionId != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (uiState.isSoundEnabled) {
                soundPlayer.playRevealChime()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .drawBehind {
                // Subtle warm radial atmosphere at the top edge
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colorScheme.primaryContainer.copy(alpha = 0.5f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.04f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.85f, size.height * 0.04f),
                )
            },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = colorScheme.secondary,
                        contentColor = colorScheme.onSecondary,
                        actionColor = colorScheme.tertiaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 20.dp),
                ) {
                    TopHeader(
                        hasOptions = uiState.options.isNotEmpty(),
                        isSoundEnabled = uiState.isSoundEnabled,
                        onToggleSound = onToggleSound,
                        onClearAll = {
                            keyboardController?.hide()
                            onClearAll()
                        },
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedVisibility(
                        visible = uiState.displayedPick != null,
                        enter = fadeIn(tween(180)) + expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ) + scaleIn(initialScale = 0.94f),
                        exit = fadeOut(tween(150)) + shrinkVertically(),
                    ) {
                        Column {
                            uiState.displayedPick?.let { pick ->
                                ResultCard(
                                    pickLabel = pick.label,
                                    isShuffling = uiState.isShuffling,
                                    pickCount = uiState.pickCount,
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }

                    AddOptionBar(
                        text = uiState.inputText,
                        error = uiState.inputError,
                        onTextChanged = onInputChanged,
                        onAdd = onAddOption,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    QuickPresetsRow(
                        activePresetId = uiState.activePresetId,
                        onSelectPreset = { preset ->
                            keyboardController?.hide()
                            onLoadPreset(preset)
                        },
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Main middle list area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                    if (uiState.options.isEmpty()) {
                        EmptyOptionsState(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("options_list"),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item(key = "section_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.options_section_title),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colorScheme.onSurfaceVariant,
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = colorScheme.surfaceContainerHigh,
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.options_count,
                                                    uiState.options.size,
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colorScheme.onSurface,
                                                modifier = Modifier.padding(
                                                    horizontal = 9.dp,
                                                    vertical = 3.dp,
                                                ),
                                            )
                                        }
                                    }

                                    if (uiState.options.size == 1) {
                                        Text(
                                            text = stringResource(R.string.need_more_options_hint),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            itemsIndexed(
                                items = uiState.options,
                                key = { _, option -> option.id },
                            ) { index, option ->
                                val isHighlighted = uiState.isShuffling &&
                                    uiState.highlightedOptionId == option.id
                                val isWinner = !uiState.isShuffling &&
                                    uiState.winnerOptionId == option.id

                                OptionRow(
                                    index = index + 1,
                                    option = option,
                                    isHighlighted = isHighlighted,
                                    isWinner = isWinner,
                                    onRemove = { onRemoveOption(option.id) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }

                // Bottom CTA anchored cleanly above navigation bar
                    BottomPickBar(
                        canPick = uiState.canPick,
                        isShuffling = uiState.isShuffling,
                        hasWinner = uiState.winnerOptionId != null && !uiState.isShuffling,
                        onPickOne = {
                            keyboardController?.hide()
                            onPickOne()
                        },
                    )
                }
            }
        }

        // Celebratory confetti overlay bursting from the result card without blocking taps
        ConfettiBurstOverlay(
            triggerKey = if (uiState.winnerOptionId != null && !uiState.isShuffling) {
                uiState.pickCount
            } else {
                0
            },
            isDarkTheme = isDark,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun TopHeader(
    hasOptions: Boolean,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onClearAll: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = hasOptions,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
                exit = fadeOut(tween(140)),
            ) {
                TextButton(
                    onClick = onClearAll,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("clear_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_clear_all),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = stringResource(
                        if (isSoundEnabled) R.string.sound_on_desc else R.string.sound_off_desc,
                    ),
                    tint = if (isSoundEnabled) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun ResultCard(
    pickLabel: String,
    isShuffling: Boolean,
    pickCount: Int,
) {
    val colorScheme = MaterialTheme.colorScheme
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(pickCount, isShuffling) {
        if (!isShuffling && pickCount > 0) {
            popScale.snapTo(0.92f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    val containerColor by animateColorAsState(
        targetValue = if (isShuffling) colorScheme.surfaceContainerHigh else colorScheme.primaryContainer,
        animationSpec = tween(220),
        label = "result_container_color",
    )

    val borderColor by animateColorAsState(
        targetValue = if (isShuffling) colorScheme.outline else colorScheme.primary.copy(alpha = 0.45f),
        animationSpec = tween(220),
        label = "result_border_color",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "shuffle_spin")
    val spinDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin_degrees",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = if (isShuffling) 1.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .semantics {
                liveRegion = LiveRegionMode.Polite
            }
            .testTag("result_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = if (isShuffling) {
                    colorScheme.surface
                } else {
                    colorScheme.primary
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (isShuffling) {
                            Icons.Rounded.Refresh
                        } else {
                            Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = if (isShuffling) {
                            colorScheme.onSurfaceVariant
                        } else {
                            colorScheme.onPrimary
                        },
                        modifier = Modifier
                            .size(15.dp)
                            .graphicsLayer {
                                rotationZ = if (isShuffling) spinDegrees else 0f
                            },
                    )
                    Text(
                        text = stringResource(
                            if (isShuffling) {
                                R.string.result_label_picking
                            } else {
                                R.string.result_label_winner
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isShuffling) {
                            colorScheme.onSurfaceVariant
                        } else {
                            colorScheme.onPrimary
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = pickLabel,
                transitionSpec = {
                    if (isShuffling) {
                        (slideInVertically(tween(55)) { it / 2 } + fadeIn(tween(45)))
                            .togetherWith(slideOutVertically(tween(45)) { -it / 2 } + fadeOut(tween(40)))
                    } else {
                        (scaleIn(initialScale = 0.88f, animationSpec = tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)))
                            .togetherWith(fadeOut(tween(100)))
                    }
                },
                label = "picked_option_text",
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.displayMedium,
                    color = if (isShuffling) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onPrimaryContainer
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("result_text"),
                )
            }
        }
    }
}

@Composable
private fun AddOptionBar(
    text: String,
    error: InputError?,
    onTextChanged: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val inputDesc = stringResource(R.string.option_input_content_desc)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChanged,
                placeholder = {
                    Text(
                        text = stringResource(R.string.option_input_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                singleLine = true,
                isError = error != null,
                shape = RoundedCornerShape(18.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface,
                    errorContainerColor = colorScheme.surface,
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outlineVariant,
                    cursorColor = colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onAdd() },
                ),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = inputDesc }
                    .testTag("option_input"),
            )

            FilledTonalButton(
                onClick = onAdd,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.secondary,
                    contentColor = colorScheme.onSecondary,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("add_option_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_add),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }

        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn(tween(150)) + expandVertically(),
            exit = fadeOut(tween(120)) + shrinkVertically(),
        ) {
            Text(
                text = when (error) {
                    InputError.BLANK -> stringResource(R.string.blank_option_hint)
                    InputError.DUPLICATE -> stringResource(R.string.duplicate_option_hint)
                    null -> ""
                },
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(start = 12.dp, top = 6.dp),
            )
        }
    }
}

@Composable
private fun QuickPresetsRow(
    activePresetId: String?,
    onSelectPreset: (OptionPreset) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.presets_section_title),
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("presets_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(
                items = QuickOptionPresets,
                key = { preset -> preset.id },
            ) { preset ->
                val isSelected = activePresetId == preset.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPreset(preset) },
                    label = {
                        Text(
                            text = stringResource(preset.titleRes),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = preset.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colorScheme.surfaceContainerLow,
                        labelColor = colorScheme.onSurface,
                        iconColor = colorScheme.primary,
                        selectedContainerColor = colorScheme.primaryContainer,
                        selectedLabelColor = colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = colorScheme.primary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = colorScheme.outlineVariant,
                        selectedBorderColor = colorScheme.primary.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.testTag("preset_chip_${preset.id}"),
                )
            }
        }
    }
}

@Composable
private fun OptionRow(
    index: Int,
    option: DecisionOption,
    isHighlighted: Boolean,
    isWinner: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    val backgroundColor by animateColorAsState(
        targetValue = when {
            isWinner -> colorScheme.primaryContainer
            isHighlighted -> colorScheme.tertiaryContainer
            else -> colorScheme.surface
        },
        animationSpec = tween(durationMillis = if (isHighlighted) 40 else 180),
        label = "row_bg",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isWinner -> colorScheme.primary
            isHighlighted -> colorScheme.tertiary
            else -> colorScheme.outlineVariant
        },
        animationSpec = tween(durationMillis = if (isHighlighted) 40 else 180),
        label = "row_border",
    )

    val badgeColor by animateColorAsState(
        targetValue = when {
            isWinner -> colorScheme.primary
            isHighlighted -> colorScheme.tertiary
            else -> colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(durationMillis = if (isHighlighted) 40 else 180),
        label = "badge_bg",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = BorderStroke(if (isWinner || isHighlighted) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("option_item_${option.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                if (isWinner) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = index.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighlighted) {
                            colorScheme.onTertiary
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = option.label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isWinner || isHighlighted) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                ),
                color = when {
                    isWinner -> colorScheme.onPrimaryContainer
                    isHighlighted -> colorScheme.onTertiaryContainer
                    else -> colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("remove_option_${option.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_remove_option, option.label),
                    tint = if (isWinner) {
                        colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    } else {
                        colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyOptionsState(
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .testTag("empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            modifier = Modifier.size(136.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_choices_1797749110153),
                contentDescription = stringResource(R.string.empty_illustration_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.empty_state_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.empty_state_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BottomPickBar(
    canPick: Boolean,
    isShuffling: Boolean,
    hasWinner: Boolean,
    onPickOne: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = onPickOne,
            enabled = canPick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                disabledContainerColor = colorScheme.surfaceContainerHigh,
                disabledContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 0.dp,
                disabledElevation = 0.dp,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("pick_one_button"),
        ) {
            Icon(
                imageVector = if (hasWinner) Icons.Rounded.Refresh else Icons.Rounded.Casino,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = when {
                    isShuffling -> stringResource(R.string.action_picking)
                    hasWinner -> stringResource(R.string.action_pick_again)
                    else -> stringResource(R.string.action_pick_one)
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickOneEmptyPreview() {
    PickOneTheme {
        PickOneScreen(
            uiState = PickOneUiState(),
            onInputChanged = {},
            onAddOption = {},
            onLoadPreset = {},
            onRemoveOption = {},
            onClearAll = {},
            onPickOne = {},
            onToggleSound = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PickOneWinnerPreview() {
    PickOneTheme {
        PickOneScreen(
            uiState = PickOneUiState(
                options = listOf(
                    DecisionOption(1L, "Pizza"),
                    DecisionOption(2L, "Sushi"),
                    DecisionOption(3L, "Tacos"),
                ),
                activePresetId = "eat",
                winnerOptionId = 3L,
                pickCount = 1,
            ),
            onInputChanged = {},
            onAddOption = {},
            onLoadPreset = {},
            onRemoveOption = {},
            onClearAll = {},
            onPickOne = {},
            onToggleSound = {},
        )
    }
}
