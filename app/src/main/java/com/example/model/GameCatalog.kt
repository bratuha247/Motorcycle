package com.example.model

object GameCatalog {

    val bikes: List<BikeSpec> = listOf(
        BikeSpec(1, "Trail Dirt", "Agile all-terrain starter bike", BikeFrameStyle.DIRT_TRAIL, 0, 0.52f, 0.54f, 0.62f, 0.45f, 0.58f, 0xFFE53935.toInt(), 0xFFFFD54F.toInt()),
        BikeSpec(2, "Racing Bike", "Balanced track racer with crisp grip", BikeFrameStyle.RACING_MOTO, 500, 0.60f, 0.62f, 0.66f, 0.48f, 0.62f, 0xFFD32F2F.toInt(), 0xFFFFFFFF.toInt()),
        BikeSpec(3, "Sport Bike", "High-revving street & ramp sprinter", BikeFrameStyle.SPORT_BIKE, 750, 0.66f, 0.64f, 0.68f, 0.52f, 0.64f, 0xFF1E88E5.toInt(), 0xFF81D4FA.toInt()),
        BikeSpec(4, "Super Bike", "Aerodynamic chassis for long jumps", BikeFrameStyle.SUPER_BIKE, 1000, 0.72f, 0.68f, 0.70f, 0.54f, 0.68f, 0xFFFBC02D.toInt(), 0xFF212121.toInt()),
        BikeSpec(5, "Monster Bike", "Oversized shocks & heavy hill torque", BikeFrameStyle.MONSTER_BIKE, 1500, 0.70f, 0.76f, 0.66f, 0.72f, 0.74f, 0xFF43A047.toInt(), 0xFFCCFF90.toInt()),
        BikeSpec(6, "Xtreme Bike", "Pro stunt frame built for triple flips", BikeFrameStyle.XTREME_BIKE, 2000, 0.78f, 0.75f, 0.80f, 0.46f, 0.78f, 0xFF8E24AA.toInt(), 0xFFEA80FC.toInt()),
        BikeSpec(7, "Dune Runner", "Wide paddle tires for steep climbs", BikeFrameStyle.DUNE_RUNNER, 2600, 0.76f, 0.80f, 0.74f, 0.62f, 0.75f, 0xFFFB8C00.toInt(), 0xFFFFE082.toInt()),
        BikeSpec(8, "Frost Enduro", "Spiked tires for icy mountain grip", BikeFrameStyle.FROST_ENDURO, 3200, 0.80f, 0.78f, 0.84f, 0.58f, 0.76f, 0xFF00ACC1.toInt(), 0xFFE0F7FA.toInt()),
        BikeSpec(9, "Turbo Chopper", "Low-slung cruiser with massive thrust", BikeFrameStyle.TURBO_CHOPPER, 4000, 0.84f, 0.82f, 0.72f, 0.75f, 0.72f, 0xFF5E35B1.toInt(), 0xFFFFCA28.toInt()),
        BikeSpec(10, "Cyber Moto", "Lightweight neon carbon stunt machine", BikeFrameStyle.CYBER_MOTO, 5000, 0.86f, 0.84f, 0.86f, 0.44f, 0.84f, 0xFF00E5FF.toInt(), 0xFF1A237E.toInt()),
        BikeSpec(11, "Magma Hawk", "Heat-shielded frame for volcano leaps", BikeFrameStyle.MAGMA_HAWK, 6200, 0.88f, 0.86f, 0.84f, 0.60f, 0.86f, 0xFFFF5722.toInt(), 0xFFFFAB00.toInt()),
        BikeSpec(12, "Shadow Ninja", "Stealth titanium super-agile racer", BikeFrameStyle.SHADOW_NINJA, 7500, 0.90f, 0.88f, 0.92f, 0.42f, 0.88f, 0xFF263238.toInt(), 0xFFFF1744.toInt()),
        BikeSpec(13, "Volt Striker", "Instant electric torque off the line", BikeFrameStyle.VOLT_STRIKER, 9000, 0.92f, 0.95f, 0.88f, 0.50f, 0.90f, 0xFFC6FF00.toInt(), 0xFF00B0FF.toInt()),
        BikeSpec(14, "Aero GP", "Championship prototype speedster", BikeFrameStyle.AERO_GP, 10500, 0.96f, 0.92f, 0.90f, 0.48f, 0.92f, 0xFFEC407A.toInt(), 0xFFFFFFFF.toInt()),
        BikeSpec(15, "Apex Legend", "Ultimate gold-trimmed championship bike", BikeFrameStyle.APEX_LEGEND, 12500, 1.00f, 0.98f, 0.96f, 0.52f, 0.98f, 0xFFFFB300.toInt(), 0xFF111827.toInt())
    )

    val outfits: List<ShopItem> = listOf(
        ShopItem("outfit_classic_red", ShopCategory.OUTFITS, "Crimson Rider", "Classic pro motocross racing suit", 0, 0xFFE53935.toInt(), 0xFF1E293B.toInt()),
        ShopItem("outfit_cobalt_pro", ShopCategory.OUTFITS, "Cobalt Team", "Aerodynamic blue factory racing jersey", 450, 0xFF1E88E5.toInt(), 0xFFFFFFFF.toInt()),
        ShopItem("outfit_desert_nomad", ShopCategory.OUTFITS, "Dune Armor", "Sand-resistant desert rally gear", 700, 0xFFF59E0B.toInt(), 0xFF451A03.toInt()),
        ShopItem("outfit_arctic_fox", ShopCategory.OUTFITS, "Glacier Suit", "Insulated alpine white & cyan suit", 1000, 0xFF06B6D4.toInt(), 0xFFF8FAFC.toInt()),
        ShopItem("outfit_neon_hazard", ShopCategory.OUTFITS, "Hazard Volt", "High-vis industrial stunt armor", 1400, 0xFF84CC16.toInt(), 0xFF18181B.toInt()),
        ShopItem("outfit_magma_champ", ShopCategory.OUTFITS, "Inferno Ace", "Fireproof gold & obsidian suit", 2000, 0xFFFF5722.toInt(), 0xFFFFD54F.toInt())
    )

    val helmets: List<ShopItem> = listOf(
        ShopItem("helmet_pro_red", ShopCategory.HELMETS, "Pro MX Helmet", "Full-face visor with red racing stripes", 0, 0xFFD32F2F.toInt(), 0xFF111827.toInt()),
        ShopItem("helmet_aero_carbon", ShopCategory.HELMETS, "Carbon Aero", "Matte carbon fiber with tinted visor", 400, 0xFF1F2937.toInt(), 0xFF38BDF8.toInt()),
        ShopItem("helmet_gold_visor", ShopCategory.HELMETS, "Golden Crown", "Mirror gold visor championship shell", 800, 0xFFFFB800.toInt(), 0xFF1E1B4B.toInt()),
        ShopItem("helmet_frost_guard", ShopCategory.HELMETS, "Frost Guard", "Ice-blue insulated stunt helmet", 1100, 0xFF0EA5E9.toInt(), 0xFFE0F2FE.toInt()),
        ShopItem("helmet_cyber_visor", ShopCategory.HELMETS, "Cyber Neon", "Glowing cyan HUD-style visor", 1500, 0xFF6D28D9.toInt(), 0xFF22D3EE.toInt()),
        ShopItem("helmet_volcano_flame", ShopCategory.HELMETS, "Magma Horn", "Ember-forged volcanic racing helmet", 2200, 0xFFDC2626.toInt(), 0xFFFB923C.toInt())
    )

    val colors: List<ShopItem> = listOf(
        ShopItem("color_crimson", ShopCategory.COLORS, "Factory Red", "Signature race team crimson", 0, 0xFFE53935.toInt(), 0xFFFFD54F.toInt()),
        ShopItem("color_sunburst", ShopCategory.COLORS, "Sunburst Gold", "Metallic racing yellow & gold", 300, 0xFFFBC02D.toInt(), 0xFF1E293B.toInt()),
        ShopItem("color_electric", ShopCategory.COLORS, "Electric Blue", "Deep cobalt & sky trim", 350, 0xFF1E88E5.toInt(), 0xFF93C5FD.toInt()),
        ShopItem("color_venom", ShopCategory.COLORS, "Venom Lime", "Hyper motocross green", 450, 0xFF43A047.toInt(), 0xFFD9F99D.toInt()),
        ShopItem("color_ultraviolet", ShopCategory.COLORS, "Ultraviolet", "Vibrant purple stunt finish", 550, 0xFF8E24AA.toInt(), 0xFFF0ABFC.toInt()),
        ShopItem("color_arctic", ShopCategory.COLORS, "Arctic Pearl", "Clean snow white & ice trim", 650, 0xFFF1F5F9.toInt(), 0xFF0284C7.toInt()),
        ShopItem("color_obsidian", ShopCategory.COLORS, "Stealth Matte", "Obsidian black with ruby stripe", 800, 0xFF1E293B.toInt(), 0xFFF43F5E.toInt()),
        ShopItem("color_magma", ShopCategory.COLORS, "Molten Orange", "Blazing orange & charcoal", 950, 0xFFFF5722.toInt(), 0xFFFDE047.toInt())
    )

    val skins: List<ShopItem> = listOf(
        ShopItem("skin_standard", ShopCategory.SKINS, "Clean Factory", "Crisp two-tone factory decals", 0, 0xFFFFFFFF.toInt(), 0xFF000000.toInt()),
        ShopItem("skin_checkered", ShopCategory.SKINS, "Grand Prix", "Checkered racing stripe livery", 600, 0xFFFFFFFF.toInt(), 0xFF111827.toInt()),
        ShopItem("skin_lightning", ShopCategory.SKINS, "Thunderbolt", "High-voltage bolt graphics", 900, 0xFF38BDF8.toInt(), 0xFFFACC15.toInt()),
        ShopItem("skin_flames", ShopCategory.SKINS, "Hot Rod Flame", "Blazing orange flame decal pack", 1200, 0xFFFB923C.toInt(), 0xFFEF4444.toInt()),
        ShopItem("skin_carbon_gold", ShopCategory.SKINS, "Apex Carbon", "Weave carbon & gold foil trim", 1800, 0xFF0F172A.toInt(), 0xFFFFB800.toInt())
    )

    val coinPackages: List<ShopItem> = listOf(
        ShopItem("coin_ad_free", ShopCategory.COINS, "Free Ad Bonus", "Watch a short video for +250 Coins", 0, 0xFF22C55E.toInt(), coinGrantAmount = 250),
        ShopItem("coin_pack_small", ShopCategory.COINS, "500 Coins", "Exchange 5 Gems for 500 Coins", 5, 0xFFFFB800.toInt(), coinGrantAmount = 500),
        ShopItem("coin_pack_med", ShopCategory.COINS, "1,500 Coins", "Exchange 12 Gems for 1,500 Coins", 12, 0xFFFF8C00.toInt(), coinGrantAmount = 1500),
        ShopItem("coin_pack_mega", ShopCategory.COINS, "5,000 Coins", "Exchange 35 Gems for 5,000 Coins", 35, 0xFF8B5CF6.toInt(), coinGrantAmount = 5000)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_ride", "First Ride", "Start your very first motorcycle mission", 1, 100, "flag"),
        AchievementDef("ach_first_victory", "First Victory", "Cross the finish line for the first time", 1, 150, "trophy"),
        AchievementDef("ach_5_levels", "Rising Rider", "Complete 5 unique levels", 5, 250, "star"),
        AchievementDef("ach_10_levels", "10 Levels", "Complete 10 unique levels", 10, 400, "star"),
        AchievementDef("ach_25_levels", "Trail Blazer", "Complete 25 unique levels", 25, 750, "crown"),
        AchievementDef("ach_50_levels", "50 Levels", "Complete 50 unique levels", 50, 1200, "crown"),
        AchievementDef("ach_75_levels", "Pro Racer", "Complete 75 unique levels", 75, 1800, "medal"),
        AchievementDef("ach_100_levels", "100 Levels", "Complete all 100 missions across 5 worlds", 100, 5000, "medal"),
        AchievementDef("ach_coin_100", "Coin Collector", "Collect 100 coins on the tracks", 100, 200, "coins"),
        AchievementDef("ach_coin_1000", "Treasure Hunter", "Collect 1,000 coins on the tracks", 1000, 600, "coins"),
        AchievementDef("ach_coin_5000", "Gold Tycoon", "Collect 5,000 coins on the tracks", 5000, 1500, "coins"),
        AchievementDef("ach_perfect_landing", "Perfect Landing", "Land smoothly after big air", 1, 150, "jump"),
        AchievementDef("ach_backflip_1", "Backflip Rookie", "Land your first clean backflip", 1, 150, "flip"),
        AchievementDef("ach_backflip_15", "Backflip Pro", "Land 15 clean backflips", 15, 500, "flip"),
        AchievementDef("ach_frontflip_10", "Frontflip Ace", "Land 10 clean frontflips", 10, 500, "flip"),
        AchievementDef("ach_wheelie_50", "Wheelie King", "Hold wheelies across 50 meters total", 50, 350, "bike"),
        AchievementDef("ach_no_crash_5", "Untouchable", "Win 5 races in a row without crashing", 5, 700, "shield"),
        AchievementDef("ach_stars_50", "Star Hunter", "Earn 50 total stars across worlds", 50, 600, "star"),
        AchievementDef("ach_stars_150", "Star Legend", "Earn 150 total stars across worlds", 150, 1500, "crown"),
        AchievementDef("ach_bikes_5", "Garage Fanatic", "Unlock 5 different motorcycles", 5, 800, "bike"),
        AchievementDef("ach_bikes_15", "Motorcycle Master", "Unlock all 15 motorcycles in the Garage", 15, 3500, "bike"),
        AchievementDef("ach_max_upgrade", "Tuned to Apex", "Max out all 4 upgrade tiers on any bike", 1, 1000, "wrench")
    )

    val dailyRewards: List<Pair<Int, Int>> = listOf(
        // Pair(Coins, Gems) for Days 1..7
        200 to 2,
        350 to 3,
        500 to 5,
        750 to 6,
        1000 to 8,
        1400 to 10,
        2500 to 20
    )

    fun bikeById(id: Int): BikeSpec = bikes.firstOrNull { it.id == id } ?: bikes.first()
}
