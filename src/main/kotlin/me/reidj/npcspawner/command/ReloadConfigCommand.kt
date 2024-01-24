package me.reidj.npcspawner.command

import me.reidj.hikari.HikariAPI
import me.reidj.hikari.command.CommandExecutor
import me.reidj.hikari.command.CommandManager
import me.reidj.me.reidj.npcspawner.app
import org.bukkit.entity.Player

class ReloadConfigCommand {

    init {
        CommandManager.regCommand(object : CommandExecutor {
            override fun execute(player: Player, vararg args: String): String {
                if (!player.isOp) return HikariAPI.error("Недостаточно прав!")

                app.reloadConfig()

                return HikariAPI.fine("Конфигурация успешно перезагружена!")
            }
        }, "dynamicitemreload", "dir")
    }
}