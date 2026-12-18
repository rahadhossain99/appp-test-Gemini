package com.lumi.ai.data

import java.util.Locale

object SmartReplyEngine {

    fun generateReply(prompt: String, model: LumiModel): String {
        val clean = prompt.trim()
        val q = clean.lowercase(Locale.ROOT)
        val isBengali = clean.any { it in '\u0980'..'\u09FF' }

        val prefix = if (model == LumiModel.DEEP) {
            if (isBengali) "**গভীর বিশ্লেষণ মোড (Lumi Deep):**\n\n" else "**Deep Analysis (Lumi Deep):**\n\n"
        } else {
            ""
        }

        return prefix + when {
            isGreeting(q) -> if (isBengali) {
                "হ্যালো! আমি **Lumi**, আপনার অফলাইন-রেডি AI সহকারী। কোডিং, লেখালিখি, HSC প্রস্তুতি কিংবা নতুন যেকোনো আইডিয়া নিয়ে আমাকে প্রশ্ন করতে পারেন।"
            } else {
                "Hello! I'm **Lumi**, your offline-ready AI assistant. Ask me about coding, writing, study plans, or creative ideas anytime."
            }

            containsAny(q, "kotlin", "compose", "android", "কোড", "কোডিং", "code", "python", "প্রোগ্রাম", "app") -> {
                if (q.contains("python") || q.contains("পাইথন")) {
                    """
                    Python-এ একটি পরিষ্কার লিস্ট ফিল্টার ও ফাংশনের উদাহরণ:

                    ```python
                    def top_scores(marks: list[int], cutoff: int = 80) -> list[int]:
                        return sorted([m for m in marks if m >= cutoff], reverse=True)

                    scores = [72, 91, 84, 65, 96]
                    print(top_scores(scores))  # [96, 91, 84]
                    ```

                    - লিস্ট কম্প্রিহেনশন কোডকে সংক্ষিপ্ত ও পঠনযোগ্য রাখে।
                    - চাইলে `cutoff` প্যারামিটার পরিবর্তন করে যেকোনো গ্রেড আলাদা করতে পারবেন।
                    """.trimIndent()
                } else {
                    """
                    Jetpack Compose-এ Material3 Expressive স্প্রিং অ্যানিমেশন সহ একটি সুন্দর বাটন:

                    ```kotlin
                    @Composable
                    fun ExpressiveActionPill(
                        text: String,
                        onClick: () -> Unit
                    ) {
                        var pressed by remember { mutableStateOf(false) }
                        val scale by animateFloatAsState(
                            targetValue = if (pressed) 0.96f else 1f,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "pillScale"
                        )
                        Button(
                            onClick = onClick,
                            shape = CircleShape,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                        ) {
                            Text(text = text)
                        }
                    }
                    ```

                    - `fastSpatialSpec()` দ্রুত ও জীবন্ত বাউন্স দেয়।
                    - **টিপ:** রঙ বা অপাসিটির জন্য সবসময় `fastEffectsSpec()` ব্যবহার করুন যাতে অপ্রয়োজনীয় বাউন্স না হয়।
                    """.trimIndent()
                }
            }

            containsAny(q, "hsc", "physics", "পদার্থ", "পরীক্ষা", "পড়াশোনা", "study", "রুটিন", "admission") -> {
                if (isBengali) {
                    """
                    **HSC ও ভর্তি পরীক্ষার কার্যকর রুটিন পরিকল্পনা:**

                    - **সকাল (২ ঘণ্টা):** কঠিন বিষয় (পদার্থবিজ্ঞান বা গণিত) — সূত্র লিখে প্র্যাকটিস করুন।
                    - **দুপুর (১.৫ ঘণ্টা):** বোর্ড ও ভার্সিটি 'ক' ইউনিটের বিগত বছরের MCQ সলভ করুন।
                    - **বিকাল (১ ঘণ্টা):** রসায়ন বা জীববিজ্ঞানের গুরুত্বপূর্ণ টপিক সংক্ষিপ্ত নোটে রিভাইজ দিন।
                    - **রাত (৪৫ মিনিট):** সারাদিনের ভুল প্রশ্নগুলো একবার দেখে ঘুমাতে যান।

                    **মনে রাখুন:** একটানা পড়ার চেয়ে ৫০ মিনিট ফোকাসড পড়া + ১০ মিনিট বিরতি স্মৃতিশক্তি অনেক বেশি বাড়ায়।
                    """.trimIndent()
                } else {
                    """
                    **Focused HSC & Exam Revision Strategy:**

                    - **Morning (2h):** Tackle heavy problem-solving subjects like Physics or Math first.
                    - **Midday (1.5h):** Drill past MCQ banks with a strict timer to build exam speed.
                    - **Afternoon (1h):** Condense Chemistry/Biology concepts into crisp active-recall sheets.
                    - **Night (45m):** Review only the questions you missed today before sleeping.

                    **Quick Tip:** Use 50/10 focused blocks instead of marathon cramming for higher retention.
                    """.trimIndent()
                }
            }

            containsAny(q, "কবিতা", "গল্প", "লেখা", "ক্যাপশন", "write", "poem", "story", "email", "ইমেইল") -> {
                if (isBengali) {
                    """
                    **ছোট একটি অনুপ্রেরণামূলক কবিতা:**

                    ভোরের আলো মেঘ সরিয়ে
                    রাখে পাতার গায়,
                    নতুন পথে স্বপ্ন জাগে
                    ধীর পায়ে এগিয়ে যায়।

                    ছোট্ট চেষ্টা, শান্ত মন
                    গড়বে আগামীর দিন,
                    নিজের ভেতর আলো জ্বালাও
                    হোক না আঁধার ক্ষীণ।

                    চাইলে এটি আপনার পছন্দমতো **ফেসবুক ক্যাপশন**, **ইমেইল**, অথবা **ছোটগল্পের** ঢঙে নতুন করে লিখে দিতে পারি!
                    """.trimIndent()
                } else {
                    """
                    **Short Creative Spark:**

                    Morning light breaks softly through the glass,
                    Turning quiet doubts to silver dust.
                    Every steady step outlasts the storm,
                    Shaping plans you only dared to trust.

                    Tell me the mood, audience, or length and I'll tailor it into a caption, email, or story.
                    """.trimIndent()
                }
            }

            containsAny(q, "জোক", "হাসি", "joke", "funny", "মজা") -> {
                if (isBengali) {
                    """
                    **একটা ছোট্ট কোডিং জোক:**

                    প্রোগ্রামারদের কেন প্রকৃতি পছন্দ?
                    — কারণ প্রকৃতিতে **বাগ** থাকলেও কোনো **ক্র্যাশ লগ** চেক করতে হয় না!

                    আরেকটা শুনবেন? লিখুন *"আরো একটা জোক"*।
                    """.trimIndent()
                } else {
                    """
                    **Quick Dev Joke:**

                    Why do dark-mode fans avoid nature?
                    — Too many bugs, and zero stack traces!
                    """.trimIndent()
                }
            }

            containsAny(q, "আইডিয়া", "idea", "project", "প্রজেক্ট", "স্টার্টআপ", "creative") -> {
                """
                **৩টি দারুণ ও বাস্তবায়নযোগ্য অ্যাপ আইডিয়া:**

                - **পকেট রিভিশন কার্ড:** প্রতিদিনের পড়াকে ৫-মিনিটের MCQ ও ফ্ল্যাশকার্ডে রূপান্তর করে।
                - **নীরব নোটস:** অফলাইন বাংলা Markdown + ভয়েস নোট নেওয়ার হালকা টুল।
                - **হ্যাবিট গার্ডেন:** প্রতিটি সম্পন্ন অভ্যাসে স্ক্রিনে ছোট্ট একটি গাছ বেড়ে ওঠে।

                যেকোনো একটি বেছে নিন — আমি তার **ফিচার লিস্ট, UI স্ট্রাকচার, আর Kotlin কোড** তৈরি করে দেব!
                """.trimIndent()
            }

            else -> {
                if (isBengali) {
                    """
                    আপনার প্রশ্নটি বুঝতে পেরেছি: *"$clean"*

                    বর্তমানে আমি **অফলাইন স্মার্ট মোডে** আছি, তাই সরাসরি লাইভ ইন্টারনেট ডেটা ছাড়াও কোডিং, HSC পড়াশোনা, বাংলা লেখালিখি ও ক্রিয়েটিভ আইডিয়ায় আপনাকে সাহায্য করতে পারি।

                    - **টিপ ১:** আরও গভীর লাইভ উত্তরের জন্য উপরের **Settings** থেকে আপনার নিজস্ব Gemini API Key যোগ করতে পারেন।
                    - **টিপ ২:** আমাকে নির্দিষ্ট কোনো **কোডিং সমস্যা, কবিতা/ক্যাপশন, বা স্টাডি রুটিন** জিজ্ঞেস করে দেখুন!
                    """.trimIndent()
                } else {
                    """
                    I heard you: *"$clean"*

                    I'm currently running in **100% offline smart mode**, ready to help with Kotlin/Python code, study plans, creative writing, jokes, and project ideas.

                    - **Tip 1:** Open **Settings** to paste your own Gemini API key anytime for live online answers.
                    - **Tip 2:** Try asking for a **Compose code snippet, study routine, or short poem**!
                    """.trimIndent()
                }
            }
        }
    }

    private fun isGreeting(q: String): Boolean {
        val greetings = listOf("hi", "hello", "hey", "সালাম", "হ্যালো", "হাই", "কেমন আছ", "assalamu")
        return greetings.any { q == it || q.startsWith("$it ") || q.contains("কেমন আছ") }
    }

    private fun containsAny(text: String, vararg words: String): Boolean =
        words.any { text.contains(it) }
}
