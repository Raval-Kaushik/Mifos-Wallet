package com.metagridrpt.savmoney.feature.savedcards.details

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions

private const val ROUTE = "card_detail"
private const val CARD_ID = "cardId"

private const val BASE_ROUTE = "$ROUTE?$CARD_ID={$CARD_ID}"

fun NavGraphBuilder.cardDetailRoute(
    navigateBack: () -> Unit,
) {
    composableWithSlideTransitions(
        route = BASE_ROUTE,
        arguments = listOf(
            navArgument(CARD_ID) { type = NavType.LongType },
        ),
    ) {
        CardDetailScreen(
            navigateBack = navigateBack,
        )
    }
}

fun NavController.navigateToCardDetails(cardId: Long) {
    navigate("$ROUTE?$CARD_ID=$cardId")
}
