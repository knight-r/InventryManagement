package com.example.inventryman.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.inventryman.ui.about.DeveloperScreen
import com.example.inventryman.ui.billing.BillDetailScreen
import com.example.inventryman.ui.billing.BillListScreen
import com.example.inventryman.ui.billing.BillViewModel
import com.example.inventryman.ui.billing.CreateBillScreen
import com.example.inventryman.ui.components.AppDrawerContent
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object BillList : Screen("bill_list")
    object CreateBill : Screen("create_bill")
    object Developer : Screen("developer")
    object BillDetail : Screen("bill_detail/{billId}") {
        fun createRoute(billId: Long) = "bill_detail/$billId"
    }
    object EditBill : Screen("edit_bill/{billId}") {
        fun createRoute(billId: Long) = "edit_bill/$billId"
    }
}

@Composable
fun AppNavGraph(navController: NavHostController, billViewModel: BillViewModel) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                currentRoute = currentRoute,
                onHomeClick = {
                    scope.launch { drawerState.close() }
                    if (currentRoute != Screen.BillList.route) {
                        navController.navigate(Screen.BillList.route) {
                            popUpTo(Screen.BillList.route) { inclusive = true }
                        }
                    }
                },
                onDeveloperClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Developer.route)
                }
            )
        }
    ) {
        NavHost(navController = navController, startDestination = Screen.BillList.route) {

            composable(Screen.BillList.route) {
                BillListScreen(
                    viewModel = billViewModel,
                    onCreateBill = { navController.navigate(Screen.CreateBill.route) },
                    onOpenBill = { billId -> navController.navigate(Screen.BillDetail.createRoute(billId)) },
                    onOpenDrawer = { scope.launch { drawerState.open() } }
                )
            }

            composable(Screen.CreateBill.route) {
                CreateBillScreen(
                    viewModel = billViewModel,
                    onBillSaved = { billId ->
                        navController.popBackStack()
                        navController.navigate(Screen.BillDetail.createRoute(billId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditBill.route,
                arguments = listOf(navArgument("billId") { type = NavType.LongType })
            ) { backStackEntry ->
                val billId = backStackEntry.arguments?.getLong("billId") ?: 0L
                androidx.compose.runtime.LaunchedEffect(billId) {
                    billViewModel.loadBillForEditing(billId)
                }
                CreateBillScreen(
                    viewModel = billViewModel,
                    onBillSaved = { savedId ->
                        navController.popBackStack()
                        billViewModel.loadBill(savedId)
                    },
                    onBack = {
                        billViewModel.resetForm()
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.BillDetail.route,
                arguments = listOf(navArgument("billId") { type = NavType.LongType })
            ) { backStackEntry ->
                BillDetailScreen(
                    billId = backStackEntry.arguments?.getLong("billId") ?: 0L,
                    viewModel = billViewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { billId -> navController.navigate(Screen.EditBill.createRoute(billId)) }
                )
            }

            composable(Screen.Developer.route) {
                DeveloperScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
