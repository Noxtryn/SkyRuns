package com.odtheking.dungeonmod.features.impl.dungeon.puzzlesolvers

/** Parse only a complete NPC line, never quoted player or party chat. */
object WeirdosDialogue {
    data class Clue(val npc: String, val reward: Boolean)

    private const val NAME = "[A-Za-z0-9_]{1,16}"
    private val npcLine = Regex("""\[NPC] ($NAME): (.+)""")
    private val formatting = Regex("§.")

    fun parse(line: String): Clue? {
        val clean = line.replace(formatting, "").trim().replace('’', '\'')
        val (npc, text) = npcLine.matchEntire(clean)?.destructured ?: return null
        return when {
            solutions.any { it.matches(text) } -> Clue(npc, true)
            wrong.any { it.matches(text) } -> Clue(npc, false)
            else -> null
        }
    }

    private fun statement(template: String): Regex {
        val body = template.removeSuffix(".").split("{name}").joinToString(NAME) { Regex.escape(it) }
        return Regex(if (template.endsWith(".")) body + "[.]?" else body)
    }

    private val solutions = listOf(
        statement("The reward is not in my chest!"),
        statement("At least one of them is lying, and the reward is not in {name}'s chest."),
        statement("My chest doesn't have the reward. We are all telling the truth."),
        statement("My chest has the reward and I'm telling the truth!"),
        statement("The reward isn't in any of our chests."),
        statement("Both of them are telling the truth. Also, {name} has the reward in their chest."),
    )

    private val wrong = listOf(
        statement("One of us is telling the truth!"),
        statement("They are both telling the truth. The reward isn't in {name}'s chest."),
        statement("We are all telling the truth!"),
        statement("{name} is telling the truth and the reward is in his chest."),
        statement("My chest doesn't have the reward. At least one of the others is telling the truth!"),
        statement("One of the others is lying."),
        statement("They are both telling the truth, the reward is in {name}'s chest."),
        statement("They are both lying, the reward is in my chest!"),
        statement("The reward is in my chest."),
        statement("The reward is not in my chest. They are both lying."),
        statement("{name} is telling the truth."),
        statement("My chest has the reward.")
    )
}
