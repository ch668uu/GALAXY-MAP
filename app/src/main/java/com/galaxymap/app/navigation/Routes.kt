package com.galaxymap.app.navigation

object Routes {
    const val MAP = "map"
    const val SEARCH = "search"
    const val ROUTE = "route"
    const val SERVICES = "services"
    const val PROFILE = "profile"

    const val ARG_DESTINATION_ID = "destinationId"

    const val DESTINATION = "destination/{$ARG_DESTINATION_ID}"
    const val NAVIGATION = "navigation"
    const val FAVORITES = "favorites"
    const val HISTORY = "history"
    const val RECENT_SEARCHES = "recent-searches"
    const val RADIO = "radio"
    const val WEATHER = "weather"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val SHIP = "ship"

    fun destination(id: String): String = "destination/$id"
}
