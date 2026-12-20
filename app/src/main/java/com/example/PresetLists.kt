package com.example

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

data class OptionPreset(
    val id: String,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
    val items: List<String>,
)

val QuickOptionPresets = listOf(
    OptionPreset(
        id = "eat",
        titleRes = R.string.preset_what_to_eat,
        icon = Icons.Rounded.Restaurant,
        items = listOf("Pizza", "Sushi", "Tacos", "Burgers", "Thai", "Salad"),
    ),
    OptionPreset(
        id = "movie",
        titleRes = R.string.preset_movie_night,
        icon = Icons.Rounded.Movie,
        items = listOf("Comedy", "Sci-Fi", "Thriller", "Drama", "Animated"),
    ),
    OptionPreset(
        id = "coin",
        titleRes = R.string.preset_coin_flip,
        icon = Icons.Rounded.MonetizationOn,
        items = listOf("Heads", "Tails"),
    ),
    OptionPreset(
        id = "weekend",
        titleRes = R.string.preset_weekend,
        icon = Icons.Rounded.WbSunny,
        items = listOf("Coffee walk", "Game night", "Explore", "Cook", "Relax"),
    ),
    OptionPreset(
        id = "yes_no",
        titleRes = R.string.preset_yes_or_no,
        icon = Icons.Rounded.AutoAwesome,
        items = listOf("Yes", "No", "Maybe later"),
    ),
    OptionPreset(
        id = "first",
        titleRes = R.string.preset_who_first,
        icon = Icons.Rounded.Groups,
        items = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
    ),
)
