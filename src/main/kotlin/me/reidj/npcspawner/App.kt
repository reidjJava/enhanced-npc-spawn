package me.reidj.me.reidj.npcspawner

import me.reidj.hikari.HikariAPI
import me.reidj.hikari.config.MessageConfigurationManager
import me.reidj.hikari.plugin
import me.reidj.npcspawner.command.ReloadConfigCommand
import me.reidj.npcspawner.listener.EntityDeathHandler
import me.reidj.npcspawner.listener.EntityRespawnHandler
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

lateinit var app: App

class App : JavaPlugin() {

    override fun onEnable() {
        app = this
        plugin = this

        createConfig()

        MessageConfigurationManager.message("messages")

        try {
            Class.forName("com.github.dreamsmoke.cauldron.event.EntityRespawnEvent")
            HikariAPI.events(EntityRespawnHandler())
        } catch (ignored: ClassNotFoundException) {
            HikariAPI.events(EntityDeathHandler())
        }

        ReloadConfigCommand()

        Bukkit.getLogger().log(
            Level.INFO,
            """
                        ###############################################################
                        # EnhancedNPCSpawner made by HikariLab,                       #
                        #          - https://vk.com/hikarilab                         #
                        #                                                             #
                        # Bukkit version 1.6.4                                        #
                        #                                                             #
                        # Version 1.0.0                                               #
                        ###############################################################
                        """.trimIndent()
        )
    }

    private fun createConfig() {
        config.options().copyDefaults(true)
        saveDefaultConfig()
    }
}