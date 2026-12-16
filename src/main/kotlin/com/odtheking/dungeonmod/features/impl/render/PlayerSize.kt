package com.odtheking.dungeonmod.features.impl.render

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.mojang.authlib.GameProfile
import com.mojang.blaze3d.vertex.PoseStack
import com.odtheking.dungeonmod.DungeonCore
import com.odtheking.dungeonmod.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.dungeonmod.clickgui.settings.impl.*
import com.odtheking.dungeonmod.features.Module
import com.odtheking.dungeonmod.utils.modMessage
import com.odtheking.dungeonmod.utils.network.WebUtils.fetchJson
import com.odtheking.dungeonmod.utils.network.WebUtils.postData
import kotlinx.coroutines.launch
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import java.util.*

object PlayerSize : Module(
    name = "Player Size",
    description = "Changes the size of the player."
) {
    private val useClientSize by BooleanSetting("Use Client Size", false, desc = "Uses your client side size values below on yourself instead of your random size.").withDependency { isRandom }
    private val sizeX by NumberSetting("Size X", 1f, -1.0..3.0, 0.1, desc = "X scale of your client side size.").withDependency { useClientSize || !isRandom }
    private val sizeY by NumberSetting("Size Y", 1f, -1.0..3.0, 0.1, desc = "Y scale of your client side size.").withDependency { useClientSize || !isRandom}
    private val sizeZ by NumberSetting("Size Z", 1f, -1.0..3.0, 0.1, desc = "Z scale of your client side size.").withDependency { useClientSize || !isRandom}
    var randoms: HashMap<UUID, RandomPlayer> = HashMap()
    val isRandom get() = randoms.containsKey(mc.user.profileId)

    data class RandomPlayer(
        @SerializedName("CustomName")   val customName: String?,
        @SerializedName("DevName")      val name: String,
        @SerializedName("Uuid")         val uuid: UUID,
        @SerializedName("Size")         val scale: List<Float>
    )

    @JvmStatic
    fun preRenderCallbackScaleHook(entityRenderer: AvatarRenderState, matrix: PoseStack) {
        val gameProfile = entityRenderer.getData(GAME_PROFILE_KEY) ?: return

        val (x, y, z) = if (gameProfile.name == mc.player?.gameProfile?.name && (!isRandom || useClientSize) && enabled) Triple(sizeX, sizeY, sizeZ)
        else randoms[gameProfile.id]?.let { Triple(it.scale[0], it.scale[1], it.scale[2]) } ?: return
        if (y < 0) matrix.translate(0f, y * 2, 0f)
        matrix.scale(x, y, z)
    }

    @JvmStatic
    fun isResized(profile: GameProfile): Boolean =
        (enabled && profile.name == mc.player?.gameProfile?.name) || randoms.containsKey(profile.id)


    @JvmStatic
    fun clearCustomProperties() {
        randoms.clear()
        CustomNameReplacer.clear()
    }


    @JvmStatic
    val GAME_PROFILE_KEY: RenderStateDataKey<GameProfile> = RenderStateDataKey.create { "dungeonmod:game_profile" }
}
