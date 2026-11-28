package com.galaxymap.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.galaxymap.app.ui.detail.DestinationDetailViewModel
import com.galaxymap.app.ui.map.MapViewModel
import com.galaxymap.app.ui.navigation.NavigationViewModel
import com.galaxymap.app.ui.profile.ProfileViewModel
import com.galaxymap.app.ui.route.RouteViewModel
import com.galaxymap.app.ui.search.SearchViewModel
import com.galaxymap.app.ui.services.ServicesViewModel

class GalaxyViewModelFactory(
    private val container: AppContainer,
    private val destinationId: String? = null,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(MapViewModel::class.java) -> {
                MapViewModel(container.repository, container.userPreferences)
            }
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                SearchViewModel(container.repository, container.userPreferences)
            }
            modelClass.isAssignableFrom(RouteViewModel::class.java) -> {
                RouteViewModel(container.repository, container.journeyStore)
            }
            modelClass.isAssignableFrom(NavigationViewModel::class.java) -> {
                NavigationViewModel(
                    repository = container.repository,
                    userPreferences = container.userPreferences,
                    journeyStore = container.journeyStore,
                    speech = container.speechAnnouncer,
                )
            }
            modelClass.isAssignableFrom(DestinationDetailViewModel::class.java) -> {
                DestinationDetailViewModel(
                    repository = container.repository,
                    userPreferences = container.userPreferences,
                    destinationId = destinationId ?: error("缺少目的地参数"),
                )
            }
            modelClass.isAssignableFrom(ServicesViewModel::class.java) -> {
                ServicesViewModel(container.repository)
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(
                    repository = container.repository,
                    userPreferences = container.userPreferences,
                    journeyStore = container.journeyStore,
                    speech = container.speechAnnouncer,
                )
            }
            else -> error("未注册的 ViewModel: ${modelClass.name}")
        }
        return viewModel as T
    }
}
