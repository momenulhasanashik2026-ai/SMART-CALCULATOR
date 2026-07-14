package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HistoryItem

// Redefined Premium Color Scheme Constants
private val ObsidianBgDark = Color(0xFF07090E)
private val DeepSlateDark = Color(0xFF121520)
private val NumberBtnBgDark = Color(0xFF1A1D29)
private val FuncBtnBgDark = Color(0xFF282C3D)
private val TextOffWhiteDark = Color(0xFFF1F5F9)
private val TextMutedDark = Color(0xFF64748B)

private val FrostWhiteLight = Color(0xFFF8FAFC)
private val SilverSlateLight = Color(0xFFE2E8F0)
private val NumberBtnBgLight = Color(0xFFF1F5F9)
private val FuncBtnBgLight = Color(0xFFE2E8F0)
private val TextCharcoalLight = Color(0xFF0F172A)
private val TextMutedLight = Color(0xFF94A3B8)

private val OperatorOrange = Color(0xFFFF9F0A)
private val AccentCyan = Color(0xFF00E5FF)
private val ClearRed = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsState()
    val result by viewModel.result.collectAsState()
    val previousExpression by viewModel.previousExpression.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val historySearchQuery by viewModel.historySearchQuery.collectAsState()
    val filteredHistoryList by viewModel.filteredHistory.collectAsState(initial = emptyList())

    val haptic = LocalHapticFeedback.current
    var showHistorySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // Map theme colors dynamically
    val backgroundColor = if (isDarkMode) ObsidianBgDark else FrostWhiteLight
    val displayBgColor = if (isDarkMode) DeepSlateDark.copy(alpha = 0.8f) else SilverSlateLight.copy(alpha = 0.8f)
    val textColor = if (isDarkMode) TextOffWhiteDark else TextCharcoalLight
    val textMutedColor = if (isDarkMode) TextMutedDark else TextMutedLight
    val borderColor = if (isDarkMode) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    val buttons = listOf(
        listOf("C", "(", ")", "⌫"),
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf(".", "0", "=", "+")
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDarkMode) {
                        listOf(ObsidianBgDark, DeepSlateDark)
                    } else {
                        listOf(FrostWhiteLight, SilverSlateLight)
                    }
                )
            )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Smart Calculator",
                            color = textColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        // Theme Toggle Button with elegant icon transitions
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.toggleTheme()
                            },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme",
                                tint = if (isDarkMode) Color(0xFFFFD60A) else Color(0xFF5856D6)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showHistorySheet = true
                            },
                            modifier = Modifier.testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History",
                                tint = AccentCyan
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = textColor
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // Glassmorphic Upper Display Card Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.6f)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .border(1.dp, borderColor, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(displayBgColor),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Previous Equation Result
                        AnimatedVisibility(
                            visible = previousExpression.isNotEmpty(),
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Text(
                                text = previousExpression,
                                color = textMutedColor,
                                fontSize = 18.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            )
                        }

                        // Main Expression Display Area
                        val scrollState = rememberScrollState()
                        LaunchedEffect(expression) {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }

                        Text(
                            text = expression.ifEmpty { "0" },
                            color = textColor,
                            fontSize = if (expression.length > 12) 32.sp else 44.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier
                                .horizontalScroll(scrollState)
                                .testTag("expression_display")
                        )

                        // Real-Time Calculated Live Preview
                        AnimatedVisibility(
                            visible = result.isNotEmpty(),
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                        ) {
                            Text(
                                text = if (result == "Error") "Error" else "= $result",
                                color = if (result == "Error") ClearRed else AccentCyan,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .testTag("result_display")
                            )
                        }
                    }
                }

                // Premium Tactical Buttons Grid Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(3.4f)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    buttons.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { symbol ->
                                CalculatorButton(
                                    symbol = symbol,
                                    isDarkMode = isDarkMode,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onButtonPress(symbol)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("btn_$symbol")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Calculation History Bottom Sheet
        if (showHistorySheet) {
            ModalBottomSheet(
                onDismissRequest = { showHistorySheet = false },
                sheetState = sheetState,
                containerColor = if (isDarkMode) DeepSlateDark else FrostWhiteLight,
                scrimColor = Color.Black.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp)
                ) {
                    // Title Header with Quick Clear
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Calculation History",
                            color = textColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (filteredHistoryList.isNotEmpty() || historySearchQuery.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.clearHistory()
                                }
                            ) {
                                Text(
                                    text = "Clear All",
                                    color = ClearRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Embedded Search Field with Clear Trigger
                    OutlinedTextField(
                        value = historySearchQuery,
                        onValueChange = { viewModel.setHistorySearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input"),
                        placeholder = { Text("Search equations...", color = textMutedColor) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = textMutedColor
                            )
                        },
                        trailingIcon = {
                            if (historySearchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setHistorySearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = textMutedColor
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedContainerColor = if (isDarkMode) NumberBtnBgDark else NumberBtnBgLight,
                            unfocusedContainerColor = if (isDarkMode) NumberBtnBgDark else NumberBtnBgLight,
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = borderColor
                        ),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = borderColor)

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredHistoryList.isEmpty()) {
                        // Empty State View
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = textMutedColor,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (historySearchQuery.isNotEmpty()) "No matches found" else "No history yet",
                                color = textColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (historySearchQuery.isNotEmpty()) "Try searching for another calculation." else "Your calculations will save here automatically.",
                                color = textMutedColor,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredHistoryList, key = { it.id }) { item ->
                                SwipeToDismissHistoryRow(
                                    item = item,
                                    isDarkMode = isDarkMode,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.selectHistoryItem(item)
                                        showHistorySheet = false
                                    },
                                    onDismiss = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.deleteHistoryItem(item.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOperator = symbol in listOf("÷", "×", "-", "+", "=")
    val isClearOrDelete = symbol in listOf("C", "⌫")

    // Dynamic coloring matching premium palettes
    val containerColor = when {
        symbol == "=" -> OperatorOrange
        isOperator -> {
            if (isDarkMode) OperatorOrange.copy(alpha = 0.15f) else OperatorOrange.copy(alpha = 0.12f)
        }
        isClearOrDelete -> {
            if (isDarkMode) ClearRed.copy(alpha = 0.15f) else ClearRed.copy(alpha = 0.12f)
        }
        else -> {
            if (isDarkMode) NumberBtnBgDark else NumberBtnBgLight
        }
    }

    val contentColor = when {
        symbol == "=" -> Color.White
        isOperator -> OperatorOrange
        isClearOrDelete -> ClearRed
        else -> {
            if (isDarkMode) TextOffWhiteDark else TextCharcoalLight
        }
    }

    // Interactive scale transitions on press
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = tween(100),
        label = "ButtonScale"
    )

    Box(
        modifier = modifier
            .scale(animatedScale)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (symbol == "⌫") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = symbol,
                color = contentColor,
                fontSize = if (isOperator && symbol != "=") 28.sp else 24.sp,
                fontWeight = if (isOperator || isClearOrDelete) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDismissHistoryRow(
    item: HistoryItem,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> ClearRed.copy(alpha = 0.2f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = ClearRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) {
        val rowBg = if (isDarkMode) NumberBtnBgDark.copy(alpha = 0.6f) else NumberBtnBgLight.copy(alpha = 0.6f)
        val rowBorder = if (isDarkMode) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(rowBg)
                .border(1.dp, rowBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.expression,
                    color = if (isDarkMode) TextMutedDark else TextMutedLight,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Text(
                    text = "= ${item.result}",
                    color = AccentCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = "Swipe left to delete",
                tint = if (isDarkMode) TextMutedDark.copy(alpha = 0.5f) else TextMutedLight.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
