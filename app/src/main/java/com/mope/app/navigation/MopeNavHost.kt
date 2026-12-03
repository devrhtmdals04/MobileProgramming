package com.mope.app.navigation

import android.net.Uri
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import com.mope.app.BuildConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooWhite
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mope.app.data.repository.ClubAdminRepository
import com.mope.app.ui.screens.admin.ClubAdminScreen
import com.mope.app.ui.screens.admin.ClubAdminViewModel
import com.mope.app.data.repository.RequestRepository
import com.mope.app.data.repository.ChatRepository
import com.mope.app.ui.screens.chat.*
import com.mope.app.ui.screens.request.PendingClubRequests
import com.mope.app.ui.screens.request.ClubActionScreen
import com.mope.app.ui.components.Page
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.catch
import com.mope.app.ui.screens.request.ClubRequestScreen
import com.mope.app.ui.screens.request.ClubRequestState
import com.mope.app.ui.screens.request.ClubRequestViewModel
import com.mope.app.data.repository.AuthRepository
import com.mope.app.data.repository.ClubRepository
import com.mope.app.ui.screens.auth.AuthScreen
import com.mope.app.ui.screens.auth.AuthSessionUiState
import com.mope.app.ui.screens.auth.AuthViewModel
import com.mope.app.ui.screens.auth.ProfileScreen
import com.mope.app.ui.screens.chat.ChatListScreen
import com.mope.app.ui.screens.chat.ChatScreen
import com.mope.app.ui.screens.club.ClubScreen
import com.mope.app.ui.screens.club.ClubViewModel
import com.mope.app.ui.screens.home.HomeScreen
import com.mope.app.ui.screens.home.HomeViewModel
import com.mope.app.ui.screens.home.SavedScreen
import com.mope.app.ui.screens.home.SurveyScreen
import com.mope.app.ui.screens.request.RequestScreen
import com.mope.app.ui.screens.search.SearchScreen
import com.mope.app.ui.screens.search.SearchViewModel

private data class MainTab(val route: String, val label: String, val icon: Int)

private val mainTabs = listOf(
    MainTab("home", "발견", R.drawable.ic_compass),
    MainTab("saved", "찜한 모임", R.drawable.ic_bookmark),
    MainTab("chats", "메시지", R.drawable.ic_message),
    MainTab("profile", "마이", R.drawable.ic_user),
)
private val tabbedRoutes = mainTabs.map { it.route } + listOf("search", "survey")

@Composable
fun MopeNavHost(
    repository: ClubRepository,
    authRepository: AuthRepository? = null,
    clubRequestRepository: RequestRepository? = null,
    clubAdminRepository: ClubAdminRepository? = null,
    chatRepository: ChatRepository? = null,
) {
    if (authRepository != null) {
        AuthenticatedMopeNavHost(repository, authRepository, clubRequestRepository, clubAdminRepository, chatRepository)
    } else {
        MockMopeNavHost(repository)
    }
}

@Composable
private fun AuthenticatedMopeNavHost(
    repository: ClubRepository,
    authRepository: AuthRepository,
    clubRequestRepository: RequestRepository?,
    clubAdminRepository: ClubAdminRepository?,
    chatRepository: ChatRepository?,
) {
    val nav = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory { initializer { AuthViewModel(authRepository) } },
    )
    val activity = LocalContext.current.findActivity()
    val authSession by authViewModel.session.collectAsStateWithLifecycle()
    var mockExploring by rememberSaveable { mutableStateOf(false) }
    val uid = (authSession as? AuthSessionUiState.SignedIn)?.user?.id
    val prefs = LocalContext.current.getSharedPreferences("saved-clubs", Context.MODE_PRIVATE)
    val accountKey = uid?.let { "user-$it" } ?: "guest"
    val savedState = remember(accountKey) { mutableStateOf(prefs.getStringSet(accountKey, emptySet()).orEmpty().toSet()) }
    val currentSaved by androidx.compose.runtime.rememberUpdatedState(savedState)
    val currentAccount by androidx.compose.runtime.rememberUpdatedState(accountKey)
    val route = currentRoute(nav)
    val greeting = (authSession as? AuthSessionUiState.SignedIn)?.user?.displayName ?: "방문자"

    LaunchedEffect(authSession, mockExploring, route) {
        when {
            authSession is AuthSessionUiState.SignedIn && route == "auth" -> {
                mockExploring = false
                nav.navigate("home") {
                    popUpTo("auth") { inclusive = true }
                    launchSingleTop = true
                }
            }
            authSession is AuthSessionUiState.SignedOut &&
                !mockExploring &&
                route != null &&
                route != "auth" -> {
                nav.navigate("auth") {
                    popUpTo(nav.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    MopeScaffold(route = route, nav = nav) {
        NavHost(navController = nav, startDestination = "auth") {
            composable("auth") {
                val form by authViewModel.form.collectAsStateWithLifecycle()
                AuthScreen(
                    form = form,
                    session = authSession,
                    onPhoneNumberChange = authViewModel::onPhoneNumberChange,
                    onCodeChange = authViewModel::onCodeChange,
                    onRequestCode = { authViewModel.requestCode(activity) },
                    onChangePhoneNumber = authViewModel::changePhoneNumber,
                    onCancelProfile = authViewModel::signOut,
                    emulatorMode = BuildConfig.BACKEND == "emulator",
                    onDisplayNameChange = authViewModel::onDisplayNameChange,
                    onSubmit = authViewModel::submit,
                    onRetrySession = authViewModel::retrySession,
                    onExplore = {
                        mockExploring = true
                        nav.navigate("home") { popUpTo("auth") { inclusive = true } }
                    },
                )
            }
            clubRoutes(nav, repository, authRepository, clubRequestRepository, clubAdminRepository, chatRepository,
                savedIds = { currentSaved.value }, onToggleSave = { id ->
                    val ids = currentSaved.value
                    currentSaved.value = if (id in ids) ids - id else ids + id
                    prefs.edit().putStringSet(currentAccount, currentSaved.value).apply()
                }, greeting = greeting) {
                mockExploring = false
                nav.navigate("auth") { popUpTo(nav.graph.id) { inclusive = true } }
            }
            composable("profile") {
                ProfileScreen(
                    user = (authSession as? AuthSessionUiState.SignedIn)?.user,
                    onHistory = { nav.navigate("memberships") },
                    onManageClubs = if (clubAdminRepository != null) ({ nav.navigate("club-admin") }) else null,
                    onSurvey = { nav.navigate("survey") },
                    onRequests = { nav.navigate("requests") },
                    onSignOut = {
                        mockExploring = false
                        authViewModel.signOut()
                    },
                    onLogin = if (authSession !is AuthSessionUiState.SignedIn) {
                        {
                            mockExploring = false
                            nav.navigate("auth") {
                                popUpTo(nav.graph.id) { inclusive = true }
                            }
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun MockMopeNavHost(repository: ClubRepository) {
    val nav = rememberNavController()
    val route = currentRoute(nav)
    var savedIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    MopeScaffold(route = route, nav = nav) {
        NavHost(navController = nav, startDestination = "auth") {
            composable("auth") {
                AuthScreen(
                    onExplore = {
                        nav.navigate("home") { popUpTo("auth") { inclusive = true } }
                    },
                )
            }
            clubRoutes(nav, repository, savedIds = { savedIds.toSet() }, onToggleSave = { id ->
                savedIds = if (id in savedIds) savedIds - id else savedIds + id
            })
            composable("profile") {
                ProfileScreen(
                    user = null,
                    onSignOut = {
                        nav.navigate("auth") {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    },
                    onLogin = {
                        nav.navigate("auth") {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun currentRoute(nav: NavHostController): String? {
    val entry by nav.currentBackStackEntryAsState()
    return entry?.destination?.route
}

private fun openDiscover(nav: NavHostController) {
    nav.navigate("home") {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
    }
}

@Composable
private fun MopeScaffold(
    route: String?,
    nav: NavHostController,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = GrooBackground,
        bottomBar = {
            if (route in tabbedRoutes) {
                Column(Modifier.fillMaxWidth().background(GrooWhite)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLine))
                    Row(
                        Modifier.fillMaxWidth().height(65.dp).padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = route == tab.route || (tab.route == "home" && route in listOf("search", "survey"))
                            Column(
                                Modifier.width(65.dp).quietClick {
                                    if (route != tab.route) {
                                        nav.navigate(tab.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = tab.route != "home"
                                        }
                                    }
                                },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                GrooIcon(tab.icon, tab.label, 22.dp, if (selected) GrooBlue else GrooMuted)
                                Text(
                                    tab.label,
                                    color = if (selected) GrooBlue else GrooMuted,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).background(GrooBackground), content = { content() })
    }
}

private fun androidx.navigation.NavGraphBuilder.clubRoutes(
    nav: NavHostController,
    repository: ClubRepository,
    authRepository: AuthRepository? = null,
    clubRequestRepository: RequestRepository? = null,
    clubAdminRepository: ClubAdminRepository? = null,
    chatRepository: ChatRepository? = null,
    savedIds: () -> Set<String> = { emptySet() },
    onToggleSave: (String) -> Unit = {},
    greeting: String = "방문자",
    onLogin: () -> Unit = { nav.navigate("auth") { popUpTo(nav.graph.id) { inclusive = true } } },
) {
    composable("home") {
        val vm: HomeViewModel = viewModel(
            factory = viewModelFactory { initializer { HomeViewModel(repository) } },
        )
        val state by vm.state.collectAsStateWithLifecycle()
        val clubs by remember(repository) { repository.observeClubs().catch { emit(emptyList()) } }
            .collectAsStateWithLifecycle(emptyList())
        HomeScreen(state, vm::reload, { nav.navigate("promotion/${Uri.encode(it)}") }, clubs, greeting, savedIds(), onToggleSave,
            onNotifications = { nav.navigate("notifications") }, onSearch = { nav.navigate("search") }, onSurvey = { nav.navigate("survey") })
    }
    composable("notifications") {
        val uid = authRepository?.let { remember(it) { it.currentUser }.collectAsStateWithLifecycle(null).value?.id }
        Column {
            com.mope.app.ui.components.GrooHeader("알림", { nav.popBackStack() })
            androidx.compose.runtime.key(uid) {
                if (uid == null || clubRequestRepository == null) Text("로그인하면 알림을 확인할 수 있어요.")
                else {
                    val clubs by remember(repository, uid) { repository.observeClubs().catch { emit(emptyList()) } }
                        .collectAsStateWithLifecycle(emptyList())
                    com.mope.app.ui.screens.home.MembershipNotifications(clubRequestRepository, clubs) { nav.navigate("memberships") }
                }
            }
        }
    }
    composable("saved") {
        var retry by remember { androidx.compose.runtime.mutableIntStateOf(0) }
        val clubs by remember(repository, retry) {
            com.mope.app.ui.screens.home.savedDirectoryState(repository.observeClubs())
        }.collectAsStateWithLifecycle(com.mope.app.ui.components.LoadState.Loading)
        SavedScreen(clubs, { retry++ }, savedIds(), onToggleSave, { nav.navigate("club/${Uri.encode(it)}") }, onBrowse = { openDiscover(nav) })
    }
    composable("survey") {
        val uid = authRepository?.let { remember(it) { it.currentUser }.collectAsStateWithLifecycle(null).value?.id }
        androidx.compose.runtime.key(uid) {
            SurveyScreen(clubRequestRepository.takeIf { uid != null }, { nav.popBackStack() }) { nav.navigate("requests") }
        }
    }
    composable("search") {
        val vm: SearchViewModel = viewModel(
            factory = viewModelFactory { initializer { SearchViewModel(repository) } },
        )
        val state by vm.state.collectAsStateWithLifecycle()
        val query by vm.query.collectAsStateWithLifecycle()
        val category by vm.category.collectAsStateWithLifecycle()
        val categories by vm.categories.collectAsStateWithLifecycle()
        SearchScreen(state, query, category, vm::setQuery, vm::setCategory, vm::reload,
            onClub = { nav.navigate("club/${Uri.encode(it)}") }, categories = categories,
            onBack = { nav.popBackStack() }, savedIds = savedIds(), onToggleSave = onToggleSave,
            onSurvey = { nav.navigate("survey") })
    }
    listOf("club", "promotion").forEach { kind ->
        composable("$kind/{id}") { backStack ->
            val id = backStack.arguments?.getString("id").orEmpty()
            val vm: ClubViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { ClubViewModel(repository, id, kind == "promotion") }
                },
            )
            val state by vm.state.collectAsStateWithLifecycle()
            val user = authRepository?.let { remember(it) { it.currentUser }.collectAsStateWithLifecycle(null).value }
            ClubScreen(
                state,
                { nav.popBackStack() },
                { nav.navigate("chat/${Uri.encode(it)}") },
                { nav.navigate("apply/${Uri.encode(it)}") },
                tagUpdateFailed = vm.tagUpdateFailed.collectAsStateWithLifecycle().value,
                currentUid = user?.id,
                comments = { clubId ->
                    val uid = user?.id
                    if (uid != null && clubRequestRepository != null) androidx.compose.runtime.key(uid, clubId) {
                        com.mope.app.ui.screens.club.ClubComments(clubId, uid, clubRequestRepository)
                    } else Text("로그인 후 댓글을 이용할 수 있어요.")
                },
                onReview = if (clubRequestRepository == null) null else ({ id -> nav.navigate("review/${Uri.encode(id)}") }),
                onPublish = { nav.navigate("publish/${Uri.encode(it)}") },
                onRetry = vm::retry,
                onAdminRequest = if (clubAdminRepository != null) ({ id -> nav.navigate("admin-apply/${Uri.encode(id)}") }) else null,
                savedIds = savedIds(),
                onToggleSave = onToggleSave,
                onUpdateTags = { clubId, focus, recruiting -> vm.updateTags(clubId, focus, recruiting, user?.id) },
            )
        }
    }
    listOf("club-admin", "admin-apply/{clubId}").forEach { target ->
        composable(target) { entry ->
            if (authRepository != null && clubAdminRepository != null) {
                val vm: ClubAdminViewModel = viewModel(factory = viewModelFactory {
                    initializer { ClubAdminViewModel(authRepository, clubAdminRepository, repository) }
                })
                val state by vm.state.collectAsStateWithLifecycle()
                ClubAdminScreen(state, entry.arguments?.getString("clubId"), vm::apply, vm::review,
                    vm::saveClub, vm::reload, { nav.popBackStack() }, onLogin,
                    onPublish = { nav.navigate("publish/${Uri.encode(it)}") }) {
                    if (clubRequestRepository != null) PendingClubRequests(clubRequestRepository)
                }
            }
        }
    }
    composable("chats") {
        if (authRepository == null || chatRepository == null) ChatListScreen(onBrowse = { openDiscover(nav) })
        else ChatListRoute(authRepository, chatRepository) { state, retry ->
            val clubs by remember(repository) { repository.observeClubs().catch { emit(emptyList()) } }
                .collectAsStateWithLifecycle(emptyList())
            Page("내 대화") {
                if (state.isLoading) CircularProgressIndicator()
                state.error?.let { error ->
                    Text(error.message)
                    TextButton(onClick = if (error.requiresSignIn) onLogin else retry) {
                        Text(if (error.requiresSignIn) "로그인" else "다시 시도")
                    }
                }
                ChatListScreen(
                    state.rooms.map { room -> room.id to (clubs.find { it.id == room.clubId }?.name ?: room.clubId) },
                    onOpen = { nav.navigate("room/${Uri.encode(it)}") },
                    onBrowse = { openDiscover(nav) },
                )
            }
        }
    }
    listOf("chat/{clubId}", "room/{roomId}").forEach { route ->
        composable(route) { entry ->
            val clubId = entry.arguments?.getString("clubId")
            if (authRepository == null || chatRepository == null) ChatScreen(clubId.orEmpty()) { nav.popBackStack() }
            else {
                val target = clubId?.let { ChatTarget.Club(it) } ?: ChatTarget.Room(entry.arguments?.getString("roomId").orEmpty())
                ChatRoomRoute(target, authRepository, chatRepository) { state, actions ->
                    val clubs by remember(repository) { repository.observeClubs().catch { emit(emptyList()) } }
                        .collectAsStateWithLifecycle(emptyList())
                    val roomClubId = clubId ?: state.roomId?.substringBefore("__")
                    val club = clubs.find { it.id == roomClubId }
                    LiveChatScreen(state, actions, { nav.popBackStack() }, onLogin, club?.name ?: "동아리", club?.recruitment ?: "모집 문의")
                }
            }
        }
    }
    composable("review/{clubId}") { entry ->
        if (clubRequestRepository != null) com.mope.app.ui.screens.request.MembershipReview(
            entry.arguments?.getString("clubId").orEmpty(), clubRequestRepository, { nav.popBackStack() })
    }
    composable("requests") { entry ->
        if (authRepository != null && clubRequestRepository != null) {
            val vm: ClubRequestViewModel = viewModel(factory = viewModelFactory {
                initializer { ClubRequestViewModel(authRepository, clubRequestRepository, entry.savedStateHandle) }
            })
            val state by vm.state.collectAsStateWithLifecycle()
            ClubRequestScreen(state, vm::onNameChange, vm::onPurposeChange, vm::submit, vm::reloadHistory, onLogin)
        } else {
            ClubRequestScreen(ClubRequestState(), {}, {}, {}, {}, onLogin)
        }
    }
    listOf("apply/{clubId}", "publish/{clubId}", "memberships").forEach { route ->
        composable(route) { entry ->
            val clubId = entry.arguments?.getString("clubId")
            if (authRepository == null || clubRequestRepository == null) RequestScreen(clubId) { nav.popBackStack() }
            else {
                val user by remember(authRepository) { authRepository.currentUser }.collectAsStateWithLifecycle(null)
                ClubActionScreen(clubId, route == "publish/{clubId}", user?.id, repository,
                    clubRequestRepository, { nav.popBackStack() }, onLogin)
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
