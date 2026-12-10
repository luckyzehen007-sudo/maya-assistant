package com.luckyzehen.maya

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private lateinit var tts: TextToSpeech
    private var speechRecognizer: SpeechRecognizer? = null
    private var liveModeActive: Boolean = false
    private var ttsReady: Boolean = false

    private val router = ActionRouter()
    private val studioEngine = StudioEngine()
    private val emotionEngine = EmotionEngine()
    private val liveBrain = LiveBrainClient()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tts = TextToSpeech(this, this)

        webView = findViewById(R.id.mayaHudWebView)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                updateHudStatus("STANDBY", "HOLOGRAM ONLINE")
            }
        }
        webView.addJavascriptInterface(MayaJsBridge(), "MayaBridge")
        webView.loadUrl("file:///android_asset/maya_hud.html")
    }

    inner class MayaJsBridge {
        @JavascriptInterface
        

cd ~/MayaAssistant/android
mkdir -p app/src/main/res/layout
cat << 'EOF' > app/src/main/res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#030914">

    <WebView
        android:id="@+id/mayaHudWebView"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</FrameLayout>
