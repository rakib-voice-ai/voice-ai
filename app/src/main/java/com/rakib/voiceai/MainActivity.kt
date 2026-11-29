package com.rakib.voiceai

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private val requestCode = 100

    // ডানে: ফোনে অ্যাপের নামে যা থাকতে পারে, বামে: আপনি যা বলতে পারেন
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        statusText = TextView(this).apply {
            text = "বাটনে চাপ দিয়ে বলুন: ইউটিউব খোলো"
            textSize = 18f
            gravity = Gravity.CENTER
        }
        val button = Button(this).apply {
            text = "🎤 বলুন"
            textSize = 22f
            setOnClickListener { listen() }
        }
        layout.addView(statusText)
        layout.addView(button)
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

        // ধাপ ১: পরিচিত অ্যাপের নাম মেলানো
        for (r in results) {
            val t = norm(r)
            for ((labels, variants) in aliases) {
                if (variants.any { t.contains(norm(it)) }) {
                    if (openApp(labels)) return
                }
            }
        }

        // ধাপ ২: খোলার শব্দ বাদ দিয়ে সরাসরি অ্যাপের নামে খোঁজা
        for (r in results) {
            var name = norm(r)
            for (w in openWords) name = name.replace(norm(w), "")
            if (name.length >= 2 && openApp(listOf(name))) return
        }

        statusText.text = statusText.text.toString() + "\n\nঅ্যাপ পাওয়া যায়নি"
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
