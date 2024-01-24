package me.reidj.npcspawner.listener

import com.github.dreamsmoke.cauldron.event.EntityRespawnEvent
import me.reidj.npcspawner.entity.ModifiedEntity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

class EntityRespawnHandler : ModifiedEntity(), Listener {

    @EventHandler
    fun EntityRespawnEvent.handle() {
        if (entity is LivingEntity) {
            handleEntityRespawn(entity as LivingEntity)
        }
    }

    private fun handleEntityRespawn(entity: LivingEntity) {
        val npc = getNPCFromEntity(entity) ?: return

        updateNPCAttributes(npc)
        updateNpc(npc)
    }
}