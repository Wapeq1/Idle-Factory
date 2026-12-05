package com.example.idlefactory.game

enum class Branch(val title: String) {
    CAPITAL("Capital"),
    DISCOUNT("Discount"),
    CLICK("Click"),
    OFFLINE("Offline"),
    LUCK("Luck"),
    SILLY("Silly"),
    RISK("Risk")
}

/** Within a branch, each skill requires the one declared before it. */
enum class Skill(
    val branch: Branch,
    val title: String,
    val shortEffect: String,
    val description: String,
    val cost: Long
) {
    SEED_1(Branch.CAPITAL, "Seed Money", "$100", "Start each run with 100 $.", 1),
    SEED_2(Branch.CAPITAL, "Investors", "$1K", "Start each run with 1,000 $.", 3),
    SEED_3(Branch.CAPITAL, "Fortune", "$1M", "Start each run with 1,000,000 $.", 25),
    STARTER_KIT(Branch.CAPITAL, "Starter Kit", "10 🔧", "Start each run with 10 free Machines.", 50),
    STARTER_CREW(Branch.CAPITAL, "Starter Crew", "5 🤖", "Start each run with 5 free Robots.", 150),

    DISCOUNT_1(Branch.DISCOUNT, "Bulk Orders", "-10%", "Buildings cost 10% less.", 3),
    DISCOUNT_2(Branch.DISCOUNT, "Supply Chain", "-25%", "Buildings cost 25% less.", 10),
    DISCOUNT_3(Branch.DISCOUNT, "Monopoly", "-50%", "Buildings cost 50% less.", 40),
    BLACK_FRIDAY(Branch.DISCOUNT, "Black Friday", "-25% ⬆", "Upgrades cost 25% less.", 120),
    CLEARANCE(Branch.DISCOUNT, "Clearance Sale", "-60%", "Buildings cost 60% less.", 300),

    CLICK_1(Branch.CLICK, "Strong Hands", "x2", "Clicks earn 2 times more.", 1),
    CLICK_2(Branch.CLICK, "Power Press", "x5", "Clicks earn 5 times more.", 6),
    CLICK_3(Branch.CLICK, "Golden Touch", "x15", "Clicks earn 15 times more.", 20),
    JACKPOT(Branch.CLICK, "Jackpot", "🎰", "Each click has a 2% chance to pay 50 times more.", 77),
    ESPRESSO(Branch.CLICK, "Triple Espresso", "x40", "Clicks earn 40 times more. Sleep is optional.", 250),

    OFFLINE_1(Branch.OFFLINE, "Night Shift", "12h", "Offline earnings last up to 12 hours.", 2),
    OFFLINE_2(Branch.OFFLINE, "Day Off", "24h", "Offline earnings last up to 24 hours.", 5),
    OFFLINE_3(Branch.OFFLINE, "Autopilot", "72h", "Offline earnings last up to 72 hours.", 15),
    OFFLINE_4(Branch.OFFLINE, "Long Vacation", "7d", "Offline earnings last up to 7 days.", 60),

    GOLDEN_GEAR(Branch.LUCK, "Golden Gear", "⚙✨",
        "A Golden Gear sometimes appears. Tap it for a cash prize or a x7 Frenzy.", 7),
    HEAVENLY_LUCK(Branch.LUCK, "Heavenly Luck", "🍀", "Golden Gears appear twice as often.", 77),
    LASTING_FORTUNE(Branch.LUCK, "Lasting Fortune", "⏳", "Frenzies last twice as long.", 177),
    MIDAS(Branch.LUCK, "Midas Gear", "x20", "Frenzies multiply earnings by 20 instead of 7.", 400),

    RUBBER_DUCK(Branch.SILLY, "Rubber Duck", "🦆", "A duck supervises the factory. +13% production.", 13),
    OLD_RELIABLE(Branch.SILLY, "Old Reliable", "🔧x20", "You kicked the Machines. They produce x20.", 42),
    ROBOT_DISCO(Branch.SILLY, "Robot Disco", "🕺x7", "Dancing Robots produce x7.", 111),
    FACTORY_CATS(Branch.SILLY, "Factory Cats", "🐈", "+2% production for each rebirth you have done.", 222),
    PIZZA_FRIDAY(Branch.SILLY, "Pizza Friday", "🍕x2", "Every day is Friday. Production is doubled.", 404),

    GLASS_VEIL(Branch.RISK, "Glass Veil", "🔮x3",
        "x3 production, but the veil breaks if you press Produce. Restored at each rebirth.", 99),
    TOUGH_VEIL(Branch.RISK, "Tempered Glass", "🛡", "The veil survives 9 clicks out of 10.", 333),
    SINGULARITY(Branch.RISK, "The Singularity", "🌀x5", "Reality bends. x5 production.", 999);

    val parent: Skill?
        get() = entries.getOrNull(ordinal - 1)?.takeIf { it.branch == branch }
}
