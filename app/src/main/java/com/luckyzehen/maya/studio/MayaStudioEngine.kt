package com.luckyzehen.maya.studio

data class StudioPlan(
    val mode: String,
    val summary: String,
    val pipelineSteps: List<String>
)

class MayaStudioEngine {

    fun handleStudioRequest(rawInput: String): StudioPlan {
        val q = rawInput.lowercase()

        if (q.contains("30 min") || q.contains("30 minat") || q.contains("30 minute") || q.contains("long video")) {
            val scenes = (1..6).map { idx ->
                val startMin = (idx - 1) * 5
                val endMin = idx * 5
                "Part $idx (${startMin}m-${endMin}m): Script + Visuals + Voiceover + B-Roll"
            }
            return StudioPlan(
                mode = "30_MIN_VIDEO_STUDIO",
                summary = "30-minute video ke liye 6 x 5-minute chapters ka studio plan taiyaar hai (Script -> Clips/Photos -> Voice -> FFmpeg stitch).",
                pipelineSteps = scenes + listOf(
                    "Final step: Sabhi 6 parts ko sequence aur audio sync ke saath merge karna."
                )
            )
        }

        if (q.contains("video")) {
            return StudioPlan(
                mode = "VIDEO_STUDIO",
                summary = "Video workflow ready: Hook/Script -> Scene frames -> Voice/Captions -> Export.",
                pipelineSteps = listOf(
                    "1. Scene hook aur narration script generate karo",
                    "2. Key visual frames / clips tayyar karo",
                    "3. Hindi/Hinglish voiceover aur timing sync lagao"
                )
            )
        }

        if (q.contains("photo") || q.contains("image") || q.contains("pic") || q.contains("poster")) {
            return StudioPlan(
                mode = "PHOTO_STUDIO",
                summary = "Photo prompt & composition builder ready (subject, lighting, lens, mood, aspect ratio).",
                pipelineSteps = listOf(
                    "1. Subject, pose aur expression define karo",
                    "2. Lighting, background aur camera/lens detail set karo",
                    "3. Final render / edit tool ke liye structured prompt bhejo"
                )
            )
        }

        if (q.contains("script") || q.contains("kahani") || q.contains("story") || q.contains("dialogue")) {
            return StudioPlan(
                mode = "SCRIPT_STUDIO",
                summary = "Script mode active: Hook, scenes, dialogues aur voice cues ke saath draft banega.",
                pipelineSteps = listOf(
                    "1. Topic aur audience/language choose karo",
                    "2. Opening hook + structured scenes likho",
                    "3. Voiceover aur visual cues add karo"
                )
            )
        }

        return StudioPlan(
            mode = "UNIVERSAL_LANGUAGE_ROUTER",
            summary = "Multilingual & AI tools router ready: kisi bhi bhasha mein samajhne aur task route karne ke liye.",
            pipelineSteps = listOf(
                "1. Input language aur intent detect karo",
                "2. Sahi module (Chat, Feelings, Kali, Script, Photo, Video) par bhejo",
                "3. Short aur clear response do"
            )
        )
    }

    fun formatPlan(plan: StudioPlan): String {
        val stepsText = plan.pipelineSteps.joinToString(separator = "\n• ", prefix = "• ")
        return "[${plan.mode}] ${plan.summary}\n$stepsText"
    }
}
