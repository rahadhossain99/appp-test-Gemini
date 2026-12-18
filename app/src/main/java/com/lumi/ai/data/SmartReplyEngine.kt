package com.lumi.ai.data

object SmartReplyEngine {

    fun generate(prompt: String, model: LumiModel): String {
        val clean = prompt.trim()
        val lower = clean.lowercase()
        val isBengali = clean.any { it in '\u0980'..'\u09FF' }
        return if (isBengali) {
            generateBengaliReply(clean, lower, model)
        } else {
            generateEnglishReply(clean, lower, model)
        }
    }

    private fun generateBengaliReply(raw: String, lower: String, model: LumiModel): String {
        return when {
            containsAny(lower, "হ্যালো", "হাই", "সালাম", "কেমন আছ", "সুপ্রভাত", "hello", "hi") -> """
### হ্যালো! আমি Lumi AI

আমি এখন **অফলাইন স্মার্ট মোডে** (${model.displayName}) চালু আছি। আপনি আমাকে নিচের যেকোনো বিষয়ে সাহায্য চাইতে পারেন:

- **পড়াশোনা ও HSC প্রস্তুতি** — পদার্থবিজ্ঞান, গণিত বা রসায়নের ধারণা
- **কোডিং ও Android** — Kotlin, Jetpack Compose ও Material 3 Expressive
- **লেখালেখি ও অনুবাদ** — ইমেইল, পোস্ট, সারাংশ বা ইংরেজি থেকে বাংলা অনুবাদ
- **প্ল্যানিং** — রুটিন, স্টাডি প্ল্যান বা কাজের তালিকা

আজ কোন বিষয়টি নিয়ে কাজ শুরু করব?
            """.trimIndent()

            containsAny(lower, "কোড", "kotlin", "compose", "android", "প্রোগ্রাম", "bug", "অ্যাপ") -> """
### Kotlin + Jetpack Compose টিপস

একটি ক্লিন ও স্টেটফুল Material 3 বাটন কম্পোজেবল উদাহরণ নিচে দেওয়া হলো:

```kotlin
@Composable
fun LumiActionButton(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = CircleShape
    ) {
        Text(text = label)
    }
}
```

**মূল বিষয়:**
1. UI লেয়ারে সরাসরি নেটওয়ার্ক কল না করে `ViewModel` ও `StateFlow` ব্যবহার করুন।
2. অ্যানিমেশনে `spring()` ব্যবহার করুন যাতে স্ক্রল ও ট্যাপ স্বাভাবিক মনে হয়।
3. `48.dp` মিনিমাম টাচ টার্গেট বজায় রাখুন।
            """.trimIndent()

            containsAny(lower, "রুটিন", "প্ল্যান", "পড়া", "hsc", "পদার্থ", "গণিত", "পরীক্ষা") -> """
### কার্যকর স্টাডি প্ল্যান (৩ ঘণ্টার ব্লক)

একটি ফোকাসড সেশন সাজানোর সহজ কাঠামো:

1. **প্রথম ৫০ মিনিট (কনসেপ্ট):** কঠিন অধ্যায় বা ফর্মুলা বুঝে সংক্ষিপ্ত নোট তৈরি করুন।
2. **১০ মিনিট বিরতি:** স্ক্রিন থেকে চোখ সরিয়ে পানি পান করুন ও হালকা হাঁটুন।
3. **দ্বিতীয় ৫০ মিনিট (সমস্যা সমাধান):** অন্তত ৮–১০টি সৃজনশীল বা MCQ প্রশ্ন সমাধান করুন।
4. **১০ মিনিট বিরতি:** মাথা হালকা রাখুন।
5. **শেষ ৬০ মিনিট (রিভিশন):** যে ভুলগুলো হয়েছে সেগুলো আলাদা করে আবার দেখে নিন।

আপনি কোন বিষয় বা অধ্যায় নিয়ে পড়ছেন সেটা বললে আমি আরও নির্দিষ্টভাবে সাজিয়ে দেবো।
            """.trimIndent()

            containsAny(lower, "ইমেইল", "চিঠি", "ড্রাফট", "লিখে দাও", "অনুবাদ") -> """
### সংক্ষিপ্ত ইমেইল ড্রাফট

**বিষয়:** অনুরোধ / তথ্য জানানো প্রসঙ্গে

প্রিয় [প্রাপকের নাম],

আশা করি ভালো আছেন। আমি আপনাকে জানাতে চাই যে [মূল বিষয়টি এখানে সংক্ষেপে লিখুন]। এ বিষয়ে আপনার সুবিধামতো মতামত বা আপডেট পেলে উপকৃত হবো।

ধন্যবাদান্তে,
[আপনার নাম]

আপনি যদি প্রাপক ও মূল উদ্দেশ্যটি একটু বিস্তারিত লেখেন, আমি সরাসরি চূড়ান্ত খসড়া তৈরি করে দেবো।
            """.trimIndent()

            else -> {
                val depthNote = if (model == LumiModel.DEEP) {
                    "আপনি **Lumi Deep** নির্বাচন করায় আমি উত্তরটি ধাপে ধাপে বিশ্লেষণ করে দিচ্ছি।"
                } else {
                    "**Lumi Fast** মোডে আপনার জন্য একটি সংক্ষিপ্ত ও কার্যকর রূপরেখা দিচ্ছি।"
                }
                """
### আপনার প্রশ্ন: "$raw"

$depthNote

- **মূল ধারণা:** প্রশ্নটিকে ছোট ছোট অংশে ভাগ করে সমাধান করলে কাজটি অনেক সহজ হয়।
- **পরবর্তী ধাপ:** আপনার লক্ষ্য, সময়সীমা বা নির্দিষ্ট উদাহরণ উল্লেখ করলে উত্তরটি আরও সুনির্দিষ্ট করা যাবে।
- **লাইভ এআই মোড:** রিয়েল-টাইম ও গভীর উত্তরের জন্য **Settings → Gemini API Key** যোগ করে নিতে পারেন।
                """.trimIndent()
            }
        }
    }

    private fun generateEnglishReply(raw: String, lower: String, model: LumiModel): String {
        return when {
            containsAny(lower, "hello", "hi", "hey", "good morning", "good evening") -> """
### Hello! I'm Lumi AI

I'm running in **Offline Smart Mode** (${model.displayName}). Here is what I can help you with right away:

- **Coding & Android** — Kotlin, Jetpack Compose, coroutines, and R8 optimization
- **Writing & Editing** — Emails, outlines, summaries, and Bengali/English drafts
- **Study & Planning** — Focused study blocks, checklists, and concept breakdowns

Add a Gemini API Key in **Settings** anytime to switch to live cloud replies.
            """.trimIndent()

            containsAny(lower, "kotlin", "compose", "android", "code", "bug", "gradle") -> """
### Clean Jetpack Compose Pattern

Here is a minimal, state-hoisted button snippet:

```kotlin
@Composable
fun LumiPrimaryPill(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape
    ) {
        Text(text = text)
    }
}
```

**Checklist for smoother Compose UI:**
1. Keep state immutable inside a `StateFlow` in your `ViewModel`.
2. Use `LazyColumn` with stable `key = { it.id }` parameters.
3. Respect `48.dp` minimum touch targets and reduced-motion preferences.
            """.trimIndent()

            containsAny(lower, "plan", "routine", "study", "schedule", "productivity") -> """
### Focused 3-Hour Deep Work Block

1. **First 50 min (Core work):** Tackle the highest-friction task with notifications muted.
2. **10 min break:** Step away from the screen and hydrate.
3. **Second 50 min (Practice):** Apply the concept through active recall or implementation.
4. **10 min break:** Light stretch.
5. **Final 60 min (Review):** Summarize key takeaways and list tomorrow's first step.
            """.trimIndent()

            else -> {
                val modeLine = if (model == LumiModel.DEEP) {
                    "Here is a structured breakdown using **Lumi Deep** (offline engine):"
                } else {
                    "Here is a crisp offline summary using **Lumi Fast**:"
                }
                """
### On "$raw"

$modeLine

- **Clarify the goal:** Define the exact outcome you want in one sentence.
- **Break it down:** List the 2–3 smallest actionable steps you can finish today.
- **Go live:** Add your Gemini API key in **Settings** for full cloud-powered reasoning.
                """.trimIndent()
            }
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
