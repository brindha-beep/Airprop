package com.example

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AirPropDatabase
import com.example.data.AirPropApiClient
import com.example.data.AirPropRepository
import com.example.data.SessionPreferences
import com.example.ui.auth.AuthViewModel
import com.example.ui.theme.AirPropTheme
import com.example.ui.workspace.CrmViewModel
import com.example.ui.workspace.OperationsViewModel
import com.example.ui.workspace.PartnersViewModel
import com.example.ui.workspace.WorkspaceViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AirPropDatabase.getInstance(applicationContext)
    val sessionPrefs = SessionPreferences(applicationContext)
    val apiClient = AirPropApiClient(contentResolver, BuildConfig.AIRPROP_API_BASE_URL)
    val repository = AirPropRepository(database.airPropDao(), sessionPrefs, apiClient)
    val connectivityManager = applicationContext.getSystemService(ConnectivityManager::class.java)
    val isNetworkAvailable: () -> Boolean = {
      val activeNetwork = connectivityManager?.activeNetwork
      val capabilities = if (activeNetwork != null) connectivityManager.getNetworkCapabilities(activeNetwork) else null
      capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    val factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
          modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository, isNetworkAvailable) as T
          modelClass.isAssignableFrom(WorkspaceViewModel::class.java) -> WorkspaceViewModel(repository) as T
          modelClass.isAssignableFrom(PartnersViewModel::class.java) -> PartnersViewModel(repository) as T
          modelClass.isAssignableFrom(CrmViewModel::class.java) -> CrmViewModel(repository) as T
          modelClass.isAssignableFrom(OperationsViewModel::class.java) -> OperationsViewModel(repository) as T
          else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
      }
    }

    setContent {
      AirPropTheme {
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        val workspaceViewModel: WorkspaceViewModel = viewModel(factory = factory)
        val partnersViewModel: PartnersViewModel = viewModel(factory = factory)
        val crmViewModel: CrmViewModel = viewModel(factory = factory)
        val operationsViewModel: OperationsViewModel = viewModel(factory = factory)
        AirPropApp(
          authViewModel = authViewModel,
          workspaceViewModel = workspaceViewModel,
          partnersViewModel = partnersViewModel,
          crmViewModel = crmViewModel,
          operationsViewModel = operationsViewModel,
        )
      }
    }
  }
}
