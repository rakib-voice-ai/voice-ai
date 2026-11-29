package com.rakib.voiceai

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private val requestCode = 100

    private val aliases: List<Pair<List<String>, List<String>>> = listOf(
        listOf("youtube") to listOf("ইউটিউব", "ইউটিউভ", "ইউটিউবে", "youtube"),
        listOf("tiktok") to listOf("টিকটক", "টিকটোক", "টিকটকে", "tiktok"),
        listOf("facebook") to listOf("ফেসবুক", "ফেইসবুক", "ফেসবুকে", "facebook"),
        listOf("whatsapp") to listOf("হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপে", "হোয়াটসএপ", "হোয়াটস্যাপ", "হোয়াটসআপ", "whatsapp"),
        listOf("messenger") to listOf("মেসেঞ্জার", "মেসেঞ্জারে", "মেসেনজার", "messenger"),
        listOf("instagram") to listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "ইন্সটাগ্রামে", "instagram"),
        listOf("telegram") to listOf("টেলিগ্রাম", "টেলিগ্রামে", "telegram"),
        listOf("camera") to listOf("ক্যামেরা", "ক্যামেরায়", "camera"),
        listOf("gallery", "photos") to listOf("গ্যালারি", "গ্যালারী", "গ্যালারিতে", "gallery", "ফটো"),
        listOf("settings") to listOf("সেটিংস", "সেটিং", "settings"),
        listOf("chrome") to listOf("ক্রোম", "chrome"),
        listOf("gmail") to listOf("জিমেইল", "জিমেল", "gmail"),
        listOf("maps") to listOf("ম্যাপ", "ম্যাপস", "মানচিত্র", "maps"),
        listOf("calculator") to listOf("ক্যালকুলেটর", "calculator"),
        listOf("clock") to listOf("ঘড়ি", "অ্যালার্ম", "clock"),
        listOf("phone", "dialer") to listOf("ফোন", "ডায়ালার", "phone")
    )

    private val openWords = listOf(
        "খুলে দাও", "খুলে দিন", "খুলো", "খোলো", "খুলুন", "খুল",
        "চালু করো", "চালাও", "ওপেন", "open", "launch", "start"
    )

    private val shutterWords = listOf(
        "shutter", "take photo", "capture", "take picture", "শাটার", "ছবি তুলুন"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        statusText = TextView(this).apply {
            text = "বাটনে চাপ দিয়ে বলুন: ক্যামেরা খোলো"
            textSize = 18f
            gravity = Gravity.CENTER
        }
        val micButton = Button(this).apply {
            text = "🎤 বলুন"
            textSize = 22f
            setOnClickListener { listen() }
        }
        val accButton = Button(this).apply {
            text = "⚙ অ্যাক্সেসিবিলিটি চালু করুন"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        layout.addView(statusText)
        layout.addView(micButton)
        layout.addView(accButton)
        setContentView(layout)
    }

    private fun norm(s: String): String {
        return s.lowercase()
            .replace(" ", "")
            .replace("\u200c", "")
            .replace("\u200d", "")
    }

    @Suppress("DEPRECATION")
    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বলুন...")
        }
        try {
            startActivityForResult(intent, requestCode)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "ভয়েস সার্ভিস পাওয়া যায়নি", Toast.LENGTH_LONG).show()
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(code: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(code, resultCode, data)
        if (code == requestCode && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (results != null && results.isNotEmpty()) handle(results)
        }
    }

    private fun handle(results: List<String>) {
        statusText.text = "শুনেছি: " + results.joinToString(" | ")

        if (handleControl(results)) return

        for (r in results) {
            val t = norm(r)
            for ((labels, variants) in aliases) {
                if (variants.any { t.contains(norm(it)) }) {
                    if (openApp(labels)) return
                }
            }
        }

        for (r in results) {
            var name = norm(r)
            for (w in openWords) name = name.replace(norm(w), "")
            if (name.length >= 2 && openApp(listOf(name))) return
        }

        statusText.text = statusText.text.toString() + "\n\nকমান্ড বুঝতে পারিনি"
    }

    private fun handleControl(results: List<String>): Boolean {
        for (r in results) {
            val raw = r.trim()
            val t = norm(raw)

            for (w in listOf("লেখো", "লিখো", "লিখুন", "লেখ")) {
                val i = raw.indexOf(w)
                if (i >= 0) {
                    val content = raw.substring(i + w.length).trim()
                    if (content.isNotEmpty()) {
                        runControl { it.typeText(content) }
                        return true
                    }
                }
            }

            for (w in listOf("ক্লিক", "ট্যাপ", "চাপ দাও", "চাপো")) {
                val i = raw.indexOf(w)
                if (i >= 0) {
                    val content = raw.substring(i + w.length)
                        .replace("করো", "").replace("করুন", "").trim()
                    if (content.isNotEmpty()) {
                        runControl { it.clickByText(content) }
                        return true
                    }
                }
            }

            if (listOf("ছবিতোল", "ফটোতোল", "সেলফি").any { t.contains(it) }) {
                takePhoto()
                return true
            }
            if (listOf("পিছনে", "পিছে", "ফিরেযাও", "ব্যাক", "back").any { t.contains(it) }) {
                runControl { it.back() }
                return true
            }
            if (listOf("রিসেন্ট", "সবঅ্যাপ", "recent").any { t.contains(it) }) {
                runControl { it.recents() }
                return true
            }
            if (listOf("হোম", "home").any { t.contains(it) }) {
                runControl { it.home() }
                return true
            }
            if (listOf("নিচে", "নীচে", "স্ক্রলডাউন").any { t.contains(it) }) {
                runControl { it.scroll(true) }
                return true
            }
            if (listOf("উপরে", "ওপরে", "স্ক্রলআপ").any { t.contains(it) }) {
                runControl { it.scroll(false) }
                return true
            }
        }
        return false
    }

    private fun runControl(action: (AssistantService) -> Unit) {
        if (AssistantService.instance == null) {
            statusText.text = "আগে নিচের বাটন দিয়ে অ্যাক্সেসিবিলিটি চালু করুন"
            return
        }
        moveTaskToBack(true)
        Handler(Looper.getMainLooper()).postDelayed({
            AssistantService.instance?.let(action)
        }, 900)
    }

    private fun takePhoto() {
        if (AssistantService.instance == null) {
            statusText.text = "আগে নিচের বাটন দিয়ে অ্যাক্সেসিবিলিটি চালু করুন"
            return
        }
        if (!openApp(listOf("camera"))) {
            statusText.text = "ক্যামেরা অ্যাপ পাওয়া যায়নি"
            return
        }
        Handler(Looper.getMainLooper()).postDelayed({
            AssistantService.instance?.clickAny(shutterWords)
        }, 2500)
    }

    private fun openApp(labels: List<String>): Boolean {
        val pm = packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launcher, 0)
        val match = apps.firstOrNull {
            val label = norm(it.loadLabel(pm).toString())
            labels.any { k -> label.contains(norm(k)) }
        }
        if (match != null) {
            val launch = pm.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (launch != null) {
                startActivity(launch)
                return true
            }
        }
        return false
    }
}
