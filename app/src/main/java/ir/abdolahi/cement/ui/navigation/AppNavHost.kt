package ir.abdolahi.cement.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.abdolahi.cement.di.AppContainer
import ir.abdolahi.cement.ui.channels.*
import ir.abdolahi.cement.ui.common.appViewModelFactory
import ir.abdolahi.cement.ui.dashboard.*
import ir.abdolahi.cement.ui.history.*
import ir.abdolahi.cement.ui.login.*
import ir.abdolahi.cement.ui.common.LoadingBox
import ir.abdolahi.cement.ui.posts.*
import ir.abdolahi.cement.ui.settings.*
import ir.abdolahi.cement.ui.wizard.*

private object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val COMPETITOR_CHANNELS = "competitor_channels"
    const val COMPETITOR_POSTS = "competitor_posts"
    const val OUTGOING_CHANNELS = "outgoing_channels"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val WIZARD = "wizard/{postId}"
    fun wizard(postId: Long) = "wizard/$postId"
}

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val tokenLoading = "__loading__"
    val token by container.authRepository.token.collectAsState(initial = tokenLoading)

    if (token == tokenLoading) {
        LoadingBox("در حال بررسی ورود...")
        return
    }

    val startDestination = if (token.isNullOrBlank()) Routes.LOGIN else Routes.DASHBOARD

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            val vm: AuthViewModel = viewModel(factory = appViewModelFactory { AuthViewModel(container.authRepository) })
            LoginScreen(vm) {
                navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        }
        composable(Routes.DASHBOARD) {
            val vm: DashboardViewModel = viewModel(factory = appViewModelFactory { DashboardViewModel(container.contentRepository) })
            DashboardScreen(
                viewModel = vm,
                onCompetitorChannels = { navController.navigate(Routes.COMPETITOR_CHANNELS) },
                onCompetitorPosts = { navController.navigate(Routes.COMPETITOR_POSTS) },
                onOutgoingChannels = { navController.navigate(Routes.OUTGOING_CHANNELS) },
                onHistory = { navController.navigate(Routes.HISTORY) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.COMPETITOR_CHANNELS) {
            val vm: ChannelsViewModel = viewModel(factory = appViewModelFactory { ChannelsViewModel(container.contentRepository) })
            CompetitorChannelsScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.OUTGOING_CHANNELS) {
            val vm: ChannelsViewModel = viewModel(factory = appViewModelFactory { ChannelsViewModel(container.contentRepository) })
            OutgoingChannelsScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.COMPETITOR_POSTS) {
            val vm: CompetitorPostsViewModel = viewModel(factory = appViewModelFactory { CompetitorPostsViewModel(container.contentRepository) })
            CompetitorPostsScreen(vm, onBack = { navController.popBackStack() }, onConvert = { postId -> navController.navigate(Routes.wizard(postId)) })
        }
        composable(
            route = Routes.WIZARD,
            arguments = listOf(navArgument("postId") { type = NavType.LongType })
        ) { entry ->
            val postId = entry.arguments?.getLong("postId") ?: 0L
            val vm: PostWizardViewModel = viewModel(factory = appViewModelFactory { PostWizardViewModel(container.contentRepository) })
            PostWizardScreen(postId, vm) { navController.popBackStack() }
        }
        composable(Routes.HISTORY) {
            val vm: HistoryViewModel = viewModel(factory = appViewModelFactory { HistoryViewModel(container.contentRepository) })
            HistoryScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.SETTINGS) {
            val vm: BrandSettingsViewModel = viewModel(factory = appViewModelFactory { BrandSettingsViewModel(container.contentRepository) })
            BrandSettingsScreen(vm) { navController.popBackStack() }
        }
    }
}
