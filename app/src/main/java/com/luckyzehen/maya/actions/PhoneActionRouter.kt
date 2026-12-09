package com.luckyzehen.maya.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

class PhoneActionRouter(private val context: Context) {

    fun executeCommand(rawText: String): String {
        val text = rawText.trim()
        val lower = text.lowercase()

        if (lower.contains("kisne banaya") || lower.contains("who made you") || lower.contains("owner") || lower.contains("creator") || lower.contains("malik")) {
            return "Mujhe Lucky Zehen ne banaya hai, aur wahi mere creator aur owner hain."
        }

        if (lower.contains("instagram") && (lower.contains("snake") || lower.contains("reel") || lower.contains("search"))) {
            openInstagram()
            return "Instagram open kar diya hai — snake cartoon reels search ke liye ready."
        }

        if (lower.contains("instagram")) {
            openInstagram()
            return "Instagram open kar diya hai."
        }

        if (lower.startsWith("search ")) {
            val query = text.removeRange(0, 7).trim()
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return "$query ke liye search open kar diya."
        }

        return "Samajh gayi: '$text'. Kya main is par koi action ya Kali lesson chalaoon?"
    }

    private fun openInstagram() {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.instagram.android")
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/reels/"))
            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(webIntent)
            Toast.makeText(context, "Instagram app nahi mila, reels web khol diya", Toast.LENGTH_SHORT).show()
        }
    }
}
