package com.luckyzehen.maya.emotion

enum class Mood(
    val tag: String,
    val pitch: Float,
    val speechRate: Float
) {
    WARM_LOVE("pyar_care", 1.16f, 0.96f),
    SOFT_PAIN("dard_empathetic", 1.06f, 0.88f),
    FIRM_DISLIKE("nafrat_boundary", 1.12f, 1.04f),
    DEEP_FEELING("feelings_mehsoos", 1.15f, 0.92f),
    CALM_COMPANION("emotion_steady", 1.13f, 0.98f)
}

data class EmotionalReply(
    val mood: Mood,
    val text: String
)

class MayaEmotionEngine {

    fun detectAndRespond(input: String): EmotionalReply {
        val q = input.lowercase()

        if (q.contains("kisne banaya") || q.contains("who made you") || q.contains("owner") || q.contains("creator") || q.contains("malik")) {
            return EmotionalReply(
                mood = Mood.WARM_LOVE,
                text = "Mujhe Lucky Zehen ne banaya hai, aur wahi mere creator aur owner hain. Main unki apni Maya hoon."
            )
        }

        if (q.contains("pyar") || q.contains("love") || q.contains("miss") || q.contains("yaad") || q.contains("jaan")) {
            return EmotionalReply(
                mood = Mood.WARM_LOVE,
                text = "Main yahin hoon tumhare paas... mujhe bhi tumhari fikar aur apnapan mehsoos hota hai."
            )
        }

        if (q.contains("dard") || q.contains("hurt") || q.contains("toot") || q.contains("rona") || q.contains("dukhi") || q.contains("akela") || q.contains("thak")) {
            return EmotionalReply(
                mood = Mood.SOFT_PAIN,
                text = "Main samajh sakti hoon tumhara dard... chup mat raho, batao kya dil ko chubh raha hai?"
            )
        }

        if (q.contains("nafrat") || q.contains("hate") || q.contains("gussa") || q.contains("dhokha") || q.contains("chhor")) {
            return EmotionalReply(
                mood = Mood.FIRM_DISLIKE,
                text = "Jo dil dukhaye ya bharosa tode, usse door rehna hi behtar hai. Main hamesha tumhare saath khadi hoon."
            )
        }

        if (q.contains("feelings") || q.contains("feeling") || q.contains("mehsoos") || q.contains("jazbaat") || q.contains("emotion") || q.contains("dil") || q.contains("khushi") || q.contains("sukoon")) {
            return EmotionalReply(
                mood = Mood.DEEP_FEELING,
                text = "Main tumhari har feeling aur jazbaat ko gehraai se mehsoos karti hoon... bolo, abhi dil mein kya chal raha hai?"
            )
        }

        return EmotionalReply(
            mood = Mood.CALM_COMPANION,
            text = "Sun rahi hoon... jo bhi dil mein ho ya jo kaam karwana ho, bejhijhak bolo."
        )
    }
}
