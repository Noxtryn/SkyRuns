package com.odtheking.dungeonmod.features

import com.mojang.blaze3d.platform.InputConstants
import com.odtheking.dungeonmod.DungeonCore
import com.odtheking.dungeonmod.clickgui.settings.AlwaysActive
import com.odtheking.dungeonmod.clickgui.settings.DevModule
import com.odtheking.dungeonmod.clickgui.settings.Setting
import com.odtheking.dungeonmod.clickgui.settings.impl.HUDSetting
import com.odtheking.dungeonmod.clickgui.settings.impl.HudElement
import com.odtheking.dungeonmod.config.ModuleConfig
import com.odtheking.dungeonmod.events.core.EventBus
import com.odtheking.dungeonmod.features.impl.render.ClickGUIModule
import com.odtheking.dungeonmod.utils.Color
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.modMessage
import com.odtheking.dungeonmod.utils.render.text
import com.odtheking.dungeonmod.utils.render.textDim
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.reflect.full.hasAnnotation

/**
 * Class that represents a module. And handles all the settings.
 * @author Aton
 */
abstract class Module(
    val name: String,
    val key: Int? = InputConstants.UNKNOWN.value,
    category: Category? = null,
    @Transient var description: String,
    toggled: Boolean = false,
) {

    /**
     * Map containing all settings for the module,
     * where the key is the name of the setting.
     *
     * Since the map is a [LinkedHashMap], order is preserved.
     */
    val settings: LinkedHashMap<String, Setting<*>> = linkedMapOf()

    /**
     * Category for this module.
     */
    @Transient
    val category: Category = category ?: getCategoryFromPackage(this::class.java)

    /**
     * Flag for if the module is enabled/disabled.
     *
     * When true, it is registered to the [EventBus].
     * When false, it is unregistered, unless the module has the [AlwaysActive] annotation.
     */
    var enabled: Boolean = toggled
        private set

    @Transient
    var config: ModuleConfig? = null

    protected inline val mc get() = DungeonCore.mc

    /**
     * Indicates if the module has the annotation [AlwaysActive],
     * which keeps the module registered to the eventbus, even if disabled
     */
    @Transient
    val alwaysActive = this::class.hasAnnotation<AlwaysActive>()

    @Transient
    val isDevModule = this::class.hasAnnotation<DevModule>()

    init {
        if (alwaysActive) {
            @Suppress("LeakingThis")
            EventBus.subscribe(this)
        }
    }

    /**
     * Invoked when module is enabled.
     *
     * It is recommended to call super so it can properly subscribe to the eventbus
     */
    open fun onEnable() {
        if (!alwaysActive) EventBus.subscribe(this)
    }

    /**
     * Invoked when module is disabled.
     *
     * It is recommended to call super so it can properly subscribe to the eventbus
     */
    open fun onDisable() {
        if (!alwaysActive) EventBus.unsubscribe(this)
    }

    /**
     * Invoked when the main keybind is pressed.
     *
     * By default, it toggles the module.
     */
    open fun onKeybind() {
        toggle()
        config?.save()
        if (ClickGUIModule.enableNotification) modMessage("$name ${if (enabled) "§aenabled" else "§cdisabled"}.")
    }

    /**
     * Toggles the module and invokes [onEnable]/[onDisable].
     */
    fun toggle() {
        if (!enabled && dev.skyruns.settings.ModulePages.delegated(javaClass.simpleName)) return
        enabled = !enabled
        if (enabled) onEnable()
        else onDisable()
    }

    /**
     * Registers a [Setting] to this module and returns itself.
     */
    fun <K : Setting<*>> registerSetting(setting: K): K {
        settings[setting.name] = setting
        return setting
    }

    operator fun <K : Setting<*>> K.unaryPlus(): K = registerSetting(this)

    @Suppress("FunctionName")
    fun HUD(
        name: String,
        desc: String,
        toggleable: Boolean = true,
        x: Float = HudElement.DEFAULT_POS,
        y: Float = HudElement.DEFAULT_POS,
        scale: Float = 1f,
        example: GuiGraphicsExtractor.() -> Pair<Int, Int>,
        render: GuiGraphicsExtractor.() -> Unit,
    ): HUDSetting {
        return HUDSetting(name, HudElement(x, y, scale, !toggleable), toggleable, desc, this, example, render)
    }

    @Suppress("FunctionName")
    fun TextHUD(
        name: String,
        desc: String,
        toggleable: Boolean = true,
        color: Color = Colors.WHITE,
        example: () -> String,
        line: () -> String?,
    ): HUDSetting = HUD(name, desc, toggleable, example = { textDim(example(), 0, 0, color) }) {
        line()?.let { text(it, 0, 0, color) }
    }

    private companion object {
        private fun getCategoryFromPackage(clazz: Class<out Module>): Category {
            val packageName = clazz.packageName.substringAfter(".features.impl.").substringBefore('.')
            return when {
                packageName == "dungeon" -> Category.DUNGEON
                packageName == "boss" -> Category.BOSS
                packageName == "nether" -> Category.NETHER
                packageName == "render" -> Category.RENDER
                packageName == "skyblock" -> Category.SKYBLOCK
                else -> throw IllegalStateException(
                    "Module ${clazz.name} failed to get category from the package it is in." +
                            "Either manually assign a category," +
                            " or put it under any valid package (dungeon, boss, nether, render, skyblock))"
                )
            }
        }
    }
}
