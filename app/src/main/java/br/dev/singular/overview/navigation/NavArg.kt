package br.dev.singular.overview.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument
import br.dev.singular.overview.presentation.ui.navigation.Destination

class NavArg {
    companion object {
        val ID = navArgument(name = Destination.ID_PARAM) { type = NavType.LongType }
        val TYPE = navArgument(name = Destination.TYPE_PARAM) { type = NavType.StringType }
        val BACKSTACK = navArgument(name = Destination.BACKSTACK_PARAM) { type = NavType.BoolType }
        val SEASON_NUMBER =
            navArgument(name = Destination.SEASON_NUMBER_PARAM) { type = NavType.IntType }
        val EPISODE_NUMBER =
            navArgument(name = Destination.EPISODE_NUMBER_PARAM) { type = NavType.IntType }
    }
}
