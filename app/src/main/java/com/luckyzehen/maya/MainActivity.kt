package com.luckyzehen.maya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.luckyzehen.maya.actions.PhoneActionRouter
import com.luckyzehen.maya.cyber.KaliNetworkingTutor
import com.luckyzehen.maya.emotion.MayaEmotionEngine
import com.luckyzehen.maya.emotion.Mood
import com.luckyzehen.maya.live.LiveBrainClient
import com.luckyzehen.maya.studio.MayaStudioEngine
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var router: PhoneActionRouter
    private lateinit var kaliTutor: KaliNetworkingTutor
    private lateinit var emotionEngine: MayaEmotionEngine
    private lateinit var studioEngine: MayaStudioEngine
    private lateinit var liveBrain: LiveBrainClient
    private lateinit var outputView: TextView
    private lateinit var inputBox: EditText
    private lateinit var liveToggleBtn: Button
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var liveModeActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        router = PhoneActionRouter(this)
        kaliTutor = KaliNetworkingTutor()
        emotionEngine = MayaEmotionEngine()
        studioEngine = MayaStudioEngine()
        liveBrain = LiveBrainClient()
        tts = TextToSpeech(this, this)

        requestMicPermissionIfNeeded()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val title = TextView(this).apply {
            text = "MAYA LIVE • Creator: Lucky Zehen"
            textSize = 20f
        }

        liveToggleBtn = Button(this).apply {
            text = "Start Live Conversation (ChatGPT/Gemini Style)"
            setOnClickListener {
                liveModeActive = !liveModeActive
                if (liveModeActive) {
                    text = "Stop Live Conversation"
                    appendLine("MAYA: Live mode ON ho gaya. Bolkar baat karo, main sun rahi hoon.")
                    startVoiceListening()
                } else {
                    text = "Start Live Conversation (ChatGPT/Gemini Style)"
                    speechRecognizer?.stopListening()
                    tts?.stop()
                    appendLine("MAYA: Live mode OFF kar diya.")
                }
            }
        }

        inputBox = EditText(this).apply {
            hint = "Bolne, script, photo, 30-min video ya Kali ke liye likho..."
        }

        val sendBtn = Button(this).apply {
            text = "Send Command"
            setOnClickListener {
                val txt = inputBox.text.toString().trim()
                if (txt.isNotEmpty()) {
                    inputBox.setText("")
                    handleUserInput(txt)
                }
            }
        }

        val studioBtn = Button(this).apply {
            text = "Script / Photo / 30-Min Video Plan"
            setOnClickListener {
                val seed = inputBox.text.toString().trim().ifEmpty { "30 minat ka video aur script banao" }
                val planText = studioEngine.formatPlan(studioEngine.handleStudioRequest(seed))
                appendLine("MAYA: $planText")
                speakWithMood("Studio plan taiyaar kar diya hai.", Mood.CALM_COMPANION, resumeAfter = false)
            }
        }

        val kaliBtn = Button(this).apply {
            text = "Kali Networking Lesson"
            setOnClickListener {
                val msg = kaliTutor.lessonSummary()
                appendLine("MAYA: $msg")
                speakWithMood(msg, Mood.CALM_COMPANION, resumeAfter = false)
            }
        }

        outputView = TextView(this).apply {
            text = "MAYA: Mujhe Lucky Zehen ne banaya hai, aur wahi mere creator aur owner hain.\n"
            textSize = 15f
        }

        val scroll = ScrollView(this).apply { addView(outputView) }

        root.addView(title)
        root.addView(liveToggleBtn)
        root.addView(inputBox)
        root.addView(sendBtn)
        root.addView(studioBtn)
        root.addView(kaliBtn)
        root.addView(scroll)

        setContentView(root)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (liveModeActive && utteranceId == "maya_live_utt") {
                        runOnUiThread { startVoiceListening() }
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {}
            })
        }
    }

    private fun requestMicPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }
    }

    private fun startVoiceListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            appendLine("MAYA: Is device par SpeechRecognizer available nahi hai.")
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    if (liveModeActive) {
                        inputBox.postDelayed({ if (liveModeActive) startVoiceListening() }, 700)
                    }
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val heard = matches?.firstOrNull()?.trim().orEmpty()
                    if (heard.isNotEmpty()) {
                        handleUserInput(heard)
                    } else if (liveModeActive) {
                        startVoiceListening()
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun handleUserInput(text: String) {
        appendLine("You: $text")
        val lower = text.lowercase()

        val isActionOrIdentity = lower.contains("instagram") ||
            lower.startsWith("search ") ||
            lower.contains("kisne banaya") ||
            lower.contains("who made you") ||
            lower.contains("owner") ||
            lower.contains("creator") ||
            lower.contains("malik")

        val isStudio = lower.contains("video") ||
            lower.contains("photo") ||
            lower.contains("image") ||
            lower.contains("script") ||
            lower.contains("30 min") ||
            lower.contains("30 minat")

        when {
            isActionOrIdentity -> {
                val reply = router.executeCommand(text)
                appendLine("MAYA: $reply")
                speakWithMood(reply, Mood.WARM_LOVE, resumeAfter = liveModeActive)
            }
            isStudio -> {
                val planText = studioEngine.formatPlan(studioEngine.handleStudioRequest(text))
                appendLine("MAYA: $planText")
                speakWithMood("Studio plan taiyaar kar diya hai.", Mood.CALM_COMPANION, resumeAfter = liveModeActive)
            }
            else -> {
                val emo = emotionEngine.detectAndRespond(text)
                liveBrain.askLive(text) { smartReply ->
                    runOnUiThread {
                        val finalText = if (smartReply.isNotBlank()) smartReply else emo.text
                        appendLine("MAYA [${emo.mood.tag}]: $finalText")
                        speakWithMood(finalText, emo.mood, resumeAfter = liveModeActive)
                    }
                }
            }
        }
    }

    private fun speakWithMood(text: String, mood: Mood, resumeAfter: Boolean) {
        tts?.setPitch(mood.pitch)
        tts?.setSpeechRate(mood.speechRate)
        val uttId = if (resumeAfter) "maya_live_utt" else "maya_once_utt"
        tts?.speak(text.take(240), TextToSpeech.QUEUE_FLUSH, null, uttId)
    }

    private fun appendLine(line: String) {
        outputView.append("$line\n")
    }

    override fun onDestroy() {
        liveModeActive = false
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
