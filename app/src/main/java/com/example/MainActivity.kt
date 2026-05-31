package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.GeminiManager
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.sqrt

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainDashboardScreen()
            }
        }
    }
}

enum class NavigationTab(val label: String, val icon: ImageVector) {
    COMPS("Comps", Icons.Default.List),
    ITEMS("Items", Icons.Default.Info),
    AUGMENTS("Augments", Icons.Default.Star),
    UNITS("Units", Icons.Default.AccountBox),
    AI_COACH("AI Coach", Icons.Default.Favorite),
    TRACKER("Tracker", Icons.Default.Search),
    BUILDER("Builder", Icons.Default.Build)
}

@Composable
fun MainDashboardScreen() {
    var activeTab by remember { mutableStateOf(NavigationTab.COMPS) }
    var isDownloadDialogOpened by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        bottomBar = {
            // Mobile bottom bar layout matching modern responsive constraints
            NavigationBar(
                containerColor = MidnightSlate,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGold,
                            selectedTextColor = PrimaryGold,
                            indicatorColor = DeepGray,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBackground, MidnightSlate)
                    )
                )
        ) {
            // Elegant top menu bar
            HeaderView(onDownloadClick = { isDownloadDialogOpened = true })

            // Main display content switching statefully
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (activeTab) {
                    NavigationTab.COMPS -> CompsScreen()
                    NavigationTab.ITEMS -> ItemsScreen()
                    NavigationTab.AUGMENTS -> AugmentsScreen()
                    NavigationTab.UNITS -> UnitsScreen()
                    NavigationTab.AI_COACH -> AiCoachScreen()
                    NavigationTab.TRACKER -> MatchTrackerScreen()
                    NavigationTab.BUILDER -> TeamBuilderScreen()
                }
            }
        }
    }

    if (isDownloadDialogOpened) {
        PCAppDownloadDialog(onDismiss = { isDownloadDialogOpened = false })
    }
}

@Composable
fun HeaderView(onDownloadClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp)
            .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
            .background(MidnightSlate, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PrimaryGold)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🍳", // Symbolic classic frying pan frying spatulas launcher logo
                    fontSize = 20.sp,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "MetaTFT Companion",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Live Match Intelligence • Set 13",
                    color = PrimaryGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .border(1.dp, PrimaryGold, RoundedCornerShape(8.dp))
                    .background(PrimaryGold.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PATCH 15.2",
                    color = PrimaryGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryGold)
                    .clickable { onDownloadClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("download_pc_trigger"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "💻",
                    fontSize = 11.sp
                )
                Text(
                    text = "TRỢ LÝ OVERLAY",
                    color = DarkBackground,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun CompsScreen() {
    var selectedTierFilter by remember { mutableStateOf("All") }
    val filteredComps = remember(selectedTierFilter) {
        if (selectedTierFilter == "All") {
            TftDatabase.allComps
        } else {
            TftDatabase.allComps.filter { it.tier == selectedTierFilter }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Meta Team Comps",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Explore the best Teamfight Tactics comps analyzed from millions of games updated in real time.",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Tier filter chips
        Row(
            modifier = Modifier.padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "S", "A").forEach { tier ->
                val isSelected = selectedTierFilter == tier
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) PrimaryGold else DeepGray)
                        .clickable { selectedTierFilter = tier }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .testTag("filter_comp_$tier")
                ) {
                    Text(
                        text = if (tier == "All") "All Tiers" else "$tier-Tier",
                        color = if (isSelected) DarkBackground else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredComps) { comp ->
                CompCardLayout(comp = comp)
            }
        }
    }
}

@Composable
fun CompCardLayout(comp: TftComp) {
    var isExpanded by remember { mutableStateOf(false) }
    val outlineBorderColor = when (comp.tier) {
        "S" -> TierS
        "A" -> TierA
        else -> TierB
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, outlineBorderColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded }
            .testTag("comp_card_${comp.id}"),
        colors = CardDefaults.cardColors(containerColor = MidnightSlate),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Tier badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(outlineBorderColor)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = comp.tier,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = comp.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = comp.playstyle,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Stats columns
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatDisplay("Avg Place", "${comp.avgPlacement}", outlineBorderColor)
                    StatDisplay("Win %", "${comp.winRate}%", TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Champions row (horizontal alignment)
            Text(
                text = "Key Champions:",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(comp.keyChampions) { champWithItems ->
                    ChampBadge(champ = champWithItems)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Traits lists
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(comp.activeTraits) { trait ->
                    Box(
                        modifier = Modifier
                            .background(DeepGray, RoundedCornerShape(6.dp))
                            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${trait.level} ${trait.traitName}",
                            color = PrimaryGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Expanded view layout (Board positions + early advice)
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
                        .background(DarkBackground, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Divider(color = LightGrayBorder, modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        text = "Early Game Pivot Advice:",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = comp.earlyGameAdvice,
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Suggested Comps Hex Arena Placement:",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Hex Board Arena positioning depiction
                    HexBoardView(placedUnits = comp.hexPositions)
                }
            }
        }
    }
}

@Composable
fun StatDisplay(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun ChampBadge(champ: TftUnitWithItems) {
    val costBorderColor = when (champ.cost) {
        1 -> Color(0xFF9E9E9E) // Gray
        2 -> Color(0xFF4CAF50) // Green
        3 -> Color(0xFF2196F3) // Blue
        4 -> Color(0xFF9C27B0) // Purple
        5 -> PrimaryGold // Gold
        else -> Color.White
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(60.dp)
    ) {
        // Champion round avatar representing thumbnail
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(DeepGray)
                .border(2.dp, costBorderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = champ.unitName.take(3).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = champ.unitName,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        // Show carries items
        if (champ.items.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                champ.items.take(3).forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(PrimaryGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.take(1),
                            color = DarkBackground,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HexBoardView(placedUnits: List<HexPos>, isInteractive: Boolean = false, onHexClick: (Int, Int) -> Unit = {_,_ ->}) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val startYPx = with(density) { 24.dp.toPx() }
    val startXPx = with(density) { 24.dp.toPx() }

    var boardModifier = Modifier.fillMaxSize()

    if (isInteractive) {
        boardModifier = boardModifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = { offset ->
                    val width = size.width.toFloat()
                    val gridRows = 4
                    val gridCols = 7
                    val hexRadius = width / (gridCols + 1) / sqrt(3f)
                    val hSpacing = hexRadius * sqrt(3f)
                    val vSpacing = hexRadius * 1.5f

                    var closestRow = -1
                    var closestCol = -1
                    var minDistance = Float.MAX_VALUE

                    for (r in 0 until gridRows) {
                        val rowOffset = if (r % 2 == 1) hSpacing / 2f else 0f
                        for (c in 0 until gridCols) {
                            val cx = startXPx + c * hSpacing + rowOffset
                            val cy = startYPx + r * vSpacing
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            val dist = sqrt(dx * dx + dy * dy)
                            if (dist < minDistance) {
                                minDistance = dist
                                closestRow = r
                                closestCol = c
                            }
                        }
                    }

                    if (closestRow != -1 && closestCol != -1 && minDistance < hexRadius * 1.2f) {
                        onHexClick(closestRow, closestCol)
                    }
                }
            )
        }
    }

    // Canvas drawn 4x7 hexagon battlefield
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(MidnightSlate, RoundedCornerShape(8.dp))
            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = boardModifier) {
            val width = size.width
            val height = size.height

            val gridRows = 4
            val gridCols = 7

            val hexRadius = width / (gridCols + 1) / sqrt(3f)
            val hSpacing = hexRadius * sqrt(3f)
            val vSpacing = hexRadius * 1.5f

            // Offset the whole board vertically
            val startY = 24.dp.toPx()
            val startX = 24.dp.toPx()

            // Draw clean hexagon visual grids
            for (r in 0 until gridRows) {
                val rowOffset = if (r % 2 == 1) hSpacing / 2f else 0f
                for (c in 0 until gridCols) {
                    val cx = startX + c * hSpacing + rowOffset
                    val cy = startY + r * vSpacing

                    // Draw Hex Outline
                    drawHexagon(cx, cy, hexRadius * 0.9f, LightGrayBorder.copy(alpha = 0.5f))
                }
            }

            // Draw unit markers
            placedUnits.forEach { pos ->
                if (pos.row in 0 until gridRows && pos.col in 0 until gridCols) {
                    val rowOffset = if (pos.row % 2 == 1) hSpacing / 2f else 0f
                    val cx = startX + pos.col * hSpacing + rowOffset
                    val cy = startY + pos.row * vSpacing

                    // Determine cost/color
                    val markerColor = if (pos.role == "Carry") TierS else TierC
                    // Fill center
                    drawCircle(
                        color = markerColor,
                        radius = hexRadius * 0.6f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = hexRadius * 0.6f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }

        // Draw names checklist overlay labels
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(DarkBackground.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                .padding(6.dp)
        ) {
            placedUnits.take(3).forEach { pos ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (pos.role == "Carry") TierS else TierC, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${pos.unitName} (R:${pos.row}, C:${pos.col})",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Helper canvas renderer
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHexagon(cx: Float, cy: Float, radius: Float, color: Color) {
    val path = androidx.compose.ui.graphics.Path()
    for (i in 0 until 6) {
        val angle = Math.toRadians((i * 60 - 30).toDouble())
        val x = cx + radius * Math.cos(angle).toFloat()
        val y = cy + radius * Math.sin(angle).toFloat()
        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    drawPath(path, color, style = Stroke(width = 1.dp.toPx()))
}

@Composable
fun ItemsScreen() {
    var componentA by remember { mutableStateOf<String?>(null) }
    var componentB by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val baseComponents = listOf(
        "B.F. Sword", "Chain Vest", "Giant's Belt", "Needlessly Large Rod",
        "Negatron Cloak", "Recurve Bow", "Sparring Gloves", "Tear of the Goddess"
    )

    // Combination recipe logic
    val resultItem = remember(componentA, componentB) {
        if (componentA != null && componentB != null) {
            TftDatabase.allItems.find { item ->
                item.components.contains(componentA) && item.components.contains(componentB)
            }
        } else null
    }

    val filteredItemsList = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            TftDatabase.allItems
        } else {
            TftDatabase.allItems.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Item Combiner & Database",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Select two base components to preview your slammable combination result.",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Base recipe interactive buttons
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSlate),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Recipe Bench (Component A + Component B)",
                    color = PrimaryGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Component A Selector
                    ComponentSelectorColumn(
                        label = "Component A",
                        selected = componentA,
                        options = baseComponents,
                        onSelected = { componentA = it }
                    )

                    // Plus sign symbol
                    Text(
                        "+",
                        color = PrimaryGold,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    // Component B Selector
                    ComponentSelectorColumn(
                        label = "Component B",
                        selected = componentB,
                        options = baseComponents,
                        onSelected = { componentB = it }
                    )
                }

                // Show resulting item recipe
                if (resultItem != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PrimaryGold, RoundedCornerShape(8.dp))
                            .background(LightGrayBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(PrimaryGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "👑",
                                fontSize = 20.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LOCKED RESULT: ${resultItem.name}",
                                color = PrimaryGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = resultItem.description,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Full items search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search item (e.g. Warmog)", color = TextSecondary) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_search_input"),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = MidnightSlate,
                    unfocusedContainerColor = MidnightSlate,
                    focusedIndicatorColor = PrimaryGold
                )
            )
        }

        // Stats scroll table
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(filteredItemsList) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepGray, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(PrimaryGold.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(item.description, color = TextSecondary, fontSize = 10.sp, maxLines = 2)
                        }
                    }

                    // Stat summary
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(text = "Place: ${item.avgPlacement}", color = PrimaryGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${item.pickRate}% pick", color = TextSecondary, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ComponentSelectorColumn(label: String, selected: String?, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.width(140.dp)) {
        Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                selected ?: "Choose Component",
                color = if (selected != null) PrimaryGold else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun AugmentsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    val filteredAugments = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            TftDatabase.allAugments
        } else {
            TftDatabase.allAugments.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Augment Tier Stats",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search augments (e.g. Cache)...", color = TextSecondary) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("augment_search_input"),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                focusedContainerColor = MidnightSlate,
                unfocusedContainerColor = MidnightSlate,
                focusedIndicatorColor = PrimaryGold
            )
        )

        // Augments Table List View
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredAugments) { aug ->
                val bannerColor = when (aug.tier) {
                    "Prismatic" -> TierS
                    "Gold" -> TierA
                    else -> TierC
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
                        .background(MidnightSlate, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(bannerColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = aug.tier.uppercase(),
                                    color = bannerColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = aug.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = aug.description,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Stats indicators
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.width(80.dp)
                    ) {
                        Text(
                            text = "Avg placement: ${aug.avgPlacement}",
                            color = PrimaryGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Top 4%: ${aug.top4Rate}%",
                            color = Color.White,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "Pick: ${aug.pickRate}%",
                            color = TextSecondary,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UnitsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUnits = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            TftDatabase.allUnits
        } else {
            TftDatabase.allUnits.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.traits.any { t -> t.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Champions Directory",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by champion or trait (e.g. Chem-Baron)...", color = TextSecondary) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                focusedContainerColor = MidnightSlate,
                unfocusedContainerColor = MidnightSlate,
                focusedIndicatorColor = PrimaryGold
            )
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredUnits) { unit ->
                val costColor = when (unit.cost) {
                    1 -> Color(0xFF9E9E9E)
                    2 -> Color(0xFF4CAF50)
                    3 -> Color(0xFF2196F3)
                    4 -> Color(0xFF9C27B0)
                    5 -> PrimaryGold
                    else -> Color.White
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightSlate, RoundedCornerShape(12.dp))
                        .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(costColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${unit.cost}",
                                    color = DarkBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    unit.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    unit.traits.joinToString(" • "),
                                    color = PrimaryGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Best in Slot Items title
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            unit.recommendedItems.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .background(DeepGray, RoundedCornerShape(4.dp))
                                        .border(0.5.dp, PrimaryGold.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(item, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Ability: ${unit.abilityName}",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = unit.abilityDescription,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AiCoachScreen() {
    val coroutineScope = rememberCoroutineScope()
    var slammableItems = remember { mutableStateListOf<String>() }
    var desiredTraits = remember { mutableStateListOf<String>() }
    var contextText by remember { mutableStateOf("") }
    var coachingResult by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val keyTftItems = listOf("Infinity Edge", "Spear of Shojin", "Rabadon's Deathcap", "Bloodthirster", "Warmog's Armor", "Blue Buff")
    val keyTftTraits = listOf("Chem-Baron", "Family", "Academy", "Enforcer", "Rebel", "Visionary", "Pit Fighter")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                text = "🍳 Gemini AI Smart Coach",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Analyze your current bench, item components, and traits with the Gemini 3.5 Flash engine for instant Pivot recommendations.",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MidnightSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bench Slammable Items (Select items you hold):",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Grid flow list
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyTftItems.take(3).forEach { item ->
                            val isSelected = slammableItems.contains(item)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) slammableItems.remove(item) else slammableItems.add(item)
                                },
                                label = { Text(item, fontSize = 9.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyTftItems.drop(3).forEach { item ->
                            val isSelected = slammableItems.contains(item)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) slammableItems.remove(item) else slammableItems.add(item)
                                },
                                label = { Text(item, fontSize = 9.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Active core Synergies you hold:",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Traits chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyTftTraits.take(4).forEach { trait ->
                            val isSelected = desiredTraits.contains(trait)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) desiredTraits.remove(trait) else desiredTraits.add(trait)
                                },
                                label = { Text(trait, fontSize = 9.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyTftTraits.drop(4).forEach { trait ->
                            val isSelected = desiredTraits.contains(trait)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) desiredTraits.remove(trait) else desiredTraits.add(trait)
                                },
                                label = { Text(trait, fontSize = 9.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Any extra context details (Optional):",
                        color = PrimaryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    TextField(
                        value = contextText,
                        onValueChange = { contextText = it },
                        placeholder = { Text("e.g. Lost streaking 8 loss on Stage 3, currently level 7 with 40 gold.", color = TextSecondary, fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            focusedContainerColor = DeepGray,
                            unfocusedContainerColor = DeepGray
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                coachingResult = GeminiManager.queryTftCoach(
                                    selectedItems = slammableItems,
                                    selectedTraits = desiredTraits,
                                    additionalContext = contextText
                                )
                                isLoading = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_ai_coach"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = DarkBackground, modifier = Modifier.size(20.dp))
                        } else {
                            Text("PROMPT GEMINI AI COACH", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Show Coach recommendation results
        if (coachingResult.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightSlate),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Challenger Tactical Report", color = PrimaryGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .background(Color.Green.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("REAL-TIME", color = Color.Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = coachingResult,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchTrackerScreen() {
    var summonerName by remember { mutableStateOf("") }
    var tagLine by remember { mutableStateOf("TFT") }
    var searchResult by remember { mutableStateOf<PlayerResult?>(null) }
    var hasSearched by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Leaderboard & Profile Lookup",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Search live profiles in the region. Ex: (Faker#KR1, Doublelift#NA1, MetaSpencer#TFT)",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search inputs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = summonerName,
                onValueChange = { summonerName = it },
                placeholder = { Text("Game Name (e.g. faker)", color = TextSecondary) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("summoner_name_input"),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    focusedContainerColor = MidnightSlate,
                    unfocusedContainerColor = MidnightSlate
                )
            )

            Text(
                "#",
                color = TextSecondary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            TextField(
                value = tagLine,
                onValueChange = { tagLine = it },
                placeholder = { Text("Tag (KR1)", color = TextSecondary) },
                singleLine = true,
                modifier = Modifier
                    .width(100.dp)
                    .testTag("summoner_tag_input"),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    focusedContainerColor = MidnightSlate,
                    unfocusedContainerColor = MidnightSlate
                )
            )

            Button(
                onClick = {
                    if (summonerName.trim().isEmpty()) {
                        Toast.makeText(context, "Please enter a summoner name first!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    searchResult = TftDatabase.getSimulatedPlayer(summonerName, tagLine)
                    hasSearched = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                modifier = Modifier.testTag("search_tracker_button")
            ) {
                Text("Search", fontWeight = FontWeight.Bold)
            }
        }

        // Search Results layout
        if (hasSearched && searchResult != null) {
            val result = searchResult!!
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    // Profile Overview Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MidnightSlate),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = result.username,
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp
                                        )
                                        Text(
                                            text = "#${result.tagline}",
                                            color = PrimaryGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${result.tier} - ${result.lp} LP",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = result.rankNum,
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                // Shimmer crown gold icon representing high rank
                                Text("👑", fontSize = 48.sp)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = LightGrayBorder)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Stats Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatBox("Win Rate", "${result.winRate}%", PrimaryGold)
                                StatBox("Top 4%", "${result.top4Rate}%", Color.Green)
                                StatBox("Avg Placement", "${result.avgPlacement}", TierS)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // LP Trend continuous line canvas drawing
                            Text(
                                text = "LP history trend (Simulated):",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .background(DarkBackground, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val points = listOf(
                                        Offset(0f, 60.dp.toPx()),
                                        Offset(40.dp.toPx(), 45.dp.toPx()),
                                        Offset(80.dp.toPx(), 55.dp.toPx()),
                                        Offset(120.dp.toPx(), 20.dp.toPx()),
                                        Offset(160.dp.toPx(), 10.dp.toPx()),
                                        Offset(200.dp.toPx(), 30.dp.toPx()),
                                        Offset(240.dp.toPx(), 15.dp.toPx()),
                                        Offset(280.dp.toPx(), 5f)
                                    )

                                    // Draw background guide lines
                                    drawLine(
                                        color = LightGrayBorder,
                                        start = Offset(0f, 40.dp.toPx()),
                                        end = Offset(size.width, 40.dp.toPx()),
                                        strokeWidth = 0.5.dp.toPx()
                                    )

                                    // Draw line connecting the trend dots
                                    for (i in 0 until points.size - 1) {
                                        drawLine(
                                            color = PrimaryGold,
                                            start = points[i],
                                            end = points[i + 1],
                                            strokeWidth = 3.dp.toPx()
                                        )
                                    }

                                    // Draw glowing point dots
                                    points.forEach { pt ->
                                        drawCircle(color = PrimaryGold, radius = 4.dp.toPx(), center = pt)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Recent Sim Match History:",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Match History List Items
                items(result.matches) { match ->
                    val borderAccent = if (match.placement <= 4) Color.Green else Color.Red
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(containerColor = MidnightSlate),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Placement label
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (match.placement <= 4) Color.Green.copy(alpha = 0.2f)
                                                else Color.Red.copy(alpha = 0.2f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "#${match.placement} Place",
                                            color = if (match.placement <= 4) Color.Green else Color.Red,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = match.compName,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${match.gameMode} • ${match.duration}",
                                            color = TextSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Text(
                                    text = if (match.lpChange >= 0) "+${match.lpChange} LP" else "${match.lpChange} LP",
                                    color = if (match.lpChange >= 0) Color.Green else Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Champions deployed
                            Text(
                                text = "Units on board: " + match.unitsPlayed.joinToString(", "),
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            // Items combined in game
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                match.itemsSimulated.forEach { itm ->
                                    Box(
                                        modifier = Modifier
                                            .background(DeepGray, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(itm, color = PrimaryGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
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
fun StatBox(label: String, value: String, highlightColor: Color) {
    Box(
        modifier = Modifier
            .background(DarkBackground, RoundedCornerShape(8.dp))
            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = highlightColor, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun TeamBuilderScreen() {
    // Interactive Team builder hex planner
    var boardUnitsState = remember { mutableStateMapOf<String, String>() } // "row_col" -> ChampionName
    var isSelectorDialogOpened by remember { mutableStateOf(false) }
    var selectedHexCoord by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val context = LocalContext.current

    // Compute live synergies
    val activePlacedUnits = remember(boardUnitsState.toMap()) {
        boardUnitsState.values.filter { it.isNotEmpty() }.distinct()
    }

    val calculatedSynergies = remember(activePlacedUnits) {
        val traitsMap = mutableMapOf<String, Int>()
        activePlacedUnits.forEach { name ->
            val databaseUnit = TftDatabase.allUnits.find { it.name == name }
            databaseUnit?.traits?.forEach { trait ->
                traitsMap[trait] = (traitsMap[trait] ?: 0) + 1
            }
        }
        traitsMap.toList().sortedByDescending { it.second }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Team Builder Grid Planner",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Tap on any hex of the 4x7 battlefield to position units and dynamically calculate synergies in-game.",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Board layout card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSlate),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Formatting into hexPositions map
                val hexPositions = remember(boardUnitsState.toMap()) {
                    boardUnitsState.map { entry ->
                        val parts = entry.key.split("_")
                        val row = parts[0].toInt()
                        val col = parts[1].toInt()
                        HexPos(row, col, entry.value, if (row <= 1) "Carry" else "Tank")
                    }
                }

                HexBoardView(
                    placedUnits = hexPositions,
                    isInteractive = true,
                    onHexClick = { r, c ->
                        selectedHexCoord = Pair(r, c)
                        isSelectorDialogOpened = true
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Click on a hex cell to place/clear",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { boardUnitsState.clear() },
                        colors = ButtonDefaults.buttonColors(containerColor = TierS),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text("Clear Board", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = "Dynamically Calculated Synergies:",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (calculatedSynergies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add units onto the hexagonal field above to start formulating synergies.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(calculatedSynergies) { pair ->
                    val traitName = pair.first
                    val count = pair.second

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepGray, RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🛡️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(traitName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Gold circle showing synergy quantity count
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(PrimaryGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$count",
                                color = DarkBackground,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialog list of champions to place in Selected Hex Coordinate
    if (isSelectorDialogOpened && selectedHexCoord != null) {
        val (row, col) = selectedHexCoord!!
        AlertDialog(
            onDismissRequest = { isSelectorDialogOpened = false },
            title = { Text("Deploy Unit to Hex (Row $row, Col $col)") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                boardUnitsState.remove("${row}_${col}")
                                isSelectorDialogOpened = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TierS),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("CLEAR THIS CELL", fontWeight = FontWeight.Bold)
                        }
                    }

                    items(TftDatabase.allUnits) { unit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    boardUnitsState["${row}_${col}"] = unit.name
                                    isSelectorDialogOpened = false
                                }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(unit.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${unit.cost}-Gold", color = PrimaryGold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isSelectorDialogOpened = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun PCAppDownloadDialog(onDismiss: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var activeSubTab by remember { mutableStateOf(OverlayTab.COMPS) }
    var pinnedComps by remember { mutableStateOf(setOf("Country Samira")) }
    var isPinnedWidgetEnabled by remember { mutableStateOf(false) }
    
    // Win Rate Calculator states
    var isWinRateCalculating by remember { mutableStateOf(false) }
    var calculatedWinRate by remember { mutableStateOf<Float?>(null) }
    var selectedEnemyCarry by remember { mutableStateOf("Miss Fortune 3★") }
    
    // Scouting states
    var scoutingSearchQuery by remember { mutableStateOf("") }
    var scoutingPlayersList by remember { 
        mutableStateOf(listOf(
            ScoutingPlayer("Sivir Bot", "Bạn", 100, "Country Samira", listOf("Consistent", "Strong Frontline"), false),
            ScoutingPlayer("BatamGotham", "Kim Cương IV", 90, "K/DA Akali/Ahri", listOf("Late Game", "K/DA Enjoyer"), false),
            ScoutingPlayer("N3igaard", "Cao Thủ", 86, "Jazz Miss Fortune", listOf("Hot Streak", "Lobby Threat"), false),
            ScoutingPlayer("Fofoody", "Kim Cương II", 72, "Disco Twisted Fate", listOf("Fast 8", "Prefer AP"), false),
            ScoutingPlayer("TFTLover14", "Kim Cương I", 64, "Pentakill Karthus", listOf("Giyana God", "Win Streak"), false),
            ScoutingPlayer("Qeen II Simp", "Bạch Kim I", 47, "Country Samira", listOf("Low Eco", "Rerolling"), true),
            ScoutingPlayer("Solary Jnkgo", "Vàng II", 44, "Jazz Miss Fortune", listOf("Weak Board", "Loss Streak"), true),
            ScoutingPlayer("RiceOnly", "Kim Cương III", 28, "Heartsteel Ezreal", listOf("Heartsteel Enjoyer", "Slow Roll"), false)
        ))
    }
    
    // Augment Stats states
    var selectedAugmentId by remember { mutableStateOf<String?>(null) }
    
    // Early Game stage
    var selectedEarlyStage by remember { mutableStateOf("Stage 2") }
    
    // Live Tracker state
    var selectedTrackerUnit by remember { mutableStateOf("Samira") }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = { onDismiss() },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(12.dp)
                .border(1.dp, PrimaryGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header of the simulator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💻", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Khám Phá Overlay Trợ Lý",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "MetaTFT PC Companion Mode Emulator",
                                color = PrimaryGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    IconButton(
                        onClick = { onDismiss() },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng",
                            tint = TextSecondary
                        )
                    }
                }

                // Horizontal scrollable tabs exactly matching the screenshot
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(OverlayTab.values().toList()) { tab ->
                        val isSelected = activeSubTab == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PrimaryGold else MidnightSlate)
                                .border(
                                    1.dp, 
                                    if (isSelected) PrimaryGold else LightGrayBorder, 
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { activeSubTab = tab }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(tab.icon, fontSize = 11.sp)
                                Text(
                                    text = tab.title,
                                    color = if (isSelected) DarkBackground else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Scrollable main interactive context area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MidnightSlate.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .border(1.dp, LightGrayBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    when (activeSubTab) {
                        OverlayTab.COMPS -> {
                            CompsOverlayPanel(
                                pinnedComps = pinnedComps,
                                onPinToggle = { comp ->
                                    pinnedComps = if (pinnedComps.contains(comp)) {
                                        pinnedComps - comp
                                    } else {
                                        pinnedComps + comp
                                    }
                                }
                            )
                        }
                        OverlayTab.SCOUTING -> {
                            ScoutingOverlayPanel(
                                scoutingPlayersList = scoutingPlayersList,
                                onRefreshLobby = {
                                    scoutingPlayersList = scoutingPlayersList.map {
                                        it.copy(hp = if (it.role == "Bạn") 100 else (15..99).random())
                                    }.sortedByDescending { it.hp }
                                }
                            )
                        }
                        OverlayTab.AUGMENTS -> {
                            AugmentsStatsPanel(
                                selectedAugmentId = selectedAugmentId,
                                onSelectAugment = { selectedAugmentId = it }
                            )
                        }
                        OverlayTab.EARLY_GAME -> {
                            EarlyGameOverlayPanel(
                                selectedStage = selectedEarlyStage,
                                onStageChange = { selectedEarlyStage = it }
                            )
                        }
                        OverlayTab.WIN_RATE -> {
                            WinRateCalculatorPanel(
                                isCalculating = isWinRateCalculating,
                                calculatedWinRate = calculatedWinRate,
                                selectedEnemyCarry = selectedEnemyCarry,
                                onEnemyCarryChange = { selectedEnemyCarry = it },
                                onCalculateClick = {
                                    isWinRateCalculating = true
                                    calculatedWinRate = null
                                    // Simulated process
                                    coroutineScope.launch {
                                        kotlinx.coroutines.delay(1000)
                                        isWinRateCalculating = false
                                        calculatedWinRate = when (selectedEnemyCarry) {
                                            "Miss Fortune 3★" -> 93.4f
                                            "Senna 3★" -> 88.5f
                                            "Karthus 2★" -> 64.2f
                                            else -> 45.1f
                                        }
                                    }
                                }
                            )
                        }
                        OverlayTab.MATCHUPS -> {
                            MatchupsOverlayPanel()
                        }
                        OverlayTab.REPORTS -> {
                            DetailedReportsPanel()
                        }
                        OverlayTab.LIVE_TRACKING -> {
                            LiveTrackingPanel(
                                selectedUnit = selectedTrackerUnit,
                                onUnitChange = { selectedTrackerUnit = it }
                            )
                        }
                        OverlayTab.PINNED_WIDGET -> {
                            PinnedWidgetPanel(
                                isWidgetEnabled = isPinnedWidgetEnabled,
                                onWidgetToggle = { isPinnedWidgetEnabled = it },
                                pinnedComps = pinnedComps
                            )
                        }
                    }
                }

                // If floating overlay widget is activated in our simulation, project it directly!
                if (isPinnedWidgetEnabled && pinnedComps.isNotEmpty()) {
                    FloatingOverlaySimulationWidget(
                        activeComps = pinnedComps,
                        onCloseWidget = { isPinnedWidgetEnabled = false }
                    )
                }
            }
        }
    }
}

// Sub tab data-classes & panels definitions
enum class OverlayTab(val title: String, val icon: String) {
    COMPS("Đội Hình", "🏆"),
    SCOUTING("Thăm Dò Tổ Đội", "🔍"),
    AUGMENTS("Số Liệu Nâng Cấp", "✨"),
    EARLY_GAME("Đội Hình Đầu Trận", "👶"),
    WIN_RATE("Tỷ Lệ Thắng", "📊"),
    MATCHUPS("Lịch Sử Đối Đầu", "⚔️"),
    REPORTS("Báo Cáo Chi Tiết", "📝"),
    LIVE_TRACKING("Theo Dõi Trực Tiếp", "🎯"),
    PINNED_WIDGET("Đội Hình Trong Trận", "📌")
}

data class ScoutingPlayer(
    val name: String,
    val role: String,
    val hp: Int,
    val comp: String,
    val tags: List<String>,
    val isContested: Boolean
)

// COMP_OVERLAY_PANEL
@Composable
fun CompsOverlayPanel(
    pinnedComps: Set<String>,
    onPinToggle: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "🏆 Đội Hình Đề Xuất (Ghim Để Theo Dõi Trực Tiếp)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CompRecommendationCard(
                    title = "Country Samira (Đồng Quê)",
                    tier = "Tier S",
                    avgPlace = "1.85",
                    champions = "Samira, Urgot, Katarina, Tahm Kench, Thresh",
                    isPinned = pinnedComps.contains("Country Samira"),
                    onPinClick = { onPinToggle("Country Samira") }
                )
            }
            item {
                CompRecommendationCard(
                    title = "Jazz Miss Fortune (Jazz Siêu Quậy)",
                    tier = "Tier S",
                    avgPlace = "1.92",
                    champions = "Miss Fortune, Bard, Kennen, Lillia, Neeko, Ekko",
                    isPinned = pinnedComps.contains("Jazz MF"),
                    onPinClick = { onPinToggle("Jazz MF") }
                )
            }
            item {
                CompRecommendationCard(
                    title = "K/DA Akali/Ahri (K/DA Sát Thủ)",
                    tier = "Tier S",
                    avgPlace = "2.04",
                    champions = "Ahri, Akali, K'Sante, Seraphine, Neeko, Lillia",
                    isPinned = pinnedComps.contains("K/DA Ahri"),
                    onPinClick = { onPinToggle("K/DA Ahri") }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Tính năng Đội Hình hiệu quả hơn khi xài ứng dụng MetaTFT. Ngoài các dữ liệu thông thường, bạn có thể xem các đội hình đầu trận để hướng đến, và cảnh báo đội hình nào dễ bị tranh dựa trên lịch sử đấu đối thủ trong tổ đội.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun CompRecommendationCard(
    title: String,
    tier: String,
    avgPlace: String,
    champions: String,
    isPinned: Boolean,
    onPinClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepGray, RoundedCornerShape(8.dp))
            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Box(
                            modifier = Modifier
                                .background(TierS.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(tier, color = TierS, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Xếp hạng TB: $avgPlace", color = PrimaryGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onPinClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPinned) PrimaryGold else MidnightSlate
                    ),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isPinned) "📌 Đã Ghim" else "🎯 Ghim Bài",
                        color = if (isPinned) DarkBackground else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text("Đội hình lý tưởng: $champions", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

// SCOUTING_OVERLAY_PANEL
@Composable
fun ScoutingOverlayPanel(
    scoutingPlayersList: List<ScoutingPlayer>,
    onRefreshLobby: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔎 Bảng Thăm Dò Tổ Đội (Lobby Scouts)",
                color = PrimaryGold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Button(
                onClick = { 
                    onRefreshLobby()
                    Toast.makeText(context, "Đã cập nhật tình trạng Lobby!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepGray),
                modifier = Modifier.height(26.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("🔄 Làm Mới Trận", color = Color.White, fontSize = 10.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(scoutingPlayersList) { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepGray, RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            if (player.role == "Bạn") PrimaryGold.copy(alpha = 0.5f) else LightGrayBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // HP Bubble
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    player.hp > 75 -> Color.Green.copy(alpha = 0.2f)
                                    player.hp > 40 -> Color.Yellow.copy(alpha = 0.2f)
                                    else -> Color.Red.copy(alpha = 0.2f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${player.hp}",
                            color = when {
                                player.hp > 75 -> Color.Green
                                player.hp > 40 -> Color.Yellow
                                else -> Color.Red
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Player info
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(player.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("(${player.role})", color = TextSecondary, fontSize = 10.sp)
                            if (player.isContested) {
                                Box(
                                    modifier = Modifier
                                        .background(TierS.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Tranh bài ⚠️", color = TierS, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text("Bài hướng đến: ${player.comp}", color = PrimaryGold, fontSize = 10.sp)
                    }

                    // Tags
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        player.tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(LightGrayBorder.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(tag, color = Color.White, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Trong quá trình tải trận, MetaTFT phân tích nhanh tổ đội của bạn và gắn thẻ họ để bạn biết cần đề phòng người chơi nào, đội hình nào dễ bị tranh chấp cũng như nhịp độ trận đấu.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// AUGMENTS_STATS_PANEL
@Composable
fun AugmentsStatsPanel(
    selectedAugmentId: String?,
    onSelectAugment: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "✨ Lựa Chọn Nâng Cấp Tối Ưu (Augments Auto Optimizer)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AugmentMockCard(
                id = "reserves",
                icon = "💰",
                name = "Hộp Dự Trữ Cuối Cùng",
                tier = "Prismatic",
                avgPlace = "4.12",
                pickRate = "11.8%",
                count = "31.6k matches",
                rec = "Nên lấy nếu đang chuỗi thua",
                isSelected = selectedAugmentId == "reserves",
                onClick = { 
                    onSelectAugment("reserves")
                    Toast.makeText(context, "Đã tối ưu hóa thuật toán nâng cấp!", Toast.LENGTH_SHORT).show()
                }
            )

            AugmentMockCard(
                id = "holo",
                icon = "👥",
                name = "Bản Sao Hologram",
                tier = "Gold",
                avgPlace = "4.40",
                pickRate = "9.2%",
                count = "15.5k matches",
                rec = "Khuyên dùng cho carry 3 sao",
                isSelected = selectedAugmentId == "holo",
                onClick = { 
                    onSelectAugment("holo")
                }
            )

            AugmentMockCard(
                id = "cyber",
                icon = "⚙️",
                name = "Cấy Ghép Công Nghệ III",
                tier = "Gold",
                avgPlace = "4.27",
                pickRate = "14.5%",
                count = "25.8k matches",
                rec = "Phù hợp đội có trang bị lẻ",
                isSelected = selectedAugmentId == "cyber",
                onClick = { 
                    onSelectAugment("cyber")
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Tham khảo Số Liệu Nâng Cấp thời gian thực trong trận đấu, để bạn có thể lựa chọn Nâng Cấp một cách tối ưu và hợp lý nhất. MetaTFT phân tích chi tiết thứ hạng trung bình, tần suất và cách triển khai tốt nhất cho từng nâng cấp.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun RowScope.AugmentMockCard(
    id: String,
    icon: String,
    name: String,
    tier: String,
    avgPlace: String,
    pickRate: String,
    count: String,
    rec: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .background(if (isSelected) PrimaryGold.copy(alpha = 0.1f) else DeepGray, RoundedCornerShape(8.dp))
            .border(
                1.5.dp,
                if (isSelected) PrimaryGold else LightGrayBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(icon, fontSize = 24.sp)
            Text(
                name, 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 10.sp, 
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(tier, color = TextSecondary, fontSize = 8.sp)
            HorizontalDivider(color = LightGrayBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
            Text("Rank TB: $avgPlace", color = PrimaryGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("Tỷ lệ: $pickRate", color = Color.White, fontSize = 8.sp)
            Text(rec, color = Color.Green, fontSize = 8.sp, textAlign = TextAlign.Center, lineHeight = 10.sp)
        }
    }
}

// EARLY_GAME_OVERLAY_PANEL
@Composable
fun EarlyGameOverlayPanel(
    selectedStage: String,
    onStageChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "👶 Đội Hình Giai Đoạn Đầu Trận Hợp Meta",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        // Stage Tabs Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Stage 2", "Stage 3", "Stage 4", "Stage 5").forEach { stage ->
                val isSel = selectedStage == stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) PrimaryGold else DeepGray)
                        .clickable { onStageChange(stage) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stage, 
                        color = if (isSel) DarkBackground else Color.White, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 11.sp
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedStage == "Stage 2") {
                item {
                    EarlyCombinationRow(
                        units = "Olaf + Tahm Kench + Yasuo + Gnar",
                        synergies = "2 Đồng Quê, 2 Đấu Sĩ",
                        winRate = "62.3%",
                        avgPlace = "4.14",
                        items = "Trang bị cốt lõi: Huyết Kiếm, Móng Vuốt Styrak"
                    )
                }
                item {
                    EarlyCombinationRow(
                        units = "Annie + Kennen + Lillia + Gnar",
                        synergies = "3 Siêu Quậy, 2 Thăng Hoa",
                        winRate = "59.6%",
                        avgPlace = "4.30",
                        items = "Trang bị cốt lõi: Ngọn Thương Shojin, Găng Bảo Thạch"
                    )
                }
            } else if (selectedStage == "Stage 3") {
                item {
                    EarlyCombinationRow(
                        units = "Samira + Urgot + Sett + Amumu",
                        synergies = "3 Đồng Quê, 2 Hộ Vệ, 2 Đấu Sĩ",
                        winRate = "74.1%",
                        avgPlace = "3.82",
                        items = "Trang bị cốt lõi: Vô Cực Kiếm, Cung Xanh cho Samira"
                    )
                }
            } else {
                item {
                    EarlyCombinationRow(
                        units = "Miss Fortune + Bard + Kai'Sa + Ekko + Neeko",
                        synergies = "2 Jazz, 3 Siêu Quậy, 2 K/DA",
                        winRate = "68.2%",
                        avgPlace = "4.02",
                        items = "Trang bị cốt lõi: Kiếm Tử Thần cho MF, Giáp Lửa cho Ekko"
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Khám phá số liệu chi tiết giai đoạn đầu trận, bao gồm các đội hình tốt nhất để chơi theo từng giai đoạn, các hướng xoay bài, trang bị nên ghép, cách xếp bài và lên cấp hiệu quả.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun EarlyCombinationRow(
    units: String,
    synergies: String,
    winRate: String,
    avgPlace: String,
    items: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepGray, RoundedCornerShape(8.dp))
            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(units, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Xếp hạng TB: $avgPlace", color = PrimaryGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("Tộc Hệ: $synergies", color = TextSecondary, fontSize = 10.sp)
            Text("Tỷ lệ thắng trận đầu: $winRate", color = Color.Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(items, color = Color.White, fontSize = 10.sp)
        }
    }
}

// WIN_RATE_CALCULATOR_PANEL
@Composable
fun WinRateCalculatorPanel(
    isCalculating: Boolean,
    calculatedWinRate: Float?,
    selectedEnemyCarry: String,
    onEnemyCarryChange: (String) -> Unit,
    onCalculateClick: () -> Unit
) {
    var expandedDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "📊 AI Dự Đoán Tỷ Lệ Thắng Trận Đấu (Real-Time Live Combat Advisor)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Your Carry Panel
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = DeepGray)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("ĐỘI CỦA BẠN 🛡️", color = PrimaryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("🐴 Samira 3★", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Vô Cực Kiếm | Huyết Kiếm", color = TextSecondary, fontSize = 9.sp)
                    Text("Sát thương vật lý cực đại", color = Color.Green, fontSize = 8.sp, textAlign = TextAlign.Center)
                }
            }

            Text("VS", color = TextSecondary, modifier = Modifier.align(Alignment.CenterVertically), fontWeight = FontWeight.Bold)

            // Enemy Carry Panel
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = DeepGray)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("ĐỐI THỦ CHỌN ⚔️", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    
                    Text(
                        text = "$selectedEnemyCarry ⚙️", 
                        color = Color.White, 
                        fontSize = 12.sp, 
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { expandedDropdown = true }
                    )

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.background(DeepGray)
                    ) {
                        listOf("Miss Fortune 3★", "Senna 3★", "Karthus 2★", "Ezreal 2★").forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt, color = Color.White, fontSize = 11.sp) },
                                onClick = { 
                                    onEnemyCarryChange(opt)
                                    expandedDropdown = false
                                }
                            )
                        }
                    }

                    Text("Bấm để thay đổi Carry", color = TextSecondary, fontSize = 8.sp)
                }
            }
        }

        Button(
            onClick = onCalculateClick,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            enabled = !isCalculating
        ) {
            Text(
                text = if (isCalculating) "🔄 ĐANG PHÂN TÍCH DIỄN BIẾN..." else "🔥 TÍNH TOÁN TỶ LỆ THẮNG BẰNG AI",
                color = DarkBackground,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            )
        }

        if (isCalculating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryGold, modifier = Modifier.size(24.dp))
            }
        } else if (calculatedWinRate != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Green.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color.Green.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("TỶ LỆ CHIẾN THẮNG HIỆN TẠI VÒNG ĐẤU", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("~ $calculatedWinRate% WIN CHANCE", color = Color.Green, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text(
                        "Lợi thế: Samira của bạn sở hữu Cung Xanh khắc chế cứng dòng Hộ Vệ chống chịu tuyến đầu đối phương.",
                        color = Color.White,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Bấm nút phía trên để bắt đầu giả lập trận đấu live", color = TextSecondary, fontSize = 11.sp)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Sử dụng AI dự toán tỷ lệ thắng mỗi vòng đấu. Bạn có thể cải thiện lối chơi bằng cách thay đổi góc xếp bài chống sát thủ, khắc chế kháng hiệu ứng và theo dõi sức mạnh tổng hợp.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// MATCHUPS_OVERLAY_PANEL
@Composable
fun MatchupsOverlayPanel() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "⚔️ Khắc Chế & Đo lường Đối Đầu (Matchups & Predictor)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Predict candidate row
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(PrimaryGold.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .border(1.dp, PrimaryGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ĐỐI THỦ TIẾP THEO (45%)", color = PrimaryGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("Qeen II Simp ⚔️", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Đồng Quê: Có thể dễ đè bẹp", color = Color.Green, fontSize = 9.sp)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(DeepGray, RoundedCornerShape(8.dp))
                    .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("DỰ PHÒNG 2 (35%)", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("Solary Jnkgo 🛡️", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Jazz MF: Sức mạnh trung bình", color = Color.Yellow, fontSize = 9.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item { MatchRoundRow("Vòng 4-3", "Quái Đá (PvE)", "🟢 CHIẾN THẮNG", "Nhận 1 Kiếm BF, 1 Cung Gỗ") }
            item { MatchRoundRow("Vòng 4-2", "Fofoody (Disco TF)", "🟢 CHIẾN THẮNG (+3200 DPS)", "Samira gánh cực lực") }
            item { MatchRoundRow("Vòng 4-1", "BatamGotham (K/DA)", "🔴 THẤT BẠI (-14 Máu)", "Akali đối phương thọc sâu") }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Ứng dụng MetaTFT theo dõi mọi vòng đấu và cho biết đối thủ bạn chuẩn bị gặp tiếp theo để chuẩn bị sắp xếp vị trí tướng trong bàn cờ dễ dàng nhất.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun MatchRoundRow(round: String, opponent: String, result: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepGray, RoundedCornerShape(8.dp))
            .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(round, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(opponent, color = Color.White, fontSize = 11.sp)
            }
            Text(detail, color = TextSecondary, fontSize = 10.sp)
        }
        Text(
            result, 
            color = if (result.contains("CHIẾN THẮNG")) Color.Green else Color.Red, 
            fontSize = 11.sp, 
            fontWeight = FontWeight.Bold
        )
    }
}

// DETAILED_REPORTS_PANEL
@Composable
fun DetailedReportsPanel() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "📝 Báo Cáo Chi Tiết Gây Sát Thương & Vị Trí Trận Đấu (Combat Diagnostic)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        // Damage display bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("BIỂU ĐỒ SÁT THƯƠNG HIỆN TẠI (ROUND 4-2)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            
            MockDamageBar(name = "Samira 3★ (Carry AD)", dmgVal = "11,450", fraction = 0.85f, color = Color(0xFFFF9F43))
            MockDamageBar(name = "Urgot 2★ (Sub AD)", dmgVal = "4,320", fraction = 0.42f, color = Color(0xFFFF4757))
            MockDamageBar(name = "Amumu 2★ (Tăng Hộ Vệ)", dmgVal = "1,210", fraction = 0.15f, color = Color(0xFF32D7F9))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("💡 Chẩn đoán góc xếp tướng Đột phá:", color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("• Samira không bị dính khống chế: Gây sát thương tối đa trong suốt 16 giây.", color = Color.White, fontSize = 10.sp)
                Text("• Tahm Kench gục quá nhanh: Chống chịu hàng đầu bị tụt xuống 4 giây so với trung lập.", color = Color.Yellow, fontSize = 10.sp)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Đi sâu vào từng vòng đấu để xem chủ lực của bạn đã gây bao nhiêu sát thương, và phân tích cách xếp bài để hiểu rõ hơn lý do bạn thắng hoặc thua.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun MockDamageBar(name: String, dmgVal: String, fraction: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, color = Color.White, fontSize = 10.sp)
            Text(dmgVal, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.Gray.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

// LIVE_TRACKING_PANEL
@Composable
fun LiveTrackingPanel(
    selectedUnit: String,
    onUnitChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🎯 Theo Dõi & Lắp Ghép Trang Bị Trực Tiếp (Hero Tracker)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Samira", "Katarina", "Urgot", "Amumu").forEach { unit ->
                val isSel = selectedUnit == unit
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) PrimaryGold else DeepGray)
                        .clickable { onUnitChange(unit) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        unit, 
                        color = if (isSel) DarkBackground else Color.White, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 11.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("TRANG BỊ LÝ TƯỞNG NHẤT (BEST-IN-SLOT)", color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                
                if (selectedUnit == "Samira") {
                    Text("1. Huyết Kiếm (BF + Áo Choàng Bạc) • Gợi ý", color = Color.White, fontSize = 10.sp)
                    Text("2. Vô Cực Kiếm (BF + Găng Đấu Sĩ) • Cực mạnh", color = Color.White, fontSize = 10.sp)
                    Text("3. Cung Xanh (Cung Gỗ + Găng) • Phá Giáp", color = Color.White, fontSize = 10.sp)
                } else if (selectedUnit == "Katarina") {
                    Text("1. Găng Bảo Thạch (Gậy + Găng)", color = Color.White, fontSize = 10.sp)
                    Text("2. Bùa Xanh (Nước mắt + Nước mắt)", color = Color.White, fontSize = 10.sp)
                    Text("3. Mũ Thích Nghi (Nước mắt + Áo Choàng)", color = Color.White, fontSize = 10.sp)
                } else {
                    Text("1. Huyết Kiếm (BF + Áo Choàng)", color = Color.White, fontSize = 10.sp)
                    Text("2. Móng Vuốt Styrak (Đai + Kiếm BF)", color = Color.White, fontSize = 10.sp)
                    Text("3. Quyền Năng Khổng Lồ (Giáp Lưới + Cung Gỗ)", color = Color.White, fontSize = 10.sp)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Yellow.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                .border(1.dp, Color.Yellow.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("🔥 GỢI Ý GHÉP ĐỒ NHANH TỪ HÀNG CHỜ:", color = Color.Yellow, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text(
                    "Bạn đang sở hữu mảnh [Kiếm BF] + [Găng Đấu Sĩ] trong hàng chờ. Hãy ghép ngay 'Vô Cực Kiếm' cho Samira để tăng mạnh 35% tỉ lệ chí mạng!",
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Trình Theo Dõi Trực Tiếp cho phép bạn nhanh chóng truy cập dữ liệu trang bị tối ưu nhất để trang bị cho các tướng chủ lực chỉ với một nút bấm trực tiếp.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// PINNED_WIDGET_PANEL
@Composable
fun PinnedWidgetPanel(
    isWidgetEnabled: Boolean,
    onWidgetToggle: (Boolean) -> Unit,
    pinnedComps: Set<String>
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "📌 Widget Ghim Đội Hình Trong Trận (Pinned Assist View Overlay)",
            color = PrimaryGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Bật Widget Nổi Đè Lên Điện Thoại", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Hiển thị tóm tắt đội hình ở góc khi chơi", color = TextSecondary, fontSize = 10.sp)
            }
            Switch(
                checked = isWidgetEnabled,
                onCheckedChange = onWidgetToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DarkBackground,
                    checkedTrackColor = PrimaryGold,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = DeepGray
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ĐỘI HÌNH ĐÃ GHIM HIỆN TẠI TRONG DANH SÁCH:", color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                if (pinnedComps.isEmpty()) {
                    Text("• Chưa có bài ghim nào. Hãy quay về tab 'Đội Hình' và ghim ít nhất 1 bài!", color = Color.Red, fontSize = 10.sp)
                } else {
                    pinnedComps.forEach { comp ->
                        Text("• $comp (Sẵn sàng hiển thị nổi)", color = Color.Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGray, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "💡 Khi bạn đã chọn được một đội hình ưng ý, bạn có thể ghim đội hình vào góc màn hình để tiện tham khảo. Nhấn mở rộng để xem tất cả thông tin mà không cần chuyển cửa sổ ứng dụng.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// FLOATING_OVERLAY_SIMULATION_WIDGET
@Composable
fun FloatingOverlaySimulationWidget(
    activeComps: Set<String>,
    onCloseWidget: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PrimaryGold, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkObsidian),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("METATFT WIDGET TRONG TRẬN (LIVE)", color = PrimaryGold, fontWeight = FontWeight.Black, fontSize = 9.sp)
                }
                IconButton(onClick = onCloseWidget, modifier = Modifier.size(16.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Widget", tint = Color.Gray, modifier = Modifier.size(10.dp))
                }
            }
            Text("Bài mục tiêu: ${activeComps.firstOrNull() ?: "Chưa ghim"}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("Cần tìm: Samira 3★ (Carry), Urgot 3★. Lên cấp 7 tại vòng 4-1 tích >50 Vàng để Roll.", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Trang bị ưu tiên: ⚔️ Kiếm BF > 🏹 Cung Gỗ > 🛡️ Giáp Lưới", color = Color.Yellow, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FeatureRow(icon: String, title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(MidnightSlate, RoundedCornerShape(8.dp))
                .border(0.5.dp, LightGrayBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 16.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(desc, color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
fun StepRow(stepNum: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(PrimaryGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(stepNum, color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
        Text(text, color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.weight(1f))
    }
}
