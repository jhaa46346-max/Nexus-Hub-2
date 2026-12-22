package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.NexusFirestoreRepository
import com.example.ui.NexusViewModel
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.screens.AIChatScreen
import com.example.ui.screens.AccentBlue
import com.example.ui.screens.AccentOrange
import com.example.ui.screens.AccentPurple
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BorderColor
import com.example.ui.screens.CardBackground
import com.example.ui.screens.CareerCenterScreen
import com.example.ui.screens.DarkSlateBackground
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DomainsScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProductivityScreen
import com.example.ui.screens.ResourceLibraryScreen
import com.example.ui.screens.StudentCenterScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ })
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Student"
        val email = user.email.orEmpty()

        key(uid) {
            val viewModel: NexusViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        NexusViewModel(
                            repository = NexusFirestoreRepository(db, auth),
                            currentUserId = uid,
                            initialDisplayName = displayName,
                            initialEmail = email
                        )
                    }
                }
            )
            MainAppScaffold(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(viewModel: NexusViewModel) {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentMode by viewModel.workspaceMode.collectAsState()
    val selectedSubField by viewModel.selectedSubField.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val authProvider by viewModel.authProvider.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

    val drawerItems = listOf(
        DrawerItem("Smart Dashboard", "dashboard", Icons.Default.Dashboard),
        DrawerItem("Educational Domains", "domains", Icons.Default.Category),
        DrawerItem("Resource Library", "resources", Icons.Default.FolderOpen),
        DrawerItem("Notes Workspace", "notes", Icons.Default.Description),
        DrawerItem("Task Manager", "tasks", Icons.Default.PlaylistAddCheck),
        DrawerItem("Productivity Center", "productivity", Icons.Default.Timer),
        DrawerItem("Student Center", "student", Icons.Default.School),
        DrawerItem("Career Center", "career", Icons.Default.BusinessCenter),
        DrawerItem("Gemini Assistant", "ai_chat", Icons.Default.AutoAwesome),
        DrawerItem("Workspace Analytics", "analytics", Icons.Default.Analytics)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DarkSlateBackground,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Hub,
                                contentDescription = "Nexus Hub Logo",
                                tint = AccentBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "NEXUS HUB",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 2.sp
                            )
                        }
                        Text(
                            text = "Active Domain: $currentMode",
                            fontSize = 11.sp,
                            color = AccentOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Divider(color = BorderColor)

                    drawerItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationDrawerItem(
                            label = { Text(item.title, fontWeight = FontWeight.Bold) },
                            selected = isSelected,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(item.route) {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = AccentBlue,
                                unselectedContainerColor = Color.Transparent,
                                selectedTextColor = Color(0xFF381E72),
                                unselectedTextColor = Color(0xFFE6E1E5),
                                selectedIconColor = Color(0xFF381E72),
                                unselectedIconColor = Color(0xFF938F99)
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${item.route}")
                        )
                    }

                    Spacer(modifier = Modifier.weight(1.0f))

                    // User session footer with safe NonCancellable Google sign-out
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardBackground)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .clickable {
                                signOutFromGoogle(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                            .padding(12.dp)
                            .testTag("sign_out_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1.0f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AccentPurple),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = if (currentUser.length >= 2) currentUser.take(2).uppercase() else "US"
                                Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column {
                                Text(
                                    text = currentUser,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("$authProvider • Sign out", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Sign Out",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "NEXUS HUB",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD0BCFF),
                                letterSpacing = 2.sp
                            )
                            val subtitleText = if (selectedSubField.isNotBlank()) {
                                "$currentMode • $selectedSubField"
                            } else {
                                "Domain: $currentMode"
                            }
                            Text(
                                text = subtitleText,
                                fontSize = 10.sp,
                                color = Color.LightGray,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("open_drawer_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("analytics") }) {
                            Icon(Icons.Default.Analytics, contentDescription = "Analytics Quick Toggle", tint = AccentBlue)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = DarkSlateBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF1C1B1F),
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val bottomShortcuts = listOf(
                        BottomNavItem("Dashboard", "dashboard", Icons.Default.Dashboard),
                        BottomNavItem("Resources", "resources", Icons.Default.FolderOpen),
                        BottomNavItem("Notes", "notes", Icons.Default.Description),
                        BottomNavItem("AI Chat", "ai_chat", Icons.Default.AutoAwesome)
                    )

                    bottomShortcuts.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                unselectedIconColor = Color(0x99E6E1E5),
                                selectedTextColor = Color(0xFFEADDFF),
                                unselectedTextColor = Color(0x99E6E1E5),
                                indicatorColor = Color(0xFF4F378B)
                            ),
                            modifier = Modifier.testTag("bottom_nav_${item.route}")
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable("dashboard") {
                    DashboardScreen(viewModel, onNavigate = { navController.navigate(it) })
                }
                composable("domains") {
                    DomainsScreen(viewModel, onNavigate = { navController.navigate(it) })
                }
                composable("resources") {
                    ResourceLibraryScreen(viewModel)
                }
                composable("notes") {
                    NotesScreen(viewModel)
                }
                composable("tasks") {
                    TasksScreen(viewModel)
                }
                composable("productivity") {
                    ProductivityScreen(viewModel)
                }
                composable("student") {
                    StudentCenterScreen(viewModel)
                }
                composable("career") {
                    CareerCenterScreen(viewModel, onNavigate = { navController.navigate(it) })
                }
                composable("ai_chat") {
                    AIChatScreen(viewModel)
                }
                composable("analytics") {
                    AnalyticsScreen(viewModel)
                }
            }
        }
    }
}

data class DrawerItem(val title: String, val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
data class BottomNavItem(val label: String, val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
