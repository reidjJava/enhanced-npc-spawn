package me.reidj.npcspawner.listener

import me.reidj.hikari.scheduler.TaskScheduler.postpone
import me.reidj.npcspawner.entity.ModifiedEntity
import noppes.npcs.EntityNPCInterface
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent

class EntityDeathHandler : ModifiedEntity(), Listener {

    @EventHandler
    fun EntityDeathEvent.handle() {
        val npc = getNPCFromEntity(entity) ?: return

        postpone((npc.stats.respawnTime + 2) * 20L, Runnable { handleEntityRespawn(npc) })
    }

    private fun handleEntityRespawn(npc: EntityNPCInterface) {
        updateNPCAttributes(npc)
        updateNpc(npc)
    }
}