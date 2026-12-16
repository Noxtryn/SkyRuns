package com.odtheking.dungeonmod

import com.odtheking.dungeonmod.clickgui.ClickGUI
import com.odtheking.dungeonmod.clickgui.ui.Panel
import com.odtheking.dungeonmod.commands.*
import com.odtheking.dungeonmod.events.EventDispatcher
import com.odtheking.dungeonmod.events.core.EventBus
import com.odtheking.dungeonmod.features.Category
import com.odtheking.dungeonmod.features.ModuleManager
import com.odtheking.dungeonmod.features.impl.dungeon.map.DungeonScan
import com.odtheking.dungeonmod.features.impl.render.ClickGUIModule

import com.odtheking.dungeonmod.utils.IrisCompatability
import com.odtheking.dungeonmod.utils.ServerUtils
import com.odtheking.dungeonmod.utils.handlers.TickTasks
import com.odtheking.dungeonmod.utils.render.ItemStateRenderer
import com.odtheking.dungeonmod.utils.render.NoDepthFeatureRenderer
import com.odtheking.dungeonmod.utils.skyblock.*
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonListener
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonUtils
import com.odtheking.dungeonmod.utils.skyblock.dungeon.terminals.TerminalUtils
import com.odtheking.dungeonmod.utils.ui.widget.CustomGUIImpl
import kotlinx.coroutines.*
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.rendering.v1.FeatureRendererRegistry
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.Version
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.io.File
import kotlin.coroutines.EmptyCoroutineContext

object DungeonCore : ClientModInitializer {

    val logger: Logger = LogManager.getLogger("Skyruns")

    @JvmStatic
    val mc: Minecraft = Minecraft.getInstance()

    val scope = CoroutineScope(SupervisorJob() + EmptyCoroutineContext)
    val ioDispatcher: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)

    val configFile: File = File(mc.gameDirectory, "config/skyruns/modules/").also { dir ->
        scope.launch(ioDispatcher) {
            try {
                require(!dir.isFile) { "Module config path is a file" }
                if (!dir.exists()) dir.mkdirs()
            } catch (e: Exception) {
                logger.error("Error initializing module config", e)
            }
        }
    }

    const val MOD_ID = "skyruns"

    val version: Version by lazy { FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().metadata.version }

    val clickGUI: ClickGUI by lazy {
        ClickGUI(Category.categories.values.mapNotNull { category ->
            val modules = ModuleManager.dungeonmodConfig.modules.values.filter { it.category == category }.ifEmpty { return@mapNotNull null }
            val data = ClickGUIModule.panelSetting.getOrPut(category.name) { ClickGUIModule.PanelData(category.x, category.y) }
            Panel(category, modules, data)
        })
    }

    override fun onInitializeClient() {
        FeatureRendererRegistry.register(NoDepthFeatureRenderer.TYPE) { NoDepthFeatureRenderer() }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            arrayOf(
                mainCommand, waypointCommand,
                soopyCommand, termSimCommand,
                dungeonWaypointsCommand, cataCommand
            ).forEach { commodore -> commodore.register(dispatcher) }
        }

        listOf(
            this, LocationUtils, TickTasks, KuudraUtils,
            ActionBarListener, ServerUtils, EventDispatcher,
            DungeonListener, PartyUtils, TerminalUtils,
            DungeonUtils, SplitsManager, DungeonScan,
            IrisCompatability,
            ModuleManager, CustomGUIImpl,
        ).forEach { EventBus.subscribe(it) }

        PictureInPictureRendererRegistry.register { ItemStateRenderer() }
    }
}
