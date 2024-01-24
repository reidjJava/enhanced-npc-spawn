package me.reidj.npcspawner.entity

import me.reidj.me.reidj.npcspawner.app
import me.reidj.npcspawner.npcboost.NpcBoostLevel
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import noppes.npcs.EntityNPCInterface
import noppes.npcs.NBTTags
import noppes.npcs.NoppesUtilServer
import noppes.npcs.constants.EnumPacketType
import noppes.npcs.info.WikiController
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.v1_6_R3.entity.CraftLivingEntity
import org.bukkit.craftbukkit.v1_6_R3.entity.CraftPlayer
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import java.lang.reflect.InvocationTargetException

abstract class ModifiedEntity {

    protected fun getNPCFromEntity(entity: LivingEntity?): EntityNPCInterface? {
        try {
            val nmsEntity =
                CraftLivingEntity::class.java.getMethod("getHandle").invoke(entity)
            if (nmsEntity is EntityNPCInterface) {
                if (app.config.getStringList("npcWhitelist").contains(nmsEntity.display.name)) return null
                return nmsEntity
            }
        } catch (e: IllegalAccessException) {
            throw RuntimeException(e)
        } catch (e: NoSuchMethodException) {
            throw RuntimeException(e)
        } catch (e: InvocationTargetException) {
            throw RuntimeException(e)
        }
        return null
    }

    protected fun updateNPCAttributes(npc: EntityNPCInterface) {
        val randomValue = Math.random()
        val npcAppearanceChanceX8 = app.config.getDouble("npcAppearanceChanceX8")
        val npcAppearanceChanceX16 = app.config.getDouble("npcAppearanceChanceX16")
        if (randomValue < npcAppearanceChanceX8) {
            applyBoostAndDropChances(npc, NpcBoostLevel.X8)
        } else if (randomValue < npcAppearanceChanceX16) {
            applyBoostAndDropChances(npc, NpcBoostLevel.X16)
        } else {
            resetAttributes(npc)
        }
    }

    private fun applyBoostAndDropChances(npc: EntityNPCInterface, boostLevel: NpcBoostLevel) {
        applyBoostAttributes(npc, boostLevel)
        updateDropChances(npc, boostLevel)
    }

    private fun resetAttributes(npc: EntityNPCInterface) {
        val wikiBossClones = WikiController.getWikiClones() as List<NBTTagCompound>
        val wikiMobsClones = noppes.npcs.infomobs.mobs.WikiController.getWikiClones() as List<NBTTagCompound>

        val wikiClones = ArrayList(wikiBossClones)
        wikiClones.addAll(wikiMobsClones)

        wikiClones.stream()
            .filter { npcList -> npc.display.name == npcList.func_74779_i("Name") }
            .forEach { npcList ->
                npc.display.title = npcList.func_74779_i("Title")
                npc.stats.maxHealth = npcList.func_74762_e("MaxHealth")
                npc.stats.attackStrength = npcList.func_74762_e("AttackStrenght")
                npc.stats.healthRegeneration = npcList.func_74762_e("HealthRegenarion")
                npc.display.modelSize = npcList.func_74762_e("Size")
                npc.inventory.dropchance = NBTTags.getIntegerDoubleMap(npcList.func_74761_m("DropChance"))
            }

        wikiClones.clear()
    }

    private fun applyBoostAttributes(npc: EntityNPCInterface, boostLevel: NpcBoostLevel) {
        npc.display.title = "Чемпион " + boostLevel.getName()
        npc.stats.maxHealth += increaseByPercentageOfCurrent(npc.stats.maxHealth, boostLevel.maxHealth)
        npc.stats.attackStrength += increaseByPercentageOfCurrent(
            npc.stats.attackStrength,
            boostLevel.attackStrength
        )
        npc.stats.healthRegeneration += increaseByPercentageOfCurrent(
            npc.stats.healthRegeneration,
            boostLevel.healthRegeneration
        )
        npc.display.modelSize += 1
    }

    private fun updateDropChances(npc: EntityNPCInterface, boostLevel: NpcBoostLevel) {
        npc.inventory.items.values.stream()
            .map { itemStack: ItemStack -> itemStack.field_77994_a }
            .forEach { amount: Int ->
                npc.inventory.dropchance.entries
                    .filter { entry: Map.Entry<Int, Double> -> entry.value != 0.0 }
                    .forEach { entry: Map.Entry<Int, Double> ->
                        val increasedValue = entry.value + increaseByPercentageOfCurrent(
                            amount.toDouble(),
                            boostLevel.chanceDrop,
                            entry.value
                        )
                        npc.inventory.dropchance.replace(entry.key, increasedValue)
                    }
            }
    }

    protected fun updateNpc(npc: EntityNPCInterface) {
        Bukkit.getOnlinePlayers().forEach { player: Player? ->
            try {
                NoppesUtilServer.sendData(
                    CraftPlayer::class.java.getMethod(
                        "getHandle",
                        *arrayOfNulls(0)
                    ).invoke(player) as EntityPlayer,
                    EnumPacketType.UpdateNpc,
                    npc.copy()
                )
            } catch (ex: IllegalAccessException) {
                throw RuntimeException(ex)
            } catch (ex: NoSuchMethodException) {
                throw RuntimeException(ex)
            } catch (ex: InvocationTargetException) {
                throw RuntimeException(ex)
            }
        }
    }

    private fun increaseByPercentageOfCurrent(value: Int, percentage: Int) =
        value + (percentage * value) / 100


    private fun increaseByPercentageOfCurrent(amount: Double, percentage: Int, chance: Double) =
        amount + (percentage * chance) / 100.0

}