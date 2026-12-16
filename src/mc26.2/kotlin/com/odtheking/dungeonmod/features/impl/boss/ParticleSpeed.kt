package com.odtheking.dungeonmod.features.impl.boss

import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket

internal fun moving(p: ClientboundLevelParticlesPacket) =
    p.maxSpeed != 0f
