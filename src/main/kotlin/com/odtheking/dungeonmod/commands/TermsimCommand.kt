package com.odtheking.dungeonmod.commands

import com.github.stivais.commodore.Commodore
import com.odtheking.dungeonmod.DungeonCore.mc
import com.odtheking.dungeonmod.features.impl.boss.termsim.StartGUI
import com.odtheking.dungeonmod.utils.skyblock.dungeon.terminals.TerminalTypes

val termSimCommand = Commodore("termsim") {
    runs { ping: Long? ->
        mc.schedule { StartGUI.open(ping ?: 0) }
    }

    runs { terminal: TerminalTypes, ping: Long? ->
        mc.schedule { terminal.getSimulator().open(ping ?: 0L) }
    }
}
