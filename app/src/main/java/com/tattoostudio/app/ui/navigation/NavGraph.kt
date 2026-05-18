package com.tattoostudio.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tattoostudio.app.TattooApp
import com.tattoostudio.app.data.repository.AppRepository
import com.tattoostudio.app.ui.screens.appointments.AddAppointmentScreen
import com.tattoostudio.app.ui.screens.appointments.UpcomingAppointmentsScreen
import com.tattoostudio.app.ui.screens.ar.AROverlayScreen
import com.tattoostudio.app.ui.screens.customers.AddEditCustomerScreen
import com.tattoostudio.app.ui.screens.customers.CustomerDetailScreen
import com.tattoostudio.app.ui.screens.customers.CustomersScreen
import com.tattoostudio.app.ui.screens.tattoos.UploadTattooScreen
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.AppointmentViewModel
import com.tattoostudio.app.viewmodel.CustomerViewModel
import com.tattoostudio.app.viewmodel.TattooViewModel

sealed class Screen(val route: String) {
    data object Customers : Screen("customers")
    data object Appointments : Screen("appointments")
    data object AddEditCustomer : Screen("customer/add?customerId={customerId}") {
        fun createRoute(customerId: Long = 0L) =
            if (customerId > 0) "customer/add?customerId=$customerId"
            else "customer/add"
    }
    data object CustomerDetail : Screen("customer/{customerId}") {
        fun createRoute(customerId: Long) = "customer/$customerId"
    }
    data object UploadTattoo : Screen("customer/{customerId}/tattoo/add") {
        fun createRoute(customerId: Long) = "customer/$customerId/tattoo/add"
    }
    data object AROverlay : Screen("ar/{tattooId}") {
        fun createRoute(tattooId: Long) = "ar/$tattooId"
    }
    data object AddAppointment : Screen("customer/{customerId}/appointment/add") {
        fun createRoute(customerId: Long) = "customer/$customerId/appointment/add"
    }
}

data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TattooStudioNavGraph() {
    val navController = rememberNavController()
    val app = TattooApp.instance
    val repository = AppRepository(app.database)

    val customerViewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModel.Factory(repository)
    )
    val tattooViewModel: TattooViewModel = viewModel(
        factory = TattooViewModel.Factory(repository)
    )
    val appointmentViewModel: AppointmentViewModel = viewModel(
        factory = AppointmentViewModel.Factory(repository)
    )

    val bottomNavItems = listOf(
        BottomNavItem("Clients", Icons.Filled.Groups, Icons.Outlined.Groups, Screen.Customers.route),
        BottomNavItem("Schedule", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, Screen.Appointments.route)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in listOf(
        Screen.Customers.route,
        Screen.Appointments.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = InkCharcoal,
                    contentColor = AmberGold,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AmberGold,
                                selectedTextColor = AmberGold,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = AmberGold.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Customers.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Customers.route) {
                CustomersScreen(
                    viewModel = customerViewModel,
                    onCustomerClick = { id ->
                        navController.navigate(Screen.CustomerDetail.createRoute(id))
                    },
                    onAddCustomer = {
                        navController.navigate(Screen.AddEditCustomer.createRoute())
                    }
                )
            }

            composable(Screen.Appointments.route) {
                UpcomingAppointmentsScreen(
                    appointmentViewModel = appointmentViewModel,
                    customerViewModel = customerViewModel,
                    onCustomerClick = { id ->
                        navController.navigate(Screen.CustomerDetail.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.AddEditCustomer.route,
                arguments = listOf(
                    navArgument("customerId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    }
                )
            ) { backStackEntry ->
                val customerId = backStackEntry.arguments?.getLong("customerId") ?: 0L
                AddEditCustomerScreen(
                    customerId = if (customerId > 0) customerId else null,
                    viewModel = customerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.CustomerDetail.route,
                arguments = listOf(
                    navArgument("customerId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val customerId = backStackEntry.arguments?.getLong("customerId") ?: return@composable
                CustomerDetailScreen(
                    customerId = customerId,
                    customerViewModel = customerViewModel,
                    tattooViewModel = tattooViewModel,
                    appointmentViewModel = appointmentViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditCustomer = { id ->
                        navController.navigate(Screen.AddEditCustomer.createRoute(id))
                    },
                    onTattooClick = { _, _ -> },
                    onAddTattoo = { id ->
                        navController.navigate(Screen.UploadTattoo.createRoute(id))
                    },
                    onARPreview = { tattooId ->
                        navController.navigate(Screen.AROverlay.createRoute(tattooId))
                    },
                    onAddAppointment = { id ->
                        navController.navigate(Screen.AddAppointment.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.UploadTattoo.route,
                arguments = listOf(
                    navArgument("customerId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val customerId = backStackEntry.arguments?.getLong("customerId") ?: return@composable
                UploadTattooScreen(
                    customerId = customerId,
                    tattooViewModel = tattooViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AROverlay.route,
                arguments = listOf(
                    navArgument("tattooId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val tattooId = backStackEntry.arguments?.getLong("tattooId") ?: return@composable
                AROverlayScreen(
                    tattooId = tattooId,
                    tattooViewModel = tattooViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AddAppointment.route,
                arguments = listOf(
                    navArgument("customerId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val customerId = backStackEntry.arguments?.getLong("customerId") ?: return@composable
                AddAppointmentScreen(
                    customerId = customerId,
                    appointmentViewModel = appointmentViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
