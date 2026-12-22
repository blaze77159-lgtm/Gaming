package com.example.data

data class TopUpPackage(
    val id: String,
    val gameId: String,
    val label: String,
    val units: Long,
    val priceInr: Double,
    val bonusLabel: String = "",
)

/**
 * Built-in catalog metadata used as initial seed / fallback when Firestore games collection
 * has not yet been populated by OWNER_ADMIN. Contains NO fake live player statistics.
 */
object BlazeCatalog {
    val defaultGames: List<GameItem> = listOf(
        GameItem(
            id = "free_fire",
            title = "Free Fire",
            category = "BATTLE_ROYALE",
            tagline = "Fast 10-minute survival shooter squads",
            coverKey = "BR",
            enabled = true,
            featured = true,
            statsProviderStatus = "DEMO_PREVIEW",
            currencyName = "Diamonds",
        ),
        GameItem(
            id = "free_fire_max",
            title = "Free Fire MAX",
            category = "BATTLE_ROYALE",
            tagline = "HD upgraded arenas & Craftland custom rooms",
            coverKey = "BR",
            enabled = true,
            featured = true,
            statsProviderStatus = "DEMO_PREVIEW",
            currencyName = "Diamonds",
        ),
        GameItem(
            id = "bgmi",
            title = "BGMI",
            category = "BATTLE_ROYALE",
            tagline = "Battlegrounds Mobile India competitive squads",
            coverKey = "BR",
            enabled = true,
            featured = true,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "UC",
        ),
        GameItem(
            id = "pubg_mobile",
            title = "PUBG Mobile",
            category = "BATTLE_ROYALE",
            tagline = "Classic 100-player tactical battle royale",
            coverKey = "BR",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "UC",
        ),
        GameItem(
            id = "valorant",
            title = "Valorant",
            category = "SHOOTER",
            tagline = "5v5 character-based tactical precision FPS",
            coverKey = "FPS",
            enabled = true,
            featured = true,
            statsProviderStatus = "DEMO_PREVIEW",
            currencyName = "VP",
        ),
        GameItem(
            id = "cod_mobile",
            title = "Call of Duty Mobile",
            category = "SHOOTER",
            tagline = "Multiplayer ranked & fast-paced BR modes",
            coverKey = "FPS",
            enabled = true,
            featured = true,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "CP",
        ),
        GameItem(
            id = "fortnite",
            title = "Fortnite",
            category = "BATTLE_ROYALE",
            tagline = "Build, zero-build & creative island battles",
            coverKey = "ARENA",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "V-Bucks",
        ),
        GameItem(
            id = "roblox",
            title = "Roblox",
            category = "SANDBOX",
            tagline = "Millions of player-built experiences",
            coverKey = "SANDBOX",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "Robux",
        ),
        GameItem(
            id = "minecraft",
            title = "Minecraft",
            category = "SANDBOX",
            tagline = "Survival realms, SMP servers & builds",
            coverKey = "SANDBOX",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "Minecoins",
        ),
        GameItem(
            id = "gta_v",
            title = "GTA V",
            category = "OPEN_WORLD",
            tagline = "Heists, RP servers & Los Santos crews",
            coverKey = "ARENA",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "Shark Cards",
        ),
        GameItem(
            id = "mlbb",
            title = "Mobile Legends",
            category = "MOBA",
            tagline = "5v5 ranked MOBA squad championships",
            coverKey = "ARENA",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "Diamonds",
        ),
        GameItem(
            id = "cs2",
            title = "Counter-Strike 2",
            category = "SHOOTER",
            tagline = "Premier competitive 5v5 bomb defusal",
            coverKey = "FPS",
            enabled = true,
            featured = false,
            statsProviderStatus = "UNAVAILABLE",
            currencyName = "Credits",
        ),
    )

    val gameCategories = listOf("ALL", "BATTLE_ROYALE", "SHOOTER", "SANDBOX", "OPEN_WORLD", "MOBA")

    fun packagesForGame(game: GameItem): List<TopUpPackage> {
        val unitName = game.currencyName
        return listOf(
            TopUpPackage("${game.id}_p1", game.id, "100 $unitName", 100L, 80.0),
            TopUpPackage("${game.id}_p2", game.id, "310 $unitName", 310L, 240.0, "+30 Bonus"),
            TopUpPackage("${game.id}_p3", game.id, "520 $unitName", 520L, 400.0, "Popular"),
            TopUpPackage("${game.id}_p4", game.id, "1,060 $unitName", 1060L, 800.0, "+106 Bonus"),
            TopUpPackage("${game.id}_p5", game.id, "2,180 $unitName", 2180L, 1600.0, "Best Value"),
            TopUpPackage("${game.id}_p6", game.id, "5,600 $unitName", 5600L, 4000.0, "Pro Bundle"),
        )
    }

    fun categoryLabel(category: String): String = when (category) {
        "ALL" -> "All"
        "BATTLE_ROYALE" -> "Battle Royale"
        "SHOOTER" -> "Shooter"
        "SANDBOX" -> "Sandbox"
        "OPEN_WORLD" -> "Open World"
        "ACTION" -> "Action"
        "MOBA" -> "MOBA"
        else -> category.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
    }

    fun providerStatusLabel(status: String): String = when (status) {
        "VERIFIED_API" -> "Verified API"
        "DEMO_PREVIEW" -> "Demo Preview"
        else -> "API Unavailable"
    }
}
