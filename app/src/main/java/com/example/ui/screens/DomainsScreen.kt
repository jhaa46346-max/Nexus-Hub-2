package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EducationalDomain
import com.example.data.EducationalDomains
import com.example.ui.NexusViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DomainsScreen(
    viewModel: NexusViewModel,
    onNavigate: (String) -> Unit
) {
    val activeMode by viewModel.workspaceMode.collectAsState()
    val activeSubField by viewModel.selectedSubField.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("All") }
    var expandedDomainId by remember(activeMode) { mutableStateOf<String?>(activeMode) }

    val totalFieldsCount = remember { EducationalDomains.all.sumOf { it.subFields.size } }

    val filteredDomains = remember(query, selectedGroup) {
        EducationalDomains.all.filter { domain ->
            val groupMatch = selectedGroup == "All" || domain.group == selectedGroup
            val q = query.trim()
            val queryMatch = q.isEmpty() ||
                domain.title.contains(q, ignoreCase = true) ||
                domain.id.contains(q, ignoreCase = true) ||
                domain.tagline.contains(q, ignoreCase = true) ||
                domain.group.contains(q, ignoreCase = true) ||
                domain.subFields.any { it.contains(q, ignoreCase = true) } ||
                domain.keySubjects.any { it.contains(q, ignoreCase = true) }
            groupMatch && queryMatch
        }
    }

    val activeDomain = EducationalDomains.get(activeMode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Educational Domains",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${EducationalDomains.all.size} domains • $totalFieldsCount+ important field types",
                    fontSize = 12.sp,
                    color = Color(0xFFCAC4D0)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentPurple)
                    .border(1.dp, AccentBlue.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${filteredDomains.size} shown",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Active Selection Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, activeDomain.accentColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                activeDomain.accentColor.copy(alpha = 0.22f),
                                CardBackground
                            )
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(activeDomain.accentColor.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(activeDomain.emoji, fontSize = 22.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE DOMAIN & FIELD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = activeDomain.accentColor,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = activeDomain.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (activeSubField.isNotBlank()) "Field: $activeSubField" else "Tap any field type below to specialize",
                            fontSize = 11.sp,
                            color = Color(0xFFCAC4D0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate("resources") },
                        border = BorderStroke(1.dp, activeDomain.accentColor.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("domain_quick_resources")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Resources", tint = activeDomain.accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Resources", color = Color.White, fontSize = 11.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onNavigate("notes") },
                        border = BorderStroke(1.dp, BorderColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("domain_quick_notes")
                    ) {
                        Icon(Icons.Default.Description, contentDescription = "Notes", tint = Color(0xFFD0BCFF), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Notes", color = Color.White, fontSize = 11.sp, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            val fieldSuffix = if (activeSubField.isNotBlank()) " specializing in $activeSubField" else ""
                            viewModel.sendChatMessage("${activeDomain.roadmapPrompt}$fieldSuffix")
                            onNavigate("ai_chat")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = activeDomain.accentColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("domain_quick_roadmap")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Roadmap", tint = Color(0xFF1C1B1F), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Roadmap", color = Color(0xFF1C1B1F), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    "Search MBBS, Civil, CA, UPSC, AI, UI/UX, LLB...",
                    color = Color(0xFF938F99),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search Domains", tint = AccentBlue)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.LightGray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF2B2930),
                unfocusedContainerColor = Color(0xFF2B2930),
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("domain_search_input")
        )

        // Group Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EducationalDomains.domainGroups.forEach { group ->
                val isSelected = selectedGroup == group
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedGroup = group },
                    label = { Text(group, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CardBackground,
                        labelColor = Color(0xFFCAC4D0),
                        selectedContainerColor = AccentBlue,
                        selectedLabelColor = Color(0xFF21005D)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = BorderColor
                    ),
                    modifier = Modifier.testTag("domain_group_chip_${group.lowercase().replace(" ", "_")}")
                )
            }
        }

        // Scrollable Domains List
        if (filteredDomains.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔍", fontSize = 32.sp)
                    Text(
                        "No educational field matched \"$query\"",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "Try searching by branch, degree, exam, or stream.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredDomains, key = { it.id }) { domain ->
                    val isActive = activeMode == domain.id
                    val isExpanded = expandedDomainId == domain.id || query.isNotBlank()

                    DomainAccordionCard(
                        domain = domain,
                        isActive = isActive,
                        isExpanded = isExpanded,
                        activeSubField = if (isActive) activeSubField else "",
                        searchQuery = query.trim(),
                        onToggleExpand = {
                            expandedDomainId = if (expandedDomainId == domain.id) null else domain.id
                        },
                        onSelectDomain = {
                            viewModel.setWorkspaceMode(domain.id)
                            expandedDomainId = domain.id
                        },
                        onSelectSubField = { subField ->
                            viewModel.setWorkspaceMode(domain.id)
                            viewModel.setSelectedSubField(subField)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DomainAccordionCard(
    domain: EducationalDomain,
    isActive: Boolean,
    isExpanded: Boolean,
    activeSubField: String,
    searchQuery: String,
    onToggleExpand: () -> Unit,
    onSelectDomain: () -> Unit,
    onSelectSubField: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) domain.accentColor else BorderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("domain_card_${domain.id.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(domain.accentColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(domain.emoji, fontSize = 22.sp)
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = domain.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active Domain",
                                tint = domain.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = "${domain.group} • ${domain.subFields.size} fields",
                        color = domain.accentColor.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = domain.tagline,
                        color = Color(0xFF938F99),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse fields" else "Expand fields",
                    tint = Color.LightGray,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Expandable Sub-Fields Section
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A1820))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "IMPORTANT FIELD TYPES & SPECIALIZATIONS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF938F99),
                            letterSpacing = 0.8.sp
                        )
                        Surface(
                            onClick = onSelectDomain,
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) domain.accentColor.copy(alpha = 0.2f) else AccentPurple
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isActive) "Active" else "Set Active",
                                    color = if (isActive) domain.accentColor else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        domain.subFields.forEach { field ->
                            val isSelectedField = activeSubField == field
                            val isSearchHit = searchQuery.isNotEmpty() && field.contains(searchQuery, ignoreCase = true)
                            FilterChip(
                                selected = isSelectedField,
                                onClick = { onSelectSubField(field) },
                                label = {
                                    Text(
                                        text = field,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelectedField || isSearchHit) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (isSearchHit) domain.accentColor.copy(alpha = 0.22f) else CardBackground,
                                    labelColor = if (isSearchHit) Color.White else Color(0xFFE6E1E5),
                                    selectedContainerColor = domain.accentColor,
                                    selectedLabelColor = Color(0xFF1C1B1F)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelectedField,
                                    borderColor = if (isSearchHit) domain.accentColor else BorderColor
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Key Subjects Preview
                    Text(
                        text = "Core subjects: ${domain.keySubjects.joinToString(" • ")}",
                        fontSize = 11.sp,
                        color = Color(0xFF938F99)
                    )
                }
            }
        }
    }
}
