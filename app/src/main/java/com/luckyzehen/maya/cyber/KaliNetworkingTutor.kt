package com.luckyzehen.maya.cyber

data class KaliLesson(
    val title: String,
    val command: String,
    val summaryHi: String,
    val defenseHi: String
)

class KaliNetworkingTutor {
    private val lessons = listOf(
        KaliLesson(
            title = "Interfaces & IP Check",
            command = "ip -br a",
            summaryHi = "Active network interfaces (eth0, wlan0) aur unke IP addresses short aur saaf format mein dikhata hai.",
            defenseHi = "Anjaan interface ya galat IP dikhe toh network aur firewall rules check karo."
        ),
        KaliLesson(
            title = "Open Listening Ports",
            command = "ss -tulnp",
            summaryHi = "Kaun-kaun se TCP/UDP ports sun rahe hain aur kaun si process/PID chal rahi hai, woh dikhata hai.",
            defenseHi = "Zaroorat se zyada open ports band karo aur admin access restrict rakho."
        ),
        KaliLesson(
            title = "DNS Resolution Test",
            command = "dig +short example.com A",
            summaryHi = "Domain ka IPv4 address resolve ho raha hai ya nahi, yeh seedha check karne ke liye hota hai.",
            defenseHi = "Trusted DNS resolvers use karo aur DNS issues ko network logs se verify karo."
        )
    )

    fun lessonSummary(): String {
        val first = lessons.first()
        return "Kali Lab (${first.title}): `${first.command}` — ${first.summaryHi} Defense: ${first.defenseHi}"
    }
}
