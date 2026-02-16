package com.crm.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.crm.android.ui.companies.CompanyFormScreen
import com.crm.android.ui.companies.CompanyListScreen
import com.crm.android.ui.contacts.ContactFormScreen
import com.crm.android.ui.contacts.ContactListScreen
import com.crm.android.ui.dashboard.DashboardScreen
import com.crm.android.ui.deals.DealFormScreen
import com.crm.android.ui.deals.DealListScreen
import com.crm.android.ui.tasks.TaskFormScreen
import com.crm.android.ui.tasks.TaskListScreen

@Composable
fun CrmNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.DASHBOARD, modifier = modifier) {
        composable(Routes.DASHBOARD) {
            DashboardScreen()
        }

        composable(Routes.CONTACTS) {
            ContactListScreen(
                onAdd = { navController.navigate(Routes.contactForm()) },
                onEdit = { navController.navigate(Routes.contactForm(it)) },
            )
        }
        composable(
            Routes.CONTACT_FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val id = backStack.arguments?.getString("id")?.toLongOrNull()
            ContactFormScreen(id = id, onBack = { navController.popBackStack() })
        }

        composable(Routes.COMPANIES) {
            CompanyListScreen(
                onAdd = { navController.navigate(Routes.companyForm()) },
                onEdit = { navController.navigate(Routes.companyForm(it)) },
            )
        }
        composable(
            Routes.COMPANY_FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val id = backStack.arguments?.getString("id")?.toLongOrNull()
            CompanyFormScreen(id = id, onBack = { navController.popBackStack() })
        }

        composable(Routes.DEALS) {
            DealListScreen(
                onAdd = { navController.navigate(Routes.dealForm()) },
                onEdit = { navController.navigate(Routes.dealForm(it)) },
            )
        }
        composable(
            Routes.DEAL_FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val id = backStack.arguments?.getString("id")?.toLongOrNull()
            DealFormScreen(id = id, onBack = { navController.popBackStack() })
        }

        composable(Routes.TASKS) {
            TaskListScreen(
                onAdd = { navController.navigate(Routes.taskForm()) },
                onEdit = { navController.navigate(Routes.taskForm(it)) },
            )
        }
        composable(
            Routes.TASK_FORM,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val id = backStack.arguments?.getString("id")?.toLongOrNull()
            TaskFormScreen(id = id, onBack = { navController.popBackStack() })
        }
    }
}
