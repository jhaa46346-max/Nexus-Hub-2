package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.ChatMessage
import com.example.ui.NexusViewModel
import java.text.SimpleDateFormat
import java.util.*

// --- COMMON STYLING CONSTANTS (Bento Grid MD3 Style Theme) ---
val DarkSlateBackground = Color(0xFF141218)
val CardBackground = Color(0xFF211F26)
val BorderColor = Color(0xFF49454F)
val AccentBlue = Color(0xFFD0BCFF)
val AccentPurple = Color(0xFF4F378B)
val AccentGreen = Color(0xFFEADDFF)
val AccentOrange = Color(0xFFEFB8C8)

// Helper: Custom Premium Card Modifier
@Composable
fun Modifier.premiumCardBorder(): Modifier {
    return this.border(
        width = 1.dp,
        color = BorderColor,
        shape = RoundedCornerShape(24.dp)
    )
}

// Helper: Open URLs in default browser
@Composable
fun openBrowser(url: String): () -> Unit {
    val context = LocalContext.current
    return {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// --- 1. SMART DASHBOARD SCREEN ---
@Composable
fun DashboardScreen(viewModel: NexusViewModel, onNavigate: (String) -> Unit) {
    val currentMode by viewModel.workspaceMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val notes by viewModel.notes.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val favoriteResources by viewModel.favoriteResources.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bento-Style Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NEXUS HUB",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD0BCFF),
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = "Gm, $currentUser.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            // User Avatar Box
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4F378B))
                    .border(1.dp, Color(0xFF938F99), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val initials = if (currentUser.length >= 2) currentUser.take(2).uppercase() else "DS"
                Text(
                    text = initials,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Workspace Fast-Switcher segmented row across all Educational Domains
        WorkspaceSelectorRow(
            selectedMode = currentMode,
            onModeSelected = { viewModel.setWorkspaceMode(it) },
            onExploreAll = { onNavigate("domains") }
        )

        // Command Palette style search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("universal_search_input"),
            placeholder = { Text("Search or ask AI...", color = Color(0xFFCAC4D0), fontSize = 14.sp) },
            leadingIcon = { Text("🔍", modifier = Modifier.padding(start = 8.dp), fontSize = 16.sp) },
            trailingIcon = {
                Row(
                    modifier = Modifier.padding(end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1C1B1F), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF49454F), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("⌘", color = Color(0xFF938F99), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1C1B1F), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF49454F), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("K", color = Color(0xFF938F99), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF2B2930),
                unfocusedContainerColor = Color(0xFF2B2930),
                focusedBorderColor = Color(0xFF49454F),
                unfocusedBorderColor = Color(0xFF49454F),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(24.dp)
        )

        // Conditional display for Search Results
        if (searchQuery.isNotBlank()) {
            SearchResultsSection(
                query = searchQuery,
                notes = notes,
                tasks = tasks,
                onNavigate = onNavigate
            )
        } else {
            // Standard Dashboard Widgets based on current Workspace Mode
            DashboardWidgetsSection(
                mode = currentMode,
                viewModel = viewModel,
                tasks = tasks.filter { !it.isCompleted && (it.workspaceMode == currentMode || it.workspaceMode == "General") },
                favorites = favoriteResources,
                onNavigate = onNavigate
            )
        }
    }
}

@Composable
fun WorkspaceSelectorRow(
    selectedMode: String,
    onModeSelected: (String) -> Unit,
    onExploreAll: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onExploreAll,
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentPurple,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f)),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.testTag("explore_all_domains_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Category, contentDescription = "All Domains", modifier = Modifier.size(16.dp))
                Text(text = "All Fields", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        EducationalDomains.all.forEach { domain ->
            val isSelected = domain.id == selectedMode
            Button(
                onClick = { onModeSelected(domain.id) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) domain.accentColor else CardBackground,
                    contentColor = if (isSelected) Color(0xFF1C1B1F) else Color(0xFFCAC4D0)
                ),
                shape = RoundedCornerShape(24.dp),
                border = if (!isSelected) BorderStroke(1.dp, BorderColor) else null,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("workspace_tab_${domain.id.lowercase().replace(" ", "_")}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        imageVector = domain.icon,
                        contentDescription = domain.title,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = domain.id, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SearchResultsSection(
    query: String,
    notes: List<NoteEntity>,
    tasks: List<TaskEntity>,
    onNavigate: (String) -> Unit
) {
    val filteredNotes = notes.filter { it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) }
    val filteredTasks = tasks.filter { it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Search Results for \"$query\"", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (filteredNotes.isEmpty() && filteredTasks.isEmpty()) {
            Text("No matching tasks or notes found in database.", color = Color.Gray, fontSize = 14.sp)
        }

        if (filteredNotes.isNotEmpty()) {
            Text("Notes Matching:", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            filteredNotes.take(3).forEach { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("notes") },
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(note.title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(note.content, color = Color.LightGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (filteredTasks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tasks Matching:", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            filteredTasks.take(3).forEach { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("tasks") },
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(task.title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(task.description, color = Color.LightGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardWidgetsSection(
    mode: String,
    viewModel: NexusViewModel,
    tasks: List<TaskEntity>,
    favorites: List<FavoriteResourceEntity>,
    onNavigate: (String) -> Unit
) {
    val timeLeft by viewModel.pomodoroTimeLeft.collectAsState()
    val isRunning by viewModel.pomodoroIsRunning.collectAsState()
    val pomodoroMode by viewModel.pomodoroMode.collectAsState()
    val habits by viewModel.habits.collectAsState()

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    // Calculate pending tasks
    val pendingTasksCount = tasks.size
    val latestTaskTitle = if (tasks.isNotEmpty()) tasks.first().title else "No pending tasks"

    // Calculate maximum streak from habits or generic active streak
    val currentStreak = if (habits.isNotEmpty()) habits.maxOf { it.streak } else 12

    val selectedSubField by viewModel.selectedSubField.collectAsState()
    val activeDomain = EducationalDomains.get(mode)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        
        // --- Bento Row 1: Workspace Switcher (4 cols) & AI Quick-Action (2 cols) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Workspace Switcher Card
            Card(
                modifier = Modifier
                    .weight(1.8f) // 4 columns relative weight
                    .height(130.dp)
                    .clickable { onNavigate("domains") },
                colors = CardDefaults.cardColors(containerColor = activeDomain.accentColor),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedSubField.isNotBlank()) selectedSubField.uppercase() else "ACTIVE DOMAIN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1B1F),
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = activeDomain.emoji,
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = activeDomain.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B1F),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeDomain.tagline,
                            fontSize = 11.sp,
                            color = Color(0xFF1C1B1F).copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // AI Suggestion Action
            Card(
                modifier = Modifier
                    .weight(1.0f) // 2 columns relative weight
                    .height(130.dp)
                    .clickable { onNavigate("ai_chat") }
                    .border(1.dp, Color(0xFF49454F), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF332D41)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFEFB8C8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✨", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SUGGEST",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFEFB8C8),
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Sub-Field Specialization Quick Chips for active domain
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeDomain.subFields.forEach { field ->
                val isSelectedField = selectedSubField == field
                FilterChip(
                    selected = isSelectedField,
                    onClick = { viewModel.setSelectedSubField(field) },
                    label = { Text(field, fontSize = 11.sp, fontWeight = if (isSelectedField) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CardBackground,
                        labelColor = Color(0xFFCAC4D0),
                        selectedContainerColor = activeDomain.accentColor,
                        selectedLabelColor = Color(0xFF1C1B1F)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelectedField,
                        borderColor = BorderColor
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        // --- Bento Row 2: Focus Timer (3 cols, taller) & (Right column container for Task Insight + Streak) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Focus Timer (Taller Card, weight 1)
            Card(
                modifier = Modifier
                    .weight(1.0f)
                    .height(230.dp)
                    .border(1.dp, Color(0xFF49454F), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF211F26)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FOCUS TIMER",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF938F99),
                        letterSpacing = 1.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    // Draw focus timer ring representation
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(90.dp)
                    ) {
                        val maxSeconds = if (pomodoroMode == "Work") 1500f else 300f
                        val sweepAngle = (timeLeft.toFloat() / maxSeconds) * 360f
                        Canvas(modifier = Modifier.size(80.dp)) {
                            drawCircle(color = Color(0xFF49454F), style = Stroke(width = 6.dp.toPx()))
                            drawArc(
                                color = Color(0xFFD0BCFF),
                                startAngle = -90f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = formattedTime,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = { if (isRunning) viewModel.pausePomodoro() else viewModel.startPomodoro() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEADDFF)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (isRunning) "PAUSE" else "RESUME",
                            color = Color(0xFF21005D),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Right side of Row 2: Stack of (Task Insight [Wide] + Streak [Mini])
            Column(
                modifier = Modifier.weight(1.0f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Task Insight
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable { onNavigate("tasks") }
                        .border(1.dp, Color(0xFF49454F), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF211F26)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4F378B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📌", fontSize = 16.sp)
                        }
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(
                                text = "$pendingTasksCount Pending",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = latestTaskTitle,
                                fontSize = 10.sp,
                                color = Color(0xFF938F99),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Mini Analytics / Streak
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .clickable { onNavigate("productivity") }
                        .border(1.dp, Color(0xFF49454F), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1D192B)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STREAK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFCCC2DC),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "🔥 $currentStreak Days",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // --- Bento Row 3: Bottom Row Quick Access / Next Action ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Docs Quick Access (weight 1)
            Card(
                modifier = Modifier
                    .weight(1.0f)
                    .height(56.dp)
                    .clickable { onNavigate("resources") }
                    .border(1.dp, Color(0xFF49454F), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF332D41)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📂", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Docs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Next Action (weight 2)
            Card(
                modifier = Modifier
                    .weight(2.0f)
                    .height(56.dp)
                    .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF).copy(alpha = 0.1f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeDomain.nextActionHint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = activeDomain.accentColor,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("📅", fontSize = 14.sp)
                }
            }
        }
        
        // Favorite Workspace Resources Bento Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF49454F), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF211F26)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "FAVORITE RESOURCES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF938F99),
                    letterSpacing = 1.sp
                )
                
                val currentModeFavs = favorites.filter { it.category.equals(mode, ignoreCase = true) }
                if (currentModeFavs.isEmpty()) {
                    Text("No favorites saved for $mode yet. Head to Resources to star them!", color = Color.Gray, fontSize = 11.sp)
                } else {
                    currentModeFavs.take(4).forEach { resource ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = openBrowser(resource.url))
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Bookmark, contentDescription = "Fav", tint = Color(0xFFEFB8C8), modifier = Modifier.size(16.dp))
                                Text(resource.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            Icon(Icons.Default.OpenInNew, contentDescription = "Open", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}


// --- 2. RESOURCE LIBRARY SCREEN ---
@Composable
fun ResourceLibraryScreen(viewModel: NexusViewModel) {
    val favorites by viewModel.favoriteResources.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = EducationalDomains.resourceCategories

    // Master list of curated resources across all educational domains
    val resources = remember {
        EducationalDomains.curatedResources.map {
            ResourceItem(it.title, it.url, it.category, it.desc)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Resource Directory", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Click to launch the tool directly in your browser. Star resources to pin them on your Smart Dashboard.", fontSize = 12.sp, color = Color.LightGray)

        // Category Scrollbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = cat == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = Color.LightGray,
                        selectedLabelColor = Color(0xFF21005D),
                        selectedContainerColor = AccentBlue
                    ),
                    modifier = Modifier.testTag("resource_filter_$cat")
                )
            }
        }

        // Resources List
        val filtered = if (selectedCategory == "All") resources else resources.filter { it.category == selectedCategory }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { item ->
                val isFav = favorites.any { it.url == item.url }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = openBrowser(item.url))
                        .premiumCardBorder(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.0f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(item.category, fontSize = 10.sp) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(labelColor = Color.Gray)
                                )
                            }
                            Text(item.desc, color = Color.LightGray, fontSize = 12.sp)
                        }
                        IconButton(onClick = { viewModel.toggleFavoriteResource(item.url, item.title, item.category) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorite Toggle",
                                tint = if (isFav) AccentOrange else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ResourceItem(val title: String, val url: String, val category: String, val desc: String)


// --- 3. NOTES WORKSPACE SCREEN ---
@Composable
fun NotesScreen(viewModel: NexusViewModel) {
    val notes by viewModel.notes.collectAsState()
    val activeMode by viewModel.workspaceMode.collectAsState()
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteNotebook by remember(activeMode) { mutableStateOf(activeMode) }

    var selectedNotebook by remember { mutableStateOf("All") }
    val notebookOptions = remember {
        EducationalDomains.all.map { it.id } + "General"
    }
    val notebooks = remember { listOf("All") + notebookOptions }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Notebook Workspace", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        // Notebook selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            notebooks.forEach { nb ->
                val isSel = nb == selectedNotebook
                Button(
                    onClick = { selectedNotebook = nb },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSel) AccentBlue else CardBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(nb, color = if (isSel) Color.White else Color.LightGray)
                }
            }
        }

        // Create Note Expansion Form
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Create Note", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    placeholder = { Text("Note Title...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    placeholder = { Text("Write content here...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("note_content_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Notebook Domain:", color = Color.LightGray, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        notebookOptions.forEach { opt ->
                            val isChosen = opt == noteNotebook
                            FilterChip(
                                selected = isChosen,
                                onClick = { noteNotebook = opt },
                                label = { Text(opt, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = BorderColor.copy(alpha = 0.5f),
                                    labelColor = Color.White,
                                    selectedContainerColor = AccentPurple,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank() && noteContent.isNotBlank()) {
                                viewModel.createNote(noteTitle, noteContent, noteNotebook)
                                noteTitle = ""
                                noteContent = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("save_note_button")
                    ) {
                        Text("Save", color = Color(0xFF21005D), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Display Notes
        val filtered = if (selectedNotebook == "All") notes else notes.filter { it.notebook == selectedNotebook }
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notes found in this Notebook. Write one above!", color = Color.Gray, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .premiumCardBorder(),
                        colors = CardDefaults.cardColors(containerColor = CardBackground)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1.0f)) {
                                    Text(note.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Notebook: ${note.notebook}", color = AccentPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row {
                                    IconButton(onClick = { viewModel.togglePinNote(note) }) {
                                        Icon(
                                            imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = "Pin Note",
                                            tint = if (note.isPinned) AccentOrange else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Note", tint = Color.Red, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Text(note.content, color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}


// --- 4. TASK MANAGEMENT SCREEN ---
@Composable
fun TasksScreen(viewModel: NexusViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    val workspaceMode by viewModel.workspaceMode.collectAsState()

    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var taskDeadline by remember { mutableStateOf("Today") }
    var taskPriority by remember { mutableStateOf("High") }
    var taskCategory by remember { mutableStateOf("Study") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Task Management", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Current active workspace filter: $workspaceMode (General tasks show globally)", fontSize = 11.sp, color = Color.LightGray)

        // Task Creation Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Workspace Task", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    placeholder = { Text("Task Title...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                OutlinedTextField(
                    value = taskDesc,
                    onValueChange = { taskDesc = it },
                    placeholder = { Text("Task Description...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_desc_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Deadline
                    OutlinedTextField(
                        value = taskDeadline,
                        onValueChange = { taskDeadline = it },
                        placeholder = { Text("Deadline...", color = Color.Gray) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    // Priority Row Selection
                    Row(
                        modifier = Modifier
                            .weight(1.0f)
                            .align(Alignment.CenterVertically),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("High", "Medium", "Low").forEach { prio ->
                            val isSelected = prio == taskPriority
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) {
                                            when (prio) {
                                                "High" -> Color.Red
                                                "Medium" -> AccentOrange
                                                else -> AccentGreen
                                            }
                                        } else BorderColor
                                    )
                                    .clickable { taskPriority = prio }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(prio, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Domain Category:", color = Color.LightGray, fontSize = 11.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val cats = remember { EducationalDomains.all.map { it.id } + "Personal" }
                        cats.forEach { cat ->
                            val isSelected = cat == taskCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { taskCategory = cat },
                                label = { Text(cat, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = BorderColor.copy(alpha = 0.5f),
                                    labelColor = Color.White,
                                    selectedContainerColor = AccentBlue,
                                    selectedLabelColor = Color(0xFF21005D)
                                )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (taskTitle.isNotBlank()) {
                                viewModel.createTask(
                                    title = taskTitle,
                                    description = taskDesc,
                                    deadline = taskDeadline,
                                    priority = taskPriority,
                                    category = taskCategory,
                                    mode = workspaceMode
                                )
                                taskTitle = ""
                                taskDesc = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("save_task_button")
                    ) {
                        Text("Save Task", fontSize = 12.sp, color = Color(0xFF21005D), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Tasks List matching workspaceMode or General
        val filtered = tasks.filter { it.workspaceMode == workspaceMode || it.workspaceMode == "General" }
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tasks found for current $workspaceMode workspace. Create one above!", color = Color.Gray, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered) { task ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .premiumCardBorder(),
                        colors = CardDefaults.cardColors(containerColor = CardBackground)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { viewModel.toggleTaskComplete(task) },
                                colors = CheckboxDefaults.colors(checkedColor = AccentBlue)
                            )
                            
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = task.title,
                                    color = if (task.isCompleted) Color.Gray else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.drawBehind {
                                        if (task.isCompleted) {
                                            drawLine(
                                                color = Color.Gray,
                                                start = androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                                                end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2),
                                                strokeWidth = 2f
                                            )
                                        }
                                    }
                                )
                                if (task.description.isNotBlank()) {
                                    Text(task.description, color = Color.LightGray, fontSize = 12.sp)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Deadline: ${task.deadline}", color = Color.Gray, fontSize = 10.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (task.priority) {
                                                    "High" -> Color.Red.copy(alpha = 0.2f)
                                                    "Medium" -> AccentOrange.copy(alpha = 0.2f)
                                                    else -> AccentGreen.copy(alpha = 0.2f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            task.priority,
                                            color = when (task.priority) {
                                                "High" -> Color.Red
                                                "Medium" -> AccentOrange
                                                else -> AccentGreen
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text("• ${task.category}", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                            
                            IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Task", tint = Color.Red, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 5. PRODUCTIVITY CENTER SCREEN ---
@Composable
fun ProductivityScreen(viewModel: NexusViewModel) {
    val habits by viewModel.habits.collectAsState()
    val timeLeft by viewModel.pomodoroTimeLeft.collectAsState()
    val isRunning by viewModel.pomodoroIsRunning.collectAsState()
    val pomodoroMode by viewModel.pomodoroMode.collectAsState()

    var newHabitName by remember { mutableStateOf("") }

    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Productivity Center", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        // Visual Pomodoro Circle Widget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "$pomodoroMode Session",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                val minutes = timeLeft / 60
                val seconds = timeLeft % 60
                val formattedTime = String.format("%02d:%02d", minutes, seconds)

                // Fancy Canvas Drawing representing ticking clock
                val maxSeconds = if (pomodoroMode == "Work") 1500f else 300f
                val sweepAngle = (timeLeft.toFloat() / maxSeconds) * 360f

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(160.dp)
                ) {
                    Canvas(modifier = Modifier.size(150.dp)) {
                        // Background track
                        drawCircle(color = BorderColor, style = Stroke(width = 8.dp.toPx()))
                        // Progress arc
                        drawArc(
                            color = if (pomodoroMode == "Work") AccentOrange else AccentGreen,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = formattedTime,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { if (isRunning) viewModel.pausePomodoro() else viewModel.startPomodoro() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) Color.Red else AccentGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isRunning) "Pause" else "Start Focus", color = Color.White)
                    }
                    Button(
                        onClick = { viewModel.resetPomodoro() },
                        colors = ButtonDefaults.buttonColors(containerColor = BorderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", color = Color.White)
                    }
                }

                // Preset focus intervals
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 25, 45).forEach { mins ->
                        Button(
                            onClick = { viewModel.setPomodoroDuration(mins) },
                            colors = ButtonDefaults.buttonColors(containerColor = BorderColor.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("${mins}m", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Habit Tracker Widget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Habit & Streak Tracker", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                // Add new habit Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newHabitName,
                        onValueChange = { newHabitName = it },
                        placeholder = { Text("New Habit Name...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1.0f)
                            .testTag("habit_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    Button(
                        onClick = {
                            if (newHabitName.isNotBlank()) {
                                viewModel.createHabit(newHabitName)
                                newHabitName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("save_habit_button")
                    ) {
                        Text("Add")
                    }
                }

                if (habits.isEmpty()) {
                    Text("No habits tracked yet. Create one above!", color = Color.Gray, fontSize = 12.sp)
                } else {
                    habits.forEach { habit ->
                        val dates = habit.completedDatesStr.split(",").filter { it.isNotBlank() }
                        val doneToday = dates.contains(formattedDate)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Checkbox(
                                    checked = doneToday,
                                    onCheckedChange = { viewModel.toggleHabitToday(habit, formattedDate) },
                                    colors = CheckboxDefaults.colors(checkedColor = AccentGreen)
                                )
                                Column {
                                    Text(habit.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = AccentOrange, modifier = Modifier.size(14.dp))
                                        Text("${habit.streak} Day Streak", color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            IconButton(onClick = { viewModel.deleteHabit(habit.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Habit", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 6. STUDENT CENTER SCREEN ---
@Composable
fun StudentCenterScreen(viewModel: NexusViewModel) {
    val assignments by viewModel.assignments.collectAsState()
    val attendanceList by viewModel.attendanceList.collectAsState()
    val activeMode by viewModel.workspaceMode.collectAsState()
    val selectedSubField by viewModel.selectedSubField.collectAsState()
    val activeDomain = EducationalDomains.get(activeMode)

    var assignTitle by remember { mutableStateOf("") }
    var assignSubject by remember { mutableStateOf("") }
    var assignDeadline by remember { mutableStateOf("") }

    var attendSubject by remember { mutableStateOf("") }

    // GPA Calculator State
    val gpaCourses = remember { mutableStateListOf(GPACourse("Subject A", 4, 10.0), GPACourse("Subject B", 3, 9.0)) }
    var newCourseName by remember { mutableStateOf("") }
    var newCourseCredits by remember { mutableStateOf("3") }
    var newCourseGrade by remember { mutableStateOf("10.0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Student Control Center", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                text = "${activeDomain.emoji} ${activeDomain.title}" +
                    if (selectedSubField.isNotBlank()) " • $selectedSubField" else "",
                fontSize = 12.sp,
                color = activeDomain.accentColor,
                fontWeight = FontWeight.Medium
            )
        }

        // Quick Domain Subject Suggestions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Subjects:", color = Color.Gray, fontSize = 11.sp)
            activeDomain.keySubjects.forEach { subj ->
                SuggestionChip(
                    onClick = {
                        attendSubject = subj
                        assignSubject = subj
                    },
                    label = { Text(subj, fontSize = 11.sp) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = CardBackground,
                        labelColor = activeDomain.accentColor
                    )
                )
            }
        }

        // 1. Attendance Tracker Card with Canvas Ring
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Course Attendance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                // Add course form
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = attendSubject,
                        onValueChange = { attendSubject = it },
                        placeholder = { Text("Subject Name...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    Button(
                        onClick = {
                            if (attendSubject.isNotBlank()) {
                                viewModel.createAttendance(attendSubject)
                                attendSubject = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add", fontSize = 12.sp)
                    }
                }

                if (attendanceList.isEmpty()) {
                    Text("No attendance records tracked. Add your classes above!", color = Color.Gray, fontSize = 12.sp)
                } else {
                    attendanceList.forEach { record ->
                        val percent = if (record.total > 0) (record.attended.toFloat() / record.total.toFloat()) * 100f else 0.0f
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(record.subject, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Attended: ${record.attended} / Total: ${record.total} (${String.format("%.1f", percent)}%)", color = Color.LightGray, fontSize = 11.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.incrementAttendance(record, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Present", fontSize = 10.sp)
                                }
                                Button(
                                    onClick = { viewModel.incrementAttendance(record, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Absent", fontSize = 10.sp)
                                }
                                IconButton(onClick = { viewModel.deleteAttendance(record.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Assignment Tracker Widget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Assignment Tracker", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                OutlinedTextField(
                    value = assignTitle,
                    onValueChange = { assignTitle = it },
                    placeholder = { Text("Assignment Title...", color = Color.Gray, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = assignSubject,
                        onValueChange = { assignSubject = it },
                        placeholder = { Text("Subject...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    OutlinedTextField(
                        value = assignDeadline,
                        onValueChange = { assignDeadline = it },
                        placeholder = { Text("Deadline...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                }

                Button(
                    onClick = {
                        if (assignTitle.isNotBlank() && assignSubject.isNotBlank()) {
                            viewModel.createAssignment(assignTitle, assignSubject, assignDeadline)
                            assignTitle = ""
                            assignSubject = ""
                            assignDeadline = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Add Assignment", fontSize = 12.sp)
                }

                if (assignments.isEmpty()) {
                    Text("No assignments logged.", color = Color.Gray, fontSize = 12.sp)
                } else {
                    assignments.forEach { assign ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Checkbox(
                                    checked = assign.isCompleted,
                                    onCheckedChange = { viewModel.toggleAssignmentComplete(assign) },
                                    colors = CheckboxDefaults.colors(checkedColor = AccentBlue)
                                )
                                Column {
                                    Text(
                                        assign.title,
                                        color = if (assign.isCompleted) Color.Gray else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text("${assign.subject} • Due: ${assign.deadline}", color = Color.LightGray, fontSize = 11.sp)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteAssignment(assign.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. Interactive GPA Calculator
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Interactive GPA Calculator", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                // Add course input
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = newCourseName,
                        onValueChange = { newCourseName = it },
                        placeholder = { Text("Course...", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.weight(1.5f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    OutlinedTextField(
                        value = newCourseCredits,
                        onValueChange = { newCourseCredits = it },
                        placeholder = { Text("Credits", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    OutlinedTextField(
                        value = newCourseGrade,
                        onValueChange = { newCourseGrade = it },
                        placeholder = { Text("Grade (10)", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    Button(
                        onClick = {
                            val credits = newCourseCredits.toIntOrNull() ?: 3
                            val grade = newCourseGrade.toDoubleOrNull() ?: 10.0
                            if (newCourseName.isNotBlank()) {
                                gpaCourses.add(GPACourse(newCourseName, credits, grade))
                                newCourseName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Add", fontSize = 11.sp)
                    }
                }

                // Calculation Result
                val totalCredits = gpaCourses.sumOf { it.credits }
                val totalPoints = gpaCourses.sumOf { it.credits * it.gradePoints }
                val computedGpa = if (totalCredits > 0) totalPoints / totalCredits else 0.0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AccentBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Credits: $totalCredits", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Computed GPA: ${String.format("%.2f", computedGpa)}", color = AccentGreen, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }

                // List courses with delete option
                gpaCourses.forEachIndexed { idx, course ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${course.name} (${course.credits} Credits • Grade: ${course.gradePoints})", color = Color.LightGray, fontSize = 12.sp)
                        IconButton(onClick = { gpaCourses.removeAt(idx) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Course", tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

data class GPACourse(val name: String, val credits: Int, val gradePoints: Double)


// --- 7. CAREER CENTER SCREEN ---
@Composable
fun CareerCenterScreen(viewModel: NexusViewModel, onNavigate: (String) -> Unit) {
    val applications by viewModel.internshipApplications.collectAsState()

    var compName by remember { mutableStateOf("") }
    var appRole by remember { mutableStateOf("") }
    var appStatus by remember { mutableStateOf("Applied") }
    var appNotes by remember { mutableStateOf("") }

    // Resume Builder State
    var resumeName by remember { mutableStateOf("Your Name") }
    var resumeSkills by remember { mutableStateOf("Kotlin, Compose, Retrofit, Git") }
    var resumeEducation by remember { mutableStateOf("B.S. Computer Science") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Career Accelerator Center", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        // Preset Roadmap Trigger cards for ALL Educational Domains
        Text("AI-Powered Domain Roadmaps (${EducationalDomains.all.size})", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EducationalDomains.all.forEach { domain ->
                Card(
                    modifier = Modifier
                        .width(210.dp)
                        .clickable {
                            viewModel.setWorkspaceMode(domain.id)
                            viewModel.sendChatMessage(domain.roadmapPrompt)
                            onNavigate("ai_chat")
                        }
                        .border(1.dp, domain.accentColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(domain.emoji, fontSize = 18.sp)
                            Text(domain.id, color = domain.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(domain.roadmapTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(domain.tagline, color = Color.Gray, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 1. Internship Application Tracker Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Internship Application Pipeline", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                OutlinedTextField(
                    value = compName,
                    onValueChange = { compName = it },
                    placeholder = { Text("Company Name...", color = Color.Gray, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = appRole,
                        onValueChange = { appRole = it },
                        placeholder = { Text("Role (e.g. Intern)...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                    OutlinedTextField(
                        value = appNotes,
                        onValueChange = { appNotes = it },
                        placeholder = { Text("Notes...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.weight(1.0f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentBlue
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Status:", color = Color.LightGray, fontSize = 11.sp)
                        listOf("Applied", "Interviewing", "Offer", "Rejected").forEach { stat ->
                            val isSel = stat == appStatus
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) AccentBlue else BorderColor)
                                    .clickable { appStatus = stat }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(stat, color = Color.White, fontSize = 9.sp)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (compName.isNotBlank() && appRole.isNotBlank()) {
                                viewModel.createInternshipApplication(
                                    compName, appRole, appStatus, appNotes, "Today"
                                )
                                compName = ""
                                appRole = ""
                                appNotes = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Log", fontSize = 11.sp)
                    }
                }

                if (applications.isEmpty()) {
                    Text("No applications tracked yet.", color = Color.Gray, fontSize = 12.sp)
                } else {
                    applications.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text("${app.company} - ${app.role}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (app.notes.isNotBlank()) {
                                    Text(app.notes, color = Color.LightGray, fontSize = 11.sp)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (app.status) {
                                                "Offer" -> AccentGreen.copy(alpha = 0.2f)
                                                "Interviewing" -> AccentPurple.copy(alpha = 0.2f)
                                                "Rejected" -> Color.Red.copy(alpha = 0.2f)
                                                else -> Color.Gray.copy(alpha = 0.2f)
                                            }
                                        )
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        app.status,
                                        color = when (app.status) {
                                            "Offer" -> AccentGreen
                                            "Interviewing" -> AccentPurple
                                            "Rejected" -> Color.Red
                                            else -> Color.Gray
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteInternshipApplication(app.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Resume Builder
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Interactive Resume Profile Builder", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                OutlinedTextField(
                    value = resumeName,
                    onValueChange = { resumeName = it },
                    placeholder = { Text("Full Name...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                OutlinedTextField(
                    value = resumeEducation,
                    onValueChange = { resumeEducation = it },
                    placeholder = { Text("Education...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )
                OutlinedTextField(
                    value = resumeSkills,
                    onValueChange = { resumeSkills = it },
                    placeholder = { Text("Core Skills (comma separated)...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentBlue
                    )
                )

                // Visual Preview Paper mockup
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(resumeName.uppercase(), color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(resumeEducation, color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Divider(color = Color.LightGray, thickness = 1.dp)
                        Text("SKILLS SUMMARY", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(resumeSkills, color = Color.Black, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}


// --- 8. AI ASSISTANT CHAT SCREEN ---
@Composable
fun AIChatScreen(viewModel: NexusViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val loading by viewModel.chatLoading.collectAsState()
    var inputQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Gemini workspace Assistant", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            IconButton(onClick = { viewModel.clearChat() }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = Color.LightGray)
            }
        }

        // Conversational Area
        Box(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardBackground)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                reverseLayout = false
            ) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (msg.isUser) 12.dp else 0.dp,
                                        bottomEnd = if (msg.isUser) 0.dp else 12.dp
                                    )
                                )
                                .background(if (msg.isUser) AccentBlue else BorderColor)
                                .padding(12.dp)
                                .widthIn(max = 260.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = if (msg.isUser) Color(0xFF381E72) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = if (msg.isUser) FontWeight.Medium else FontWeight.Normal
                            )
                        }
                    }
                }

                if (loading) {
                    item {
                        Row(horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BorderColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AccentPurple)
                                    Text("Gemini is thinking...", color = Color.LightGray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Input Bar Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputQuery,
                onValueChange = { inputQuery = it },
                placeholder = { Text("Ask anything about your workload...", color = Color.Gray, fontSize = 12.sp) },
                modifier = Modifier
                    .weight(1.0f)
                    .testTag("ai_chat_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = BorderColor
                ),
                shape = RoundedCornerShape(24.dp)
            )
            IconButton(
                onClick = {
                    if (inputQuery.isNotBlank()) {
                        viewModel.sendChatMessage(inputQuery)
                        inputQuery = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AccentBlue)
                    .testTag("send_ai_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}


// --- 9. ANALYTICS SCREEN ---
@Composable
fun AnalyticsScreen(viewModel: NexusViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val attendanceList by viewModel.attendanceList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Workspace Analytics", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        // 1. Task Completion Arc Widget (Doughnut Chart)
        val completedCount = tasks.count { it.isCompleted }
        val totalTasks = tasks.size
        val completionRatio = if (totalTasks > 0) completedCount.toFloat() / totalTasks.toFloat() else 0.0f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Task Completion Rate", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Completed: $completedCount", color = AccentGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Total Tasks: $totalTasks", color = Color.LightGray, fontSize = 13.sp)
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawCircle(color = BorderColor, style = Stroke(width = 6.dp.toPx()))
                        drawArc(
                            color = AccentGreen,
                            startAngle = -90f,
                            sweepAngle = completionRatio * 360f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${(completionRatio * 100).toInt()}%",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // 2. Class Attendance Progress
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Subject Attendance Levels", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                if (attendanceList.isEmpty()) {
                    Text("No class telemetry registered.", color = Color.Gray, fontSize = 12.sp)
                } else {
                    attendanceList.forEach { record ->
                        val ratio = if (record.total > 0) record.attended.toFloat() / record.total.toFloat() else 0.0f
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(record.subject, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("${(ratio * 100).toInt()}%", color = if (ratio >= 0.75) AccentGreen else Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            // Custom Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(BorderColor)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .background(if (ratio >= 0.75) AccentGreen else Color.Red)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Custom Canvas-Drawn Bar Chart: Productivity Streaks
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .premiumCardBorder(),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Habits Consistency Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                if (habits.isEmpty()) {
                    Text("No habits logged. Complete daily habits to draw consistent metrics.", color = Color.Gray, fontSize = 12.sp)
                } else {
                    // Custom Bar drawing
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val maxStreak = habits.maxOfOrNull { it.streak }?.toFloat()?.coerceAtLeast(1.0f) ?: 1.0f
                        val barWidth = 40.dp.toPx()
                        val spacing = 30.dp.toPx()
                        val canvasHeight = size.height

                        habits.forEachIndexed { idx, habit ->
                            val ratio = habit.streak.toFloat() / maxStreak
                            val barHeight = canvasHeight * ratio * 0.7f // leave space at top
                            val xOffset = idx * (barWidth + spacing) + spacing

                            // Draw Bar
                            drawRect(
                                color = AccentBlue,
                                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                                topLeft = androidx.compose.ui.geometry.Offset(xOffset, canvasHeight - barHeight)
                            )
                        }
                    }

                    // Labels below bars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        habits.forEach { habit ->
                            Text(
                                text = habit.name.take(8) + "..",
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
