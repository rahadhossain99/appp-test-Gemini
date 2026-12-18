package com.lumi.ai.data

import java.util.Locale

object SmartReplyEngine {

    private fun isBengali(text: String): Boolean =
        text.any { it in '\u0980'..'\u09FF' }

    fun generate(prompt: String, modelMode: LumiModelMode): String {
        val clean = prompt.trim()
        val lower = clean.lowercase(Locale.ROOT)
        return if (isBengali(clean)) {
            generateBengali(clean, lower, modelMode)
        } else {
            generateEnglish(clean, lower, modelMode)
        }
    }

    private fun generateBengali(prompt: String, lower: String, mode: LumiModelMode): String {
        return when {
            lower.contains("হ্যালো") || lower.contains("হাই") || lower.contains("সালাম") || lower.contains("নমস্কার") -> """
                # স্বাগতম! আমি লুমি (Lumi AI)

                আপনাকে কীভাবে সাহায্য করতে পারি? আমি অফলাইন মোডেও দ্রুত উত্তর দিতে পারি, আর **Settings** থেকে আপনার Gemini API কী যোগ করলে সরাসরি লাইভ উত্তর পাবেন।

                - লেখালেখি ও সারসংক্ষেপ তৈরি
                - কোডিং ও সমস্যা সমাধান
                - দিনের পরিকল্পনা ও আইডিয়া
            """.trimIndent()

            lower.contains("কবিতা") || lower.contains("ছন্দ") -> """
                ### আলোর ছোঁয়া

                ভোরের আকাশে নরম আলো,
                মেঘের ফাঁকে হাসে সকালো।
                একটু আশা, একটু স্বপ্ন,
                মনের ভেতর জাগে নতুন ছন্দ।

                চাইলে আপনার পছন্দের বিষয় বলুন, আমি সেই অনুযায়ী আরও সুন্দর একটি কবিতা লিখে দেব।
            """.trimIndent()

            lower.contains("কোড") || lower.contains("kotlin") || lower.contains("compose") -> """
                ### Jetpack Compose ছোট উদাহরণ

                ```kotlin
                @Composable
                fun GreetingCard(name: String) {
                    Surface(shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = "স্বাগতম, ${'$'}name!",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                ```

                আপনি চাইলে নির্দিষ্ট কোনো ফাংশন বা UI লেআউটের কথা লিখুন।
            """.trimIndent()

            lower.contains("পরিকল্পনা") || lower.contains("রুটিন") || lower.contains("প্ল্যান") -> """
                ### আজকের ভারসাম্যপূর্ণ পরিকল্পনা

                1. **সকাল (ফোকাস):** সবচেয়ে গুরুত্বপূর্ণ ১টি কাজ আগে শেষ করুন।
                2. **দুপুর (বিরতি ও পুনরাবৃত্তি):** ছোট কাজ ও মেসেজগুলো গুছিয়ে নিন।
                3. **সন্ধ্যা (পর্যালোচনা):** পরের দিনের জন্য ৩টি লক্ষ্য লিখে রাখুন।

                *টিপস:* ${mode.displayName} মোডে প্রতিটি কাজের সময়সীমা আরও নিখুঁত করতে চাইলে আপনার সময়সূচি লিখুন।
            """.trimIndent()

            else -> """
                **আপনার প্রশ্ন:** $prompt

                এই মুহূর্তে আপনি **অফলাইন স্মার্ট মোডে** (${mode.displayName}) আছেন। নিচে একটি সংক্ষিপ্ত কাঠামো দেওয়া হলো:

                - **মূল ভাবনা:** বিষয়টি ছোট ছোট ধাপে ভাগ করে কাজ করলে দ্রুত ফল পাওয়া যায়।
                - **পরবর্তী পদক্ষেপ:** লাইভ ও গভীর উত্তরের জন্য **Settings → Gemini API Key** যুক্ত করুন।
            """.trimIndent()
        }
    }

    private fun generateEnglish(prompt: String, lower: String, mode: LumiModelMode): String {
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") -> """
                # Hello! I'm Lumi AI

                I'm ready to help with writing, coding, planning, or quick answers. Add a **Gemini API Key** in **Settings** for live cloud responses, or keep chatting right here in offline smart mode.
            """.trimIndent()

            lower.contains("kotlin") || lower.contains("compose") || lower.contains("code") -> """
                ### Clean Compose Example

                ```kotlin
                @Composable
                fun LumiChip(label: String, onClick: () -> Unit) {
                    FilledTonalButton(onClick = onClick) {
                        Text(text = label)
                    }
                }
                ```

                Ask for a specific screen, state flow, or animation and I'll sketch it out cleanly.
            """.trimIndent()

            lower.contains("plan") || lower.contains("routine") || lower.contains("schedule") -> """
                ### Focused Daily Plan

                1. **Deep Block (90m):** Tackle your highest-leverage task first.
                2. **Admin Window (30m):** Clear messages and quick follow-ups.
                3. **Wrap-Up (10m):** Write down the top 3 priorities for tomorrow.

                Running in **${mode.displayName}** offline mode — add your time window to tailor this further.
            """.trimIndent()

            lower.contains("summarize") || lower.contains("summary") -> """
                ### Quick Summary Framework

                - **Core point:** What changed or matters most?
                - **Key details:** Keep only verifiable numbers and dates.
                - **Next action:** State one concrete follow-up.

                Paste the text you'd like condensed (or connect a Gemini API key in **Settings** for long documents).
            """.trimIndent()

            else -> """
                **You asked:** $prompt

                I'm currently answering in **${mode.displayName}** offline mode. Here's a crisp starting point:

                - Break the problem into a single testable step first.
                - Keep notes concise and review results before expanding.

                *Tip:* Add your **Gemini API Key** inside **Settings** for real-time answers powered by Gemini.
            """.trimIndent()
        }
    }
}
