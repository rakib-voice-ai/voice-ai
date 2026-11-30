package com.rakib.voiceai

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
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

    private class Known(
        val packages: List<String>,
        val labels: List<String>,
        val words: List<String>
    )

    private val known = listOf(
        Known(listOf("com.google.android.youtube"), listOf("youtube"),
            listOf("ইউটিউব", "ইউটিউভ", "ইউটিউবে", "ইউ টিউব", "youtube")),
        Known(listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"), listOf("tiktok"),
            listOf("টিকটক", "টিকটোক", "টিকটকে", "টিক টক", "tiktok")),
        Known(listOf("com.facebook.katana", "com.facebook.lite"), listOf("facebook"),
            listOf("ফেসবুক", "ফেইসবুক", "ফেসবুকে", "ফেস বুক", "facebook")),
        Known(listOf("com.facebook.orca", "com.facebook.mlite"), listOf("messenger"),
            listOf("মেসেঞ্জার", "মেসেঞ্জারে", "মেসেনজার", "messenger")),
        Known(listOf("com.whatsapp", "com.whatsapp.w4b"), listOf("whatsapp"),
            listOf("হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপে", "হোয়াটসএপ", "হোয়াটস্যাপ", "হোয়াটসআপ", "হোয়াটস অ্যাপ", "whatsapp")),
        Known(listOf("com.instagram.android"), listOf("instagram"),
            listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "ইন্সটাগ্রামে", "ইনস্টাগ্রামে", "instagram")),
        Known(listOf("org.telegram.messenger"), listOf("telegram"),
            listOf("টেলিগ্রাম", "টেলিগ্রামে", "telegram")),
        Known(listOf("com.imo.android.imoim"), listOf("imo"),
            listOf("ইমো", "ইমোতে", "imo")),
        Known(listOf("com.bKash.customerapp"), listOf("bkash"),
            listOf("বিকাশ", "বিকাশে", "bkash")),
        Known(listOf("com.konasl.nagad"), listOf("nagad"),
            listOf("নগদ", "নগদে", "nagad")),
        Known(listOf("com.android.vending"), listOf("play store"),
            listOf("প্লেস্টোর", "প্লে স্টোর", "প্লেস্টোরে", "play store")),
        Known(listOf("com.android.chrome"), listOf("chrome"),
            listOf("ক্রোম", "chrome")),
        Known(listOf("com.google.android.gm"), listOf("gmail"),
            listOf("জিমেইল", "জিমেল", "gmail")),
        Known(listOf("com.google.android.apps.maps"), listOf("maps"),
            listOf("ম্যাপ", "ম্যাপস", "মানচিত্র", "maps")),
        Known(listOf("com.android.settings"), listOf("settings"),
            listOf("সেটিংস", "সেটিং", "settings")),
        Known(emptyList(), listOf("camera"),
            listOf("ক্যামেরা", "ক্যামেরায়", "camera")),
        Known(emptyList(), listOf("gallery", "photos"),
            listOf("গ্যালারি", "গ্যালারী", "গ্যালারিতে", "gallery", "ফটো")),
        Known(emptyList(), listOf("calculator"),
            listOf("ক্যালকুলেটর", "calculator")),
        Known(emptyList(), listOf("clock"),
            listOf("ঘড়ি", "অ্যালার্ম", "clock")),
        Known(emptyList(), listOf("messages", "message"),
            listOf("মেসেজ", "মেসেজে", "messages")),
        Known(emptyList(), listOf("phone", "dialer"),
            listOf("ফোন", "ডায়ালার", "phone"))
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
            text = "বাটনে চাপ দিয়ে বলুন: ইউটিউব খোলো"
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

    private fun prefs() = getSharedPreferences("learned", Context.MODE_PRIVATE)

    @Suppress("DEPRECATION")
    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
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

    private fun cleanName(raw: String): String {
        var name = norm(raw)
        for (w in openWords) name = name.replace(norm(w), "")
        return name
    }

    private fun handle(results: List<String>) {
        statusText.text = "শুনেছি: " + results.joinToString(" | ")

        if (handleControl(results)) return

        // ১. আগে শেখানো অ্যাপ
        val saved = prefs().all
        for (r in results) {
            val t = norm(r)
            for ((k, v) in saved) {
                val pkg = v as? String ?: continue
                if (k.length >= 2 && t.contains(k) && launchPackage(pkg)) return
            }
        }

        // ২. পরিচিত অ্যাপ (প্যাকেজ নাম আগে, তারপর লেবেল)
        for (r in results) {
            val t = norm(r)
            for (k in known) {
                if (k.words.any { t.contains(norm(it)) }) {
                    if (k.packages.any { launchPackage(it) }) return
                    if (openByLabels(k.labels)) return
                }
            }
        }

        // ৩. ফোনে ইনস্টল করা অ্যাপের নামে সরাসরি খোঁজা
        for (r in results) {
            val name = cleanName(r)
            if (name.length >= 2 && openByName(name)) return
        }

        // ৪. না পেলে তালিকা থেকে বেছে শেখানো
        showPicker(cleanName(results[0]))
    }

    private fun installedApps(): List<ResolveInfo> {
        val pm = packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launcher, 0)
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
    }

    private fun launchPackage(pkg: String): Boolean {
        val i = packageManager.getLaunchIntentForPackage(pkg) ?: return false
        startActivity(i)
        return true
    }

    private fun openByLabels(labels: List<String>): Boolean {
        val pm = packageManager
        for (app in installedApps()) {
            val label = norm(app.loadLabel(pm).toString())
            if (labels.any { label.contains(norm(it)) }) {
                if (launchPackage(app.activityInfo.packageName)) return true
            }
        }
        return false
    }

    private fun openByName(name: String): Boolean {
        val pm = packageManager
        for (app in installedApps()) {
            val label = norm(app.loadLabel(pm).toString())
            if (label.contains(name) || (label.length >= 3 && name.contains(label))) {
                if (launchPackage(app.activityInfo.packageName)) return true
            }
        }
        return false
    }

    private fun showPicker(spokenKey: String) {
        val pm = packageManager
        val apps = installedApps()
        val names = apps.map { it.loadLabel(pm).toString() }.toTypedArray()
        statusText.text = statusText.text.toString() + "\n\nঅ্যাপ চিনতে পারিনি, তালিকা থেকে বেছে নিন"
        AlertDialog.Builder(this)
            .setTitle("কোন অ্যাপ খুলবেন?")
            .setItems(names) { _, i ->
                val pkg = apps[i].activityInfo.packageName
                if (spokenKey.length >= 2) {
                    prefs().edit().putString(spokenKey, pkg).apply()
                }
                launchPackage(pkg)
            }
            .setNegativeButton("বাতিল", null)
            .show()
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
        if (!openByLabels(listOf("camera"))) {
            statusText.text = "ক্যামেরা অ্যাপ পাওয়া যায়নি"
            return
        }
        Handler(Looper.getMainLooper()).postDelayed({
            AssistantService.instance?.clickAny(shutterWords)
        }, 2500)
    }
}
