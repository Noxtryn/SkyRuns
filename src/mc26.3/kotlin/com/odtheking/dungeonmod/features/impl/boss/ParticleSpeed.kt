package com.odtheking.dungeonmod.features.impl.boss

import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket

internal fun moving(p: ClientboundLevelParticlesPacket) =
    p.xMaxSpeed != 0f || p.yMaxSpeed != 0f || p.zMaxSpeed != 0f
