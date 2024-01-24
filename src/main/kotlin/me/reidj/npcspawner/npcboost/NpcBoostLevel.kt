package me.reidj.npcspawner.npcboost

enum class NpcBoostLevel(
    val maxHealth: Int,
    val attackStrength: Int,
    val healthRegeneration: Int,
    val chanceDrop: Int
) {
   X8(8, 4, 3, 8),
   X16(16,8,6, 16),
   ;

    fun getName() = name.lowercase()
}