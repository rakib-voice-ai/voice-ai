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

    private val aliases = mapOf(
        "ইউটিউব" to "youtube",
        "টিকটক" to "tiktok",
        "ফেসবুক" to "facebook",
        "হোয়াটসঅ্যাপ" to "whatsapp",
        "মেসেঞ্জার" to "messenger",
        "ইন্সটাগ্রাম" to "instagram",
        "টেলিগ্রাম" to "telegram",
        "ক্যামেরা" to "camera",
        "গ্যালারি" to "gallery",
        "সেটিংস" to "settings",
        "ক্রোম" to "chrome"
    )

    private val openWords = listOf(
        "খুলে দাও", "খুলে দিন", "খুলো", "খোলো", "খুলুন",
        "চালু করো", "চালাও", "open", "launch", "start"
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

    @Suppress("DEPRECATION")
    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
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
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (text != null) handle(text)
        }
    }

    private fun handle(text: String) {
        statusText.text = "শুনেছি: $text"
        var name = text.lowercase()
        for (w in openWords) name = name.replace(w, "")
        name = name.trim()
        for ((bn, en) in aliases) {
            if (name.contains(bn)) name = en
        }
        if (name.isEmpty()) return
        openApp(name)
    }

    private fun openApp(name: String) {
        val pm = packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launcher, 0)
        val match = apps.firstOrNull {
            it.loadLabel(pm).toString().lowercase().contains(name)
        }
        if (match != null) {
            val launch = pm.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (launch != null) {
                startActivity(launch)
                return
            }
        }
        statusText.text = "অ্যাপ পাওয়া যায়নি: $name"
    }
}
