package com.example.data

data class TftUnit(
    val name: String,
    val cost: Int, // 1 to 5
    val traits: List<String>,
    val abilityName: String = "",
    val abilityDescription: String = "",
    val recommendedItems: List<String> = emptyList()
)

data class TftItem(
    val name: String,
    val description: String,
    val components: List<String> = emptyList(),
    val stats: String = "",
    val avgPlacement: Float = 4.35f,
    val pickRate: Float = 12.4f
)

data class TftAugment(
    val name: String,
    val tier: String, // "Silver", "Gold", "Prismatic"
    val description: String,
    val avgPlacement: Float,
    val pickRate: Float,
    val top4Rate: Float
)

data class TftUnitWithItems(
    val unitName: String,
    val cost: Int,
    val items: List<String> = emptyList(),
    val isCarry: Boolean = false,
    val isTank: Boolean = false
)

data class TftTraitItem(
    val traitName: String,
    val level: Int,
    val isActiveColor: Boolean = true
)

data class HexPos(
    val row: Int, // 0..3 (4 rows)
    val col: Int, // 0..6 (7 columns of hexes)
    val unitName: String,
    val role: String // "Carry" or "Tank"
)

data class TftComp(
    val id: String,
    val name: String,
    val tier: String, // "S", "A", "B"
    val avgPlacement: Float,
    val winRate: Float,
    val playRate: Float,
    val keyChampions: List<TftUnitWithItems>,
    val activeTraits: List<TftTraitItem>,
    val playstyle: String,
    val earlyGameAdvice: String,
    val hexPositions: List<HexPos>
)

object TftDatabase {

    val allUnits = listOf(
        TftUnit("Jinx", 5, listOf("Rebel", "Ambusher"), "Super Rocket Raid", "Fires massive rocket barrages dealing physical damage across the arena, shredding armor.", listOf("Infinity Edge", "Guinsoo's Rageblade", "Deathblade")),
        TftUnit("Sevika", 5, listOf("Chem-Baron", "High Roller"), "Slots of Doom", "Spins her cybernetic arm for random powerups: flamethrower, slash, or jackpot coin drops.", listOf("Bloodthirster", "Titan's Resolve", "Sterak's Gage")),
        TftUnit("Caitlyn", 5, listOf("Enforcer", "Sniper"), "Ace in the Hole", "Locks onto the furthest enemies, firing sniper rounds that pierce through other units.", listOf("Deathblade", "Spear of Shojin", "Infinity Edge")),
        TftUnit("Ambessa", 4, listOf("Conqueror", "Emissary"), "Relentless Assault", "Dashes around her target, swinging her dual blades to bleed targets, gaining attack speed.", listOf("Bloodthirster", "Titan's Resolve", "Sterak's Gage")),
        TftUnit("Silco", 4, listOf("Chem-Baron", "Dominator"), "Shimmer Surge", "Injects the nearest allies with Shimmer, granting extreme attack speed and healing.", listOf("Spear of Shojin", "Morellonomicon", "Rabadon's Deathcap")),
        TftUnit("Ekko", 4, listOf("Firelight", "Scrap", "Ambusher"), "Chronobreak", "Dashes into the center of combat, creating a bubble that stuns and shields him.", listOf("Jeweled Gauntlet", "Spear of Shojin", "Rabadon's Deathcap")),
        TftUnit("Vi", 4, listOf("Family", "Enforcer", "Pit Fighter"), "Denting Blows", "Smashes the ground, launching enemies into the air, shredding armor and dealing physical damage.", listOf("Bloodthirster", "Titan's Resolve", "Gargoyle Stoneplate")),
        TftUnit("Heimerdinger", 3, listOf("Academy", "Visionary"), "Micro-Rocket Barrage", "Fires high-tech homing rockets that burn and reduce healing on targets hit.", listOf("Blue Buff", "Jeweled Gauntlet", "Rabadon's Deathcap")),
        TftUnit("Illaoi", 4, listOf("Sentinel"), "Tented Slam", "Slams tentacles down, healing herself and dealing magic damage to nearby units.", listOf("Gargoyle Stoneplate", "Warmog's Armor", "Redemption")),
        TftUnit("Blitzcrank", 3, listOf("Automata", "Sentinel"), "Static Barrier", "Surges a shield that absorbs damage and shockwaves nearby blockers.", listOf("Warmog's Armor", "Bramble Vest", "Dragon's Claw")),
        TftUnit("Powder", 1, listOf("Family", "Ambusher"), "Toy Grenade Smash", "Throws bouncy bombs dealing area damage and slowing enemy attack speed.", listOf("Spear of Shojin", "Jeweled Gauntlet", "Statikk Shiv")),
        TftUnit("Vander", 2, listOf("Family", "Sentinel"), "Iron Fists", "Shields himself and slams target, gaining armor and magic resist temporarily.", listOf("Warmog's Armor", "Sunfire Cape", "Stoneplate")),
        TftUnit("Mel", 5, listOf("Academy", "Mage"), "Gilded Beam", "Channels a golden light ray dealing devastating magic damage over 3 seconds.", listOf("Spear of Shojin", "Rabadon's", "Jeweled Gauntlet")),
        TftUnit("Garen", 4, listOf("Emissary", "Sentinel"), "Judgment", "Spins his sword frantically, slashing armor, shielding himself, and gaining size.", listOf("Warmog's Armor", "Dragon's Claw", "Bramble Vest"))
    )

    val allItems = listOf(
        TftItem("Infinity Edge", "Grants +35% Attack Damage and +15% Critical Strike Chance. Physical damage can critically strike.", listOf("B.F. Sword", "Sparring Gloves"), "+35% AD, +15% Crit", 4.22f, 18.5f),
        TftItem("Spear of Shojin", "Every 3rd attack grants 20 bonus Mana.", listOf("B.F. Sword", "Tear of the Goddess"), "+15 AP, +15 Mana", 4.31f, 22.4f),
        TftItem("Rabadon's Deathcap", "Grants 50 bonus Ability Power and 20% bonus damage.", listOf("Needlessly Large Rod", "Needlessly Large Rod"), "+50 AP, +20% Bonus Dmg", 4.28f, 15.1f),
        TftItem("Bloodthirster", "Grants 20% Omnivamp. Once per combat, gain a 25% max health shield for 5 seconds.", listOf("B.F. Sword", "Negatron Cloak"), "+20% Omnivamp, Shield", 4.18f, 19.8f),
        TftItem("Titan's Resolve", "Gains 2% AD and 2 AP when attacking or taking damage, stacking up to 25 times. At max stacks, gain 20 Armor and MR.", listOf("Recurve Bow", "Chain Vest"), "Hybrid Defensive Carry", 4.33f, 16.7f),
        TftItem("Guinsoo's Rageblade", "Attacks grant +5% stacking Attack Speed for the rest of combat.", listOf("Recurve Bow", "Needlessly Large Rod"), "Infinite Attack Speed", 4.25f, 25.8f),
        TftItem("Jeweled Gauntlet", "Grants +15% Critical Strike Chance and 30 Ability Power. Magic damage can critically strike.", listOf("Needlessly Large Rod", "Sparring Gloves"), "+30 AP, Magic Crit", 4.30f, 14.3f),
        TftItem("Warmog's Armor", "Grants 600 bonus Health.", listOf("Giant's Belt", "Giant's Belt"), "+600 HP", 4.26f, 21.3f),
        TftItem("Gargoyle Stoneplate", "Grants 30 Armor and MR. Gain +100 Health and 10 Armor/MR for each enemy targeting the holder.", listOf("Chain Vest", "Negatron Cloak"), "Solo Tanking Frontline", 4.24f, 17.5f),
        TftItem("Sunfire Cape", "Every 2 seconds, burn an enemy within 2 hexes for 10% max health as true damage and reduce their healing by 33%.", listOf("Giant's Belt", "Chain Vest"), "+150 HP, Anti-heal Burn", 4.34f, 14.1f),
        TftItem("Blue Buff", "Max Mana reduced by 10. After getting a takedown, gain 20 Mana and 10% damage.", listOf("Tear of the Goddess", "Tear of the Goddess"), "+20 Mana, -10 Max Mana", 4.21f, 13.9f),
        TftItem("Bramble Vest", "Grants 75 Armor. Negates critical strike bonus damage.", listOf("Chain Vest", "Chain Vest"), "Anti-Crit Physical Tank", 4.41f, 11.2f)
    )

    val allAugments = listOf(
        TftAugment("Noble Sacrifice", "Prismatic", "When your first ally dies each combat, grant remaining allies 25% of their stats and a 300 HP shield.", 4.10f, 6.5f, 58.2f),
        TftAugment("Little Buddies", "Gold", "Your 4-cost and 5-cost champions gain 75 Health and 10% Attack Speed for every 1-cost and 2-cost champion on your board.", 4.18f, 12.3f, 54.8f),
        TftAugment("Support Cache", "Gold", "Choose 1 of 4 random Support items (e.g., Aegis of the Legion, Zephyr).", 4.25f, 18.2f, 52.1f),
        TftAugment("Chem-Tech Overdrive", "Prismatic", "Chem-Barons chemical surges trigger 50% faster and grant 15% extra healing.", 4.02f, 4.2f, 61.3f),
        TftAugment("Heroic Presence", "Gold", "Sentinel units taunt adjacent enemies every 6 seconds and reflect 50% of incoming physical damage.", 4.29f, 9.8f, 51.5f),
        TftAugment("Calculated Loss", "Silver", "Losing your combat grants 2 gold and a free shop refresh next turn.", 4.38f, 15.1f, 48.9f),
        TftAugment("Slayer's Crest", "Gold", "Gain a Slayer Emblem and a Powder.", 4.22f, 8.4f, 53.6f),
        TftAugment("Hyper Roll", "Silver", "If you have less than 10 gold at the end of a round, gain 3 gold.", 4.42f, 20.1f, 45.2f)
    )

    val allComps = listOf(
        TftComp(
            id = "chem_baron_rush",
            name = "Chem-Baron Sevika Carry",
            tier = "S",
            avgPlacement = 3.97f,
            winRate = 18.5f,
            playRate = 8.4f,
            keyChampions = listOf(
                TftUnitWithItems("Sevika", 5, listOf("Bloodthirster", "Titan's Resolve", "Sterak's Gage"), isCarry = true),
                TftUnitWithItems("Silco", 4, listOf("Spear of Shojin", "Rabadon's Deathcap", "Morellonomicon"), isCarry = true),
                TftUnitWithItems("Vander", 2, listOf("Warmog's Armor", "Gargoyle Stoneplate", "Sunfire Cape"), isTank = true),
                TftUnitWithItems("Powder", 1, emptyList()),
                TftUnitWithItems("Jinx", 5, emptyList())
            ),
            activeTraits = listOf(
                TftTraitItem("Chem-Baron", 5),
                TftTraitItem("Family", 3),
                TftTraitItem("Pit Fighter", 2),
                TftTraitItem("Sentinel", 2)
            ),
            playstyle = "Fast 8 / Fast 9 Rush",
            earlyGameAdvice = "Play Powder and Vander early. Lose-streak early under Chem-Baron interest threshold to accumulate Shimmer tokens, then cash out at 50+ stacks for radiant items and key 5-cost headshots.",
            hexPositions = listOf(
                HexPos(3, 1, "Vander", "Tank"),
                HexPos(3, 3, "Sevika", "Carry"),
                HexPos(0, 0, "Silco", "Support"),
                HexPos(0, 6, "Jinx", "Carry")
            )
        ),
        TftComp(
            id = "enforcer_sniper",
            name = "Enforcer Caitlyn Snipe",
            tier = "S",
            avgPlacement = 4.12f,
            winRate = 14.2f,
            playRate = 6.2f,
            keyChampions = listOf(
                TftUnitWithItems("Caitlyn", 5, listOf("Deathblade", "Spear of Shojin", "Infinity Edge"), isCarry = true),
                TftUnitWithItems("Vi", 4, listOf("Warmog's Armor", "Bramble Vest", "Dragon's Claw"), isTank = true),
                TftUnitWithItems("Ambessa", 4, listOf("Bloodthirster", "Titan's Resolve"), isCarry = true),
                TftUnitWithItems("Garen", 4, emptyList())
            ),
            activeTraits = listOf(
                TftTraitItem("Enforcer", 4),
                TftTraitItem("Sniper", 2),
                TftTraitItem("Sentinel", 2),
                TftTraitItem("Emissary", 1)
            ),
            playstyle = "Standard Level 8",
            earlyGameAdvice = "Item hold Caitlyn AD items on 2-star Powder or Chem-Baron physical units. Level up efficiently to level 8 with 50+ gold, then roll heavily for Caitlyn, Vi, and Ambessa to stabilize.",
            hexPositions = listOf(
                HexPos(3, 3, "Vi", "Tank"),
                HexPos(3, 2, "Garen", "Tank"),
                HexPos(3, 4, "Ambessa", "Carry"),
                HexPos(0, 0, "Caitlyn", "Carry")
            )
        ),
        TftComp(
            id = "rebel_jinx_reroll",
            name = "Rebel Jinx Reroll",
            tier = "A",
            avgPlacement = 4.27f,
            winRate = 12.1f,
            playRate = 5.9f,
            keyChampions = listOf(
                TftUnitWithItems("Jinx", 5, listOf("Infinity Edge", "Guinsoo's Rageblade", "Last Whisper"), isCarry = true),
                TftUnitWithItems("Powder", 1, listOf("Spear of Shojin", "Jeweled Gauntlet"), isCarry = true),
                TftUnitWithItems("Blitzcrank", 3, listOf("Warmog's Armor", "Bramble Vest", "Stoneplate"), isTank = true)
            ),
            activeTraits = listOf(
                TftTraitItem("Rebel", 6),
                TftTraitItem("Family", 2),
                TftTraitItem("Automata", 2),
                TftTraitItem("Sentinel", 2)
            ),
            playstyle = "Slow Roll at Level 5/6",
            earlyGameAdvice = "Gather copies of Powder. Stay at Level 5 and slow roll above 50 gold to 3-star Powder. Save all physical AD components for late game Jinx carrying Rebel buffs.",
            hexPositions = listOf(
                HexPos(3, 3, "Blitzcrank", "Tank"),
                HexPos(0, 2, "Powder", "Carry"),
                HexPos(0, 4, "Jinx", "Carry")
            )
        ),
        TftComp(
            id = "academy_heimer",
            name = "Academy Visionary Heimer",
            tier = "A",
            avgPlacement = 4.31f,
            winRate = 11.8f,
            playRate = 4.8f,
            keyChampions = listOf(
                TftUnitWithItems("Heimerdinger", 3, listOf("Blue Buff", "Jeweled Gauntlet", "Rabadon's Deathcap"), isCarry = true),
                TftUnitWithItems("Mel", 5, listOf("Spear of Shojin", "Rabadon's Deathcap"), isCarry = true),
                TftUnitWithItems("Illaoi", 4, listOf("Warmog's Armor", "Stoneplate"), isTank = true)
            ),
            activeTraits = listOf(
                TftTraitItem("Academy", 4),
                TftTraitItem("Visionary", 4),
                TftTraitItem("Sentinel", 2)
            ),
            playstyle = "Level 7 slow roll",
            earlyGameAdvice = "Hold onto Blue Buff components early. Support your board with sentinels and scholars. Slow roll at Level 7 to hit Heimerdinger 3-star, then level up to look for Mel 5-cost.",
            hexPositions = listOf(
                HexPos(3, 3, "Illaoi", "Tank"),
                HexPos(0, 3, "Heimerdinger", "Carry"),
                HexPos(0, 4, "Mel", "Carry")
            )
        )
    )

    // Formulates simulated player profiles with match history data
    fun getSimulatedPlayer(username: String, tagline: String): PlayerResult {
        val normalizedTag = tagline.uppercase()
        val tier = when (username.lowercase()) {
            "doublelift", "faker" -> "Challenger"
            "metaspencer", "spencer" -> "Challenger"
            "kda_fan", "bunnyy" -> "Diamond I"
            else -> "Platinum II"
        }
        val lp = when (tier) {
            "Challenger" -> 890
            "Diamond I" -> 75
            else -> 42
        }
        val rankNum = when (tier) {
            "Challenger" -> "#33 Top 0.01%"
            "Diamond I" -> "Top 2.5%"
            else -> "Top 12.8%"
        }

        val matches = listOf(
            PlayerMatch(
                placement = 1,
                lobbySize = 8,
                compName = "Chem-Baron Sevika Carry",
                gameMode = "Ranked TFT",
                duration = "36m 12s",
                lpChange = 42,
                itemsSimulated = listOf("Bloodthirster", "Titan's Resolve", "Morellonomicon"),
                unitsPlayed = listOf("Sevika (2⭐)", "Silco (2⭐)", "Vander (3⭐)", "Jinx (1⭐)", "Powder (2⭐)")
            ),
            PlayerMatch(
                placement = 4,
                lobbySize = 8,
                compName = "Enforcer Caitlyn Snipe",
                gameMode = "Ranked TFT",
                duration = "32m 45s",
                lpChange = 10,
                itemsSimulated = listOf("Deathblade", "Gargoyle Stoneplate"),
                unitsPlayed = listOf("Caitlyn (2⭐)", "Vi (2⭐)", "Ambessa (1⭐)", "Garen (2⭐)")
            ),
            PlayerMatch(
                placement = 8,
                lobbySize = 8,
                compName = "Academy Visionary Heimer",
                gameMode = "Ranked TFT",
                duration = "24m 10s",
                lpChange = -36,
                itemsSimulated = listOf("Blue Buff", "Warmog's Armor"),
                unitsPlayed = listOf("Heimerdinger (2⭐)", "Illaoi (1⭐)", "Vander (2⭐)")
            ),
            PlayerMatch(
                placement = 2,
                lobbySize = 8,
                compName = "Rebel Jinx Reroll",
                gameMode = "Ranked TFT",
                duration = "34m 55s",
                lpChange = 28,
                itemsSimulated = listOf("Infinity Edge", "Guinsoo's Rageblade"),
                unitsPlayed = listOf("Jinx (2⭐)", "Powder (3⭐)", "Blitzcrank (3⭐)")
            )
        )

        return PlayerResult(
            username = username,
            tagline = normalizedTag,
            tier = tier,
            lp = lp,
            rankNum = rankNum,
            winRate = 18.5f,
            top4Rate = 56.4f,
            avgPlacement = 4.15f,
            matches = matches
        )
    }
}

data class PlayerMatch(
    val placement: Int,
    val lobbySize: Int,
    val compName: String,
    val gameMode: String,
    val duration: String,
    val lpChange: Int,
    val itemsSimulated: List<String>,
    val unitsPlayed: List<String>
)

data class PlayerResult(
    val username: String,
    val tagline: String,
    val tier: String,
    val lp: Int,
    val rankNum: String,
    val winRate: Float,
    val top4Rate: Float,
    val avgPlacement: Float,
    val matches: List<PlayerMatch>
)
