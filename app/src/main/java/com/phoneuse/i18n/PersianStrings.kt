package com.phoneuse.i18n

/**
 * Persian (`fa`) text for [tr]. Every key is the exact English string passed to [tr]; entries without a
 * Persian translation fall back to English so the UI never displays a blank. Technical identifiers
 * (`OpenPhoneUse`, `Skydive`, `Gemini Live`, API key prefixes, package IDs) remain unchanged.
 */
object PersianStrings {
    private val exact: Map<String, String> by lazy {
        HashMap<String, String>().apply {
            putAll(persianErrors)
            putAll(persianPermissions)
            putAll(persianChat)
            putAll(persianHome)
            putAll(persianSettings)
            putAll(persianConfirm)
            putAll(persianOverlay)
            putAll(persianBubble)
            putAll(persianChatExtra)
            putAll(persianCardsAndScreens)
            putAll(persianSettingsExtra)
            putAll(persianErrorsExtra)
            putAll(persianSettingsAll)
            putAll(persianRoutinesAll)
            putAll(persianFeaturesAll)
        }
    }

    private class Template(val regex: Regex, val build: (MatchResult) -> String)

    private fun part(text: String): String = exact[text] ?: text

    private val templates: List<Template> = listOf(
        Template(Regex("(.+) permission needed")) { "دسترسی «${part(it.groupValues[1])}» لازم است" },
        Template(Regex("(\\d{1,9}) seconds")) { "${Digits.toPersianDigits(it.groupValues[1])} ثانیه" },
        Template(Regex("Working · step (\\d{1,9})")) { "در حال انجام · مرحله ${Digits.toPersianDigits(it.groupValues[1])}" },
        Template(Regex("(\\d{1,9}) on")) { "${Digits.toPersianDigits(it.groupValues[1])} فعال" },
        Template(Regex("(\\d{1,9}) found")) { "${Digits.toPersianDigits(it.groupValues[1])} مورد پیدا شد" },
        Template(Regex("(\\d{1,9}) stored")) { "${Digits.toPersianDigits(it.groupValues[1])} مورد ذخیره‌شده" },
        Template(Regex("Remove (.+)\\?")) { "«${part(it.groupValues[1])}» حذف شود؟" },
        Template(Regex("Disconnect (.+)\\?")) { "اتصال «${part(it.groupValues[1])}» قطع شود؟" },
        Template(Regex("No setting matches ‘(.+)’\\.")) { "تنظیمی برای «${it.groupValues[1]}» پیدا نشد." },
        Template(Regex(" \\((\\d{1,9}) more characters\\)")) { " (${Digits.toPersianDigits(it.groupValues[1])} کاراکتر دیگر)" },
        Template(Regex(" \\(\\+(\\d{1,9}) more\\)")) { " (+${Digits.toPersianDigits(it.groupValues[1])} مورد دیگر)" },
        Template(Regex("Remembered: (.+)")) { "به خاطر سپرده شد: ${it.groupValues[1]}" },
        Template(Regex("Forgot: (.+)")) { "فراموش شد: ${it.groupValues[1]}" },
        Template(Regex("Done: (.+)")) { "انجام شد: ${it.groupValues[1]}" },
        Template(Regex("Failed: (.+)")) { "ناموفق: ${it.groupValues[1]}" },
        Template(Regex("Model call failed: (.+)")) { "خطا در تماس با مدل: ${it.groupValues[1]}" },
        Template(Regex("The model stopped before finishing its answer(.*)\\. Please try again\\.")) {
            "مدل پیش از پایان پاسخ متوقف شد${it.groupValues[1]}. لطفاً دوباره تلاش کنید."
        },
        Template(Regex("Routine · (.+)")) { "روتین · ${it.groupValues[1]}" },
        Template(Regex("Task finished · (.+)")) { "کار انجام شد · ${it.groupValues[1]}" },
        Template(Regex("Couldn't revoke the token \\(HTTP (\\d{3})\\)")) {
            "لغو توکن ممکن نشد (HTTP ${it.groupValues[1]})"
        },
        Template(Regex("Couldn't capture the screen \\((-?\\d+)\\)\\.")) {
            "ثبت تصویر صفحه ممکن نشد (${Digits.toPersianDigits(it.groupValues[1])})."
        },
        Template(Regex("Moved (\\d{1,9}) of (\\d{1,9}) matching files\\.")) {
            "${Digits.toPersianDigits(it.groupValues[1])} از ${Digits.toPersianDigits(it.groupValues[2])} فایل منطبق جابه‌جا شد."
        },
        Template(Regex("Moved (\\d{1,9}) of (\\d{1,9}) items to the trash\\.")) {
            "${Digits.toPersianDigits(it.groupValues[1])} از ${Digits.toPersianDigits(it.groupValues[2])} مورد به سطل زباله منتقل شد."
        },
        Template(Regex("OpenPhoneUse carried out (\\d{1,9}) of (\\d{1,9}) actions\\.")) {
            "OpenPhoneUse ${Digits.toPersianDigits(it.groupValues[1])} از ${Digits.toPersianDigits(it.groupValues[2])} اقدام را انجام داد."
        },
        Template(Regex("([\\d,]+) tokens in, ([\\d,]+) out")) {
            "ورودی ${Digits.toPersianDigits(it.groupValues[1])} · خروجی ${Digits.toPersianDigits(it.groupValues[2])} توکن"
        },
        Template(Regex("(\\d{1,9}) min before · (.+)")) {
            "${Digits.toPersianDigits(it.groupValues[1])} دقیقه قبل · ${Digits.toPersianDigits(it.groupValues[2])}"
        },
        Template(Regex("At start · (.+)")) {
            "در زمان شروع · ${Digits.toPersianDigits(it.groupValues[1])}"
        },
        // ---- usage & resets ----
        Template(Regex("As of (\\d{1,9}) min ago")) { "${Digits.toPersianDigits(it.groupValues[1])} دقیقه پیش" },
        Template(Regex("As of (\\d{1,9}) h ago")) { "${Digits.toPersianDigits(it.groupValues[1])} ساعت پیش" },
        Template(Regex("As of (\\d{1,9}) days ago")) { "${Digits.toPersianDigits(it.groupValues[1])} روز پیش" },
        Template(Regex("resets in (\\d{1,9}) min")) { "بازنشانی تا ${Digits.toPersianDigits(it.groupValues[1])} دقیقه دیگر" },
        Template(Regex("resets in (\\d{1,9}) h")) { "بازنشانی تا ${Digits.toPersianDigits(it.groupValues[1])} ساعت دیگر" },
        Template(Regex("resets in (\\d{1,9}) days")) { "بازنشانی تا ${Digits.toPersianDigits(it.groupValues[1])} روز دیگر" },
        // ---- settings, connectors & auth ----
        Template(Regex("(.+) rejected the saved key\\. Change it in Settings › AI models\\.")) {
            "${it.groupValues[1]} کلید ذخیره‌شده را رد کرد. آن را در تنظیمات › مدل‌های هوش مصنوعی تغییر دهید."
        },
        Template(Regex("(\\d{1,9}) conversations · (\\d{1,9}) attachments")) {
            "${Digits.toPersianDigits(it.groupValues[1])} گفتگو · ${Digits.toPersianDigits(it.groupValues[2])} پیوست"
        },
        Template(Regex("(\\d{1,9}) conversations")) { "${Digits.toPersianDigits(it.groupValues[1])} گفتگو" },
        Template(Regex("(.+) connected")) { "${it.groupValues[1]} متصل شد" },
        Template(Regex("(.+) didn't accept this key\\. Check that it was copied whole\\.")) {
            "${it.groupValues[1]} این کلید را نپذیرفت. مطمئن شوید کلید کامل کپی شده است."
        },
        Template(Regex("Couldn't reach (.+)\\. Check the network\\.")) {
            "ارتباط با ${it.groupValues[1]} برقرار نشد. شبکه را بررسی کنید."
        },
        Template(Regex("Delete (\\d{1,9}) chats\\?")) { "${Digits.toPersianDigits(it.groupValues[1])} گفتگو حذف شود؟" },
        Template(Regex("Libraries · (\\d{1,9})")) { "کتابخانه‌ها · ${Digits.toPersianDigits(it.groupValues[1])}" },
        Template(Regex("Paste your (.+) API key")) { "کلید API مربوط به ${it.groupValues[1]} را جای‌گذاری کنید" },
        Template(Regex("Saved to Downloads · (.+)")) { "در Downloads ذخیره شد · ${it.groupValues[1]}" },
        Template(Regex("Saved · (.+)")) { "ذخیره شد · ${it.groupValues[1]}" },
        Template(Regex("Show (\\d{1,9}) more")) { "نمایش ${Digits.toPersianDigits(it.groupValues[1])} مورد دیگر" },
        Template(Regex("The key is checked with (.+), then kept encrypted on this phone\\.")) {
            "کلید با ${it.groupValues[1]} بررسی و سپس به‌صورت رمزگذاری‌شده روی گوشی نگهداری می‌شود."
        },
        Template(Regex("Removed on this phone; (\\d{1,9}) weren't confirmed by the provider")) {
            "از این گوشی حذف شد؛ ${Digits.toPersianDigits(it.groupValues[1])} مورد توسط ارائه‌دهنده تأیید نشد"
        },
        Template(Regex("(\\d{1,9}) tools")) { "${Digits.toPersianDigits(it.groupValues[1])} ابزار" },
        Template(Regex("Enable (.+)")) { "فعال کردن ${it.groupValues[1]}" },
        Template(Regex("(.+) permissions")) { "دسترسی‌های ${part(it.groupValues[1])}" },
        Template(Regex("(.+) token")) { "توکن ${it.groupValues[1]}" },
        Template(Regex("Couldn't sign in\\. You can connect with a token instead \\((.+)\\)")) {
            "ورود انجام نشد. می‌توانید به‌جای آن با توکن متصل شوید (${it.groupValues[1]})"
        },
        Template(Regex("Couldn't reach the sign-in server because of a network error \\((.+)\\)")) {
            "به‌دلیل خطای شبکه ارتباط با سرور ورود برقرار نشد (${it.groupValues[1]})"
        },
        Template(Regex("Sign-in was cancelled or failed \\((.+)\\)")) {
            "ورود لغو شد یا ناموفق بود (${it.groupValues[1]})"
        },
        Template(Regex("The first sign-in needs port (\\d{1,5}), and another app may be using it\\. Close that app and try again")) {
            "اولین ورود به درگاه ${Digits.toPersianDigits(it.groupValues[1])} نیاز دارد و ممکن است برنامه دیگری از آن استفاده کند. آن برنامه را ببندید و دوباره تلاش کنید"
        },
        Template(Regex("App registration failed \\(HTTP (\\d{3})\\)")) { "ثبت برنامه ناموفق بود (HTTP ${it.groupValues[1]})" },
        Template(Regex("MCP server error \\(HTTP (\\d{3})\\)")) { "خطای سرور MCP (HTTP ${it.groupValues[1]})" },
        Template(Regex("MCP error: (.+)")) { "خطای MCP: ${it.groupValues[1]}" },
        // ---- chat, cards & notify ----
        Template(Regex("(\\d{1,9}) more")) { "${Digits.toPersianDigits(it.groupValues[1])} مورد دیگر" },
        Template(Regex("(\\d{1,9}) memories restored")) { "${Digits.toPersianDigits(it.groupValues[1])} حافظه بازیابی شد" },
        Template(Regex("(\\d{1,9}) memories saved")) { "${Digits.toPersianDigits(it.groupValues[1])} حافظه ذخیره شد" },
        Template(Regex("(\\d{1,9}) memories undone")) { "${Digits.toPersianDigits(it.groupValues[1])} حافظه لغو شد" },
        Template(Regex("(\\d{1,9}) memories forgotten")) { "${Digits.toPersianDigits(it.groupValues[1])} حافظه فراموش شد" },
        Template(Regex("Call (.+)\\?")) { "تماس با ${Digits.toPersianDigits(it.groupValues[1])}؟" },
        Template(Regex("Send this text to (.+)\\?")) { "این پیامک به ${it.groupValues[1]} ارسال شود؟" },
        Template(Regex("Set an alarm for (.+)\\?")) { "هشدار برای ساعت ${Digits.toPersianDigits(it.groupValues[1])} تنظیم شود؟" },
        Template(Regex("Start a (.+) timer\\?")) { "تایمر ${Digits.toPersianDigits(it.groupValues[1])} شروع شود؟" },
        Template(Regex("Sources · (\\d{1,9})")) { "منابع · ${Digits.toPersianDigits(it.groupValues[1])}" },
        Template(Regex("Ran routine '(.+)'")) { "روتین «${it.groupValues[1]}» اجرا شد" },
        Template(Regex("To (.+) · (\\d{1,9}) characters")) {
            "به ${it.groupValues[1]} · ${Digits.toPersianDigits(it.groupValues[2])} کاراکتر"
        },
        Template(Regex("You can attach up to (\\d{1,9}) at a time")) {
            "هر بار حداکثر ${Digits.toPersianDigits(it.groupValues[1])} مورد می‌توانید پیوست کنید"
        },
        Template(Regex("Up to (\\d{1,9}) at a time, so (\\d{1,9}) left out")) {
            "حداکثر ${Digits.toPersianDigits(it.groupValues[1])} مورد در هر پیام؛ ${Digits.toPersianDigits(it.groupValues[2])} مورد کنار گذاشته شد"
        },
        Template(Regex("“(.+)” and all its messages will be deleted\\. This can't be undone\\.")) {
            "«${it.groupValues[1]}» و همه پیام‌های آن حذف می‌شوند. این عمل قابل بازگشت نیست."
        },
        Template(Regex("(.+) permission wasn't turned on")) { "دسترسی «${part(it.groupValues[1])}» فعال نشد" },
        Template(Regex("(.+) permission wasn't allowed")) { "دسترسی «${part(it.groupValues[1])}» مجاز نشد" },
        Template(Regex("Allow (.+) permission in Settings")) { "دسترسی «${part(it.groupValues[1])}» را در تنظیمات مجاز کنید" },
        Template(Regex("(.+) permission request")) { "درخواست دسترسی «${part(it.groupValues[1])}»" },
        Template(Regex("(\\d{1,9}) chars")) { "${Digits.toPersianDigits(it.groupValues[1])} کاراکتر" },
        Template(Regex("All (\\d{1,9})")) { "همه (${Digits.toPersianDigits(it.groupValues[1])})" },
        Template(Regex("Photo (\\d{1,9})")) { "تصویر ${Digits.toPersianDigits(it.groupValues[1])}" },
        Template(Regex("You have (\\d{1,9}) events at the same time")) {
            "${Digits.toPersianDigits(it.groupValues[1])} رویداد هم‌زمان دارید"
        },
        Template(Regex("You have “(.+)” at the same time")) {
            "در همین زمان رویداد «${it.groupValues[1]}» را دارید"
        },
        Template(Regex("(\\d{1,9}) results")) { "${Digits.toPersianDigits(it.groupValues[1])} نتیجه" },
        Template(Regex("(\\d{1,9}) tasks finished")) { "${Digits.toPersianDigits(it.groupValues[1])} کار انجام شد" },
        Template(Regex("Step (\\d{1,9})")) { "مرحله ${Digits.toPersianDigits(it.groupValues[1])}" },
        // ---- routines & files ----
        Template(Regex("(\\d{1,9}) min")) { "${Digits.toPersianDigits(it.groupValues[1])} دقیقه" },
        Template(Regex("(\\d{1,9}) h (\\d{1,9}) min")) {
            "${Digits.toPersianDigits(it.groupValues[1])} ساعت و ${Digits.toPersianDigits(it.groupValues[2])} دقیقه"
        },
        Template(Regex("(.+) before")) { "${Digits.toPersianDigits(it.groupValues[1])} قبل" },
        Template(Regex("Once every (.+)")) { "هر ${Digits.toPersianDigits(it.groupValues[1])} یک بار" },
        Template(Regex("Runs after unlock · (.+)")) { "پس از باز کردن قفل اجرا می‌شود · ${it.groupValues[1]}" },
        Template(Regex("When I arrive at (.+)")) { "وقتی به «${it.groupValues[1]}» می‌رسم" },
        Template(Regex("When I leave (.+)")) { "وقتی «${it.groupValues[1]}» را ترک می‌کنم" },
        Template(Regex("When Wi-Fi '(.+)' connects")) { "هنگام اتصال Wi-Fi «${it.groupValues[1]}»" },
        Template(Regex("When '(.+)' connects")) { "هنگام اتصال «${it.groupValues[1]}»" },
        Template(Regex("Notifications from (.+)")) { "اعلان‌های ${it.groupValues[1]}" },
        Template(Regex("‘(.+)’ will be deleted\\. Chat history stays\\.")) {
            "«${it.groupValues[1]}» حذف می‌شود. تاریخچه گفتگو باقی می‌ماند."
        },
        Template(Regex("Tomorrow (.+)")) { "فردا ساعت ${Digits.toPersianDigits(it.groupValues[1])}" },
        Template(Regex("(.+) \\(first 20,000 characters\\)")) { "${it.groupValues[1]} (۲۰٬۰۰۰ کاراکتر اول)" },
        Template(Regex("(.+) p\\.(\\d{1,9})")) { "${it.groupValues[1]} صفحه ${Digits.toPersianDigits(it.groupValues[2])}" },
        Template(Regex("Attached only the first (\\d{1,9}) pages of the PDF")) {
            "فقط ${Digits.toPersianDigits(it.groupValues[1])} صفحه اول PDF پیوست شد"
        },
        Template(Regex("Shortening the retention to ‘(.+)’ deletes (\\d{1,9}) older chats right away\\. This can't be undone\\.")) {
            "کوتاه‌کردن مدت نگهداری به «${it.groupValues[1]}» باعث حذف فوری ${Digits.toPersianDigits(it.groupValues[2])} گفتگوی قدیمی‌تر می‌شود. این کار قابل بازگشت نیست."
        },
        Template(Regex("Couldn't find '(.+)' on the map\\. Try an address")) {
            "«${it.groupValues[1]}» روی نقشه پیدا نشد. نشانی را امتحان کنید"
        },
        Template(Regex("Map search · (.+)")) { "جستجوی نقشه · ${it.groupValues[1]}" },
        Template(Regex("Routines started by a notification or device that use the model wait at least (\\d{1,9}) minutes between runs\\.")) {
            "روتین‌هایی که با اعلان یا رویداد دستگاه شروع می‌شوند و از مدل استفاده می‌کنند، بین هر اجرا حداقل ${Digits.toPersianDigits(it.groupValues[1])} دقیقه صبر می‌کنند."
        },
        Template(Regex("Model: (.+)\\. Change")) { "مدل: ${it.groupValues[1]}. تغییر" },
        Template(Regex("Couldn't get a token \\(HTTP (\\d{3})(?:, (.+))?\\)")) {
            val code = Digits.toPersianDigits(it.groupValues[1])
            val detail = it.groupValues[2].takeIf { s -> s.isNotEmpty() }?.let { d -> "، $d" }.orEmpty()
            "دریافت توکن ناموفق بود (HTTP $code$detail)"
        },
        Template(Regex("Sign-in server error \\(HTTP (\\d{3})(?:, (.+))?\\)")) {
            val code = Digits.toPersianDigits(it.groupValues[1])
            val detail = it.groupValues[2].takeIf { s -> s.isNotEmpty() }?.let { d -> "، $d" }.orEmpty()
            "خطای سرور ورود (HTTP $code$detail)"
        },
        Template(Regex("Couldn't refresh the (.+) token\\. Please try again in a moment")) {
            "تازه‌سازی توکن ${it.groupValues[1]} انجام نشد. کمی بعد دوباره تلاش کنید"
        },
        Template(Regex("You need to sign in to (.+) again \\(Connectors › Manage\\)")) {
            "باید دوباره به ${it.groupValues[1]} وارد شوید (اتصال‌دهنده‌ها › مدیریت)"
        },
        Template(Regex("Send mail: (.+) · \"(.*)\" — \"(.*)\"")) {
            "ارسال ایمیل: ${it.groupValues[1]} · «${it.groupValues[2]}» — «${it.groupValues[3]}»"
        },
        Template(Regex("Set photo #(\\d{1,9}) as my wallpaper")) {
            "تنظیم عکس شماره ${Digits.toPersianDigits(it.groupValues[1])} به‌عنوان تصویر زمینه"
        },
        Template(Regex("Routine preview (.+)")) { "پیش‌نمایش روتین ${it.groupValues[1]}" },
        Template(Regex("At start(.*)")) { "در زمان شروع${it.groupValues[1]}" },
        Template(Regex("Select (.+)")) { "انتخاب ${it.groupValues[1]}" },
        Template(Regex("Call (.+)")) { "تماس با ${it.groupValues[1]}" },
    )

    fun translate(en: String): String {
        exact[en]?.let { return it }
        for (template in templates) {
            template.regex.matchEntire(en)?.let { return template.build(it) }
        }
        return en
    }
}

private val persianErrors: Map<String, String> = mapOf(
    "You've reached your model usage limit. Try again after it resets, or switch the model or sign-in in Settings." to
        "به سقف استفاده از مدل رسیده‌اید. پس از بازنشانی دوباره تلاش کنید یا از تنظیمات، مدل یا روش ورود را عوض کنید.",
    "The model is busy (rate limited). Please try again in a moment." to
        "مدل در حال حاضر شلوغ است (محدودیت تعداد درخواست). کمی بعد دوباره تلاش کنید.",
    "This conversation got long, so I'll pick up fresh from your next request. Please send it again." to
        "این گفتگو طولانی شده است؛ درخواست بعدی شما را در یک گفتگوی تازه ادامه می‌دهم. لطفاً دوباره بفرستید.",
    "This conversation got too long for the model. Please start a new chat." to
        "این گفتگو برای مدل بیش از حد طولانی شده است. لطفاً گفتگوی جدیدی شروع کنید.",
    "Couldn't reach the model. Check your internet connection and try again." to
        "ارتباط با مدل برقرار نشد. اتصال اینترنت را بررسی کنید و دوباره تلاش کنید.",
    "The model's answer was cut off. Please try again." to
        "پاسخ مدل نیمه‌کاره قطع شد. لطفاً دوباره تلاش کنید.",
    "The model's answer couldn't be read. Please try again." to
        "پاسخ مدل قابل خواندن نبود. لطفاً دوباره تلاش کنید.",
    "no API key was sent" to "کلید API ارسال نشده است",
    "Check your xAI API key" to "کلید API سرویس xAI را بررسی کنید",
    "Check your Gemini API key" to "کلید API سرویس Gemini را بررسی کنید",
    "Check the API key for this server" to "کلید API این سرور را بررسی کنید",
    "This model doesn't support tool calling, which is required to control the phone. Pick a tool-calling model." to
        "این مدل از فراخوانی ابزار (tool calling) پشتیبانی نمی‌کند و برای کنترل گوشی مناسب نیست. مدل دیگری انتخاب کنید.",
    "This model doesn't support image input. Switch to a vision model or turn off screenshots." to
        "این مدل از ورودی تصویر پشتیبانی نمی‌کند. مدل دارای بینایی انتخاب کنید یا ارسال تصویر صفحه را غیرفعال کنید.",
    "The requested model was not found on this server. Check the model name or refresh the list." to
        "مدل انتخاب‌شده روی این سرور پیدا نشد. نام مدل را بررسی کنید یا فهرست مدل‌ها را تازه‌سازی کنید.",
    "Didn't catch that. Try again" to "متوجه نشدم. لطفاً دوباره بگویید",
    "No connection for voice input" to "ارتباطی برای ورودی صوتی برقرار نیست",
    "Voice input is busy. Try again in a moment" to "ورودی صوتی مشغول است. لحظه‌ای بعد دوباره تلاش کنید",
    "Allow the microphone to talk to me" to "برای صحبت کردن، دسترسی میکروفون را بدهید",
    "This language isn't available for voice input" to "این زبان برای ورودی صوتی در دسترس نیست",
    "Couldn't use the microphone" to "استفاده از میکروفون ممکن نشد",
    "Voice input isn't available on this device" to "ورودی صوتی روی این دستگاه در دسترس نیست",
)

private val persianPermissions: Map<String, String> = mapOf(
    "Accessibility service" to "سرویس دسترسی‌پذیری",
    "Reads the screen and taps for you" to "صفحه را می‌خواند و به‌جای شما لمس می‌کند",
    "If OpenPhoneUse is greyed out in the list: Settings › Apps › OpenPhoneUse › top-right ⋮ › Allow restricted settings, then turn it on again." to
        "اگر OpenPhoneUse در فهرست خاکستری است: تنظیمات › برنامه‌ها › OpenPhoneUse › منوی ⋮ بالا › اجازه تنظیمات محدودشده، سپس دوباره روشن کنید.",
    "All files access" to "دسترسی به همه فایل‌ها",
    "Tidies your Downloads and Photos folders" to "پوشه‌های دانلود و تصاویر را مرتب می‌کند",
    "Notifications" to "اعلان‌ها",
    "Tells you the result even when the app is closed" to "حتی وقتی برنامه بسته است نتیجه کار را اطلاع می‌دهد",
    "Notification access" to "خواندن اعلان‌ها",
    "Groups incoming notifications into replies, money and parcels" to "اعلان‌های دریافتی را در دسته‌های پاسخ، مالی و مرسوله خلاصه می‌کند",
    "Notification text stays on your phone for 7 days and goes to the model only when you ask for a summary." to
        "متن اعلان‌ها ۷ روز روی گوشی می‌ماند و فقط وقتی درخواست خلاصه بدهید به مدل فرستاده می‌شود.",
    "Default digital assistant" to "دستیار دیجیتال پیش‌فرض",
    "Call it with the side button" to "با دکمه کناری اجرا شود",
    "Galaxy: Settings › Advanced features › Side key › Press and hold › choose Wake digital assistant to call it with the side button." to
        "گلکسی: تنظیمات › ویژگی‌های پیشرفته › کلید کناری › فشار و نگه داشتن › بیدار کردن دستیار دیجیتال.",
    "POCO / MIUI: Settings › Additional settings › Gesture shortcuts › Launch Google Assistant (or Default apps › Assist app) to call it quickly." to
        "پوکو / MIUI: تنظیمات › تنظیمات بیشتر › میان‌برهای حرکتی › اجرای دستیار دیجیتال (یا برنامه‌های پیش‌فرض › برنامه دستیار).",
    "Battery optimization exemption" to "معافیت از بهینه‌سازی باتری",
    "Long tasks won't be cut off midway" to "کارهای طولانی در میانه راه قطع نمی‌شوند",
    "On POCO / MIUI: set Battery saver to ‘No restrictions’, turn on Autostart, and lock OpenPhoneUse in Recents so Accessibility stays active." to
        "در پوکو / MIUI: ذخیره باتری را روی «بدون محدودیت» بگذارید، شروع خودکار (Autostart) را روشن کنید و OpenPhoneUse را در برنامه‌های اخیر قفل کنید تا سرویس دسترسی‌پذیری قطع نشود.",
    "MIUI / HyperOS background protection" to "محافظت پس‌زمینه در MIUI",
    "Autostart, No restrictions & Lock in Recents" to "شروع خودکار، بدون محدودیت باتری و قفل در برنامه‌های اخیر",
    "Open Autostart" to "باز کردن شروع خودکار",
    "Open Battery" to "تنظیمات باتری",
    "MIUI frequently stops Accessibility services and background tasks. Enable Autostart, choose ‘No restrictions’ under Battery saver, allow background pop-up windows if you use floating mode, and lock OpenPhoneUse in Recents." to
        "رابط MIUI معمولاً سرویس‌های دسترسی‌پذیری و کارهای پس‌زمینه را متوقف می‌کند. شروع خودکار را فعال کنید، در بخش ذخیره باتری گزینه «بدون محدودیت» را انتخاب کنید، در صورت استفاده از حالت شناور مجوز پنجره بازشو در پس‌زمینه را بدهید و OpenPhoneUse را در برنامه‌های اخیر قفل کنید.",
    "Microphone" to "میکروفون",
    "Voice input, Skydive and Live" to "ورودی صوتی، Skydive و Live",
    "Location" to "موقعیت مکانی",
    "Where you are, and place routines" to "موقعیت فعلی و روتین‌های مکانی",
    "Where you are, and place routines (all the time)" to "موقعیت فعلی و روتین‌های مکانی (همیشه مجاز)",
    "Calendar" to "تقویم",
    "Reads and adds events, routines before an event" to "خواندن و افزودن رویداد، روتین‌های پیش از رویداد",
    "Photos" to "تصاویر",
    "Finds and tidies photos when you ask" to "با درخواست شما عکس‌ها را پیدا و مرتب می‌کند",
    "Nearby devices" to "دستگاه‌های نزدیک",
    "Routines when your car or earbuds connect" to "روتین هنگام اتصال خودرو یا هدفون بلوتوثی",
    "Do Not Disturb access" to "دسترسی مزاحم نشوید",
    "Switches the phone to silent when you ask" to "با درخواست شما گوشی را بی‌صدا می‌کند",
    "Couldn't open the settings screen" to "باز کردن صفحه تنظیمات ممکن نشد",
    "Turn on OpenPhoneUse in Settings. When you come back, I'll pick up where I left off." to
        "OpenPhoneUse را در تنظیمات روشن کنید. وقتی برگردید کار را از همان‌جا ادامه می‌دهم.",
    "Once you allow it, I'll pick up where I left off. I only use it when needed." to
        "پس از اجازه دادن، کار را ادامه می‌دهم. فقط در زمان نیاز استفاده می‌شود.",
    "Allow permission" to "اعطای دسترسی",
    "Allowed · " to "مجاز · ",
    "Needed · " to "ضروری · ",
    "Optional · " to "اختیاری · ",
    "Allow" to "اجازه دادن",
    "Turn off" to "خاموش کردن",
    "Allow it in the app's settings" to "از تنظیمات برنامه اجازه دهید",
    "Accessibility service turned off" to "سرویس دسترسی‌پذیری خاموش شد",
    "Turn it off on the next screen" to "در صفحه بعد آن را خاموش کنید",
    "All app permissions" to "همه دسترسی‌های برنامه",
    "Android's own page for this app" to "صفحه تنظیمات اندروید برای این برنامه",
    "Phone access" to "دسترسی به گوشی",
    "Asked for when a feature needs it" to "فقط هنگام نیاز هر قابلیت درخواست می‌شود",
    "Connected accounts and keys" to "حساب‌ها و کلیدهای متصل",
    "Nothing stored" to "موردی ذخیره نشده",
    "No sign-ins, API keys or tokens on this phone" to "هیچ حساب، کلید API یا توکنی روی این گوشی ذخیره نشده است",
    "Remove" to "حذف",
    "Remove all sign-ins and keys" to "حذف همه حساب‌ها و کلیدها",
    "Remove all" to "حذف همه",
    "Removed" to "حذف شد",
    "All removed" to "همه موارد حذف شدند",
    "Keys and tokens are stored encrypted with this phone's keystore. Removing a ChatGPT or Google sign-in also asks the provider to end it." to
        "کلیدها و توکن‌ها با Keystore گوشی به‌صورت رمزنگاری‌شده نگهداری می‌شوند. حذف ورود ChatGPT یا Google به ارائه‌دهنده هم درخواست پایان نشست می‌دهد.",
)

private val persianHome: Map<String, String> = mapOf(
    "What should I do for you?" to "چه کاری برایتان انجام دهم؟",
    "Directions" to "مسیریابی",
    "Today" to "امروز",
    "Before we start" to "پیش از شروع",
    "Connect your AI account" to "اتصال حساب هوش مصنوعی",
    "ChatGPT or an API key" to "ChatGPT یا کلید API",
    "Let me use the screen" to "اجازه کنترل صفحه",
    "Turn on the accessibility service" to "سرویس دسترسی‌پذیری را روشن کنید",
    "Chat" to "گفتگو",
    "Chats" to "گفتگوها",
    "New topic" to "موضوع جدید",
    "No chats yet" to "هنوز گفتگویی نیست",
    "Chats pile up here once you ask for something." to "وقتی کاری بخواهید اینجا ذخیره می‌شود.",
    "Routines" to "روتین‌ها",
    "Memory" to "حافظه",
    "From memory  " to "از حافظه  ",
    "Remembered" to "در حافظه ذخیره شد",
    "Forgot" to "از حافظه پاک شد",
    "Memory undone" to "ذخیره لغو شد",
    "Restored" to "بازیابی شد",
    "Memory saved" to "حافظه ذخیره شد",
    "Memory forgotten" to "حافظه پاک شد",
    "Memory restored" to "حافظه بازیابی شد",
    "See in Memory" to "مشاهده در حافظه",
    "Skydive started" to "Skydive اجرا شد",
    "Attach" to "پیوست",
    "Talk" to "صحبت",
    "Stop listening" to "توقف شنیدن",
)

private val persianChat: Map<String, String> = mapOf(
    "You can send photos and files when the current task finishes" to "پس از پایان کار فعلی می‌توانید عکس و فایل بفرستید",
    "Your instruction is still here. Try Send again when the task finishes." to "دستور شما هنوز در کادر است. پس از پایان کار دوباره ارسال کنید.",
    "You can send when the current task finishes" to "پس از پایان کار فعلی می‌توانید ارسال کنید",
    "You can send when the task in the other chat finishes" to "پس از پایان کار در گفتگوی دیگر می‌توانید ارسال کنید",
    "You can do that when the current task finishes" to "پس از پایان کار فعلی می‌توانید این کار را انجام دهید",
    "Say here if you want it different" to "اگر چیز دیگری می‌خواهید اینجا بنویسید",
    "You can type another answer" to "می‌توانید پاسخ دیگری بنویسید",
    "Instruct differently" to "دستور جدید بدهید",
    "You can instruct while I work" to "حین انجام کار هم می‌توانید دستور بدهید",
    "Ask with the photo" to "پرسش همراه با تصویر",
    "Ask with the file" to "پرسش همراه با فایل",
    "Ask me anything" to "هر چه می‌خواهید بپرسید",
    "Message or task" to "پیام یا کار",
    "Conversations" to "گفتگوها",
    "New chat" to "گفتگوی جدید",
    "Operating another app" to "در حال کار با برنامه دیگر",
    "Stop task" to "توقف کار",
    "Stop" to "توقف",
    "A question is waiting in another chat" to "یک سؤال در گفتگوی دیگر منتظر پاسخ است",
    "Working in another chat" to "در حال انجام کار در گفتگوی دیگر",
    "View" to "مشاهده",
    "Voice input" to "ورودی صوتی",
    "Send instruction" to "ارسال دستور",
    "Close attachments" to "بستن پیوست‌ها",
    "Attach screen, photo or file" to "پیوست تصویر صفحه، عکس یا فایل",
    "Open Skydive" to "باز کردن Skydive",
    "Connect an AI" to "اتصال هوش مصنوعی",
    "No AI connected. Connect one" to "هوش مصنوعی متصل نیست. برای اتصال بزنید",
    "More" to "بیشتر",
    "Delete chat" to "حذف گفتگو",
    "Delete this chat?" to "این گفتگو حذف شود؟",
    "Delete" to "حذف",
    "a spot with no label" to "نقطه بدون برچسب",
)

private val persianSettings: Map<String, String> = mapOf(
    "Settings" to "تنظیمات",
    "Me" to "من",
    "Back" to "بازگشت",
    "Cancel" to "لغو",
    "Save" to "ذخیره",
    "Clear" to "پاک کردن",
    "Search settings" to "جستجو در تنظیمات",
    "Loading…" to "در حال بارگذاری…",
    "30 days" to "۳۰ روز",
    "90 days" to "۹۰ روز",
    "1 year" to "۱ سال",
    "Forever" to "همیشه",
    "Ideas for this screen" to "پیشنهاد برای این صفحه",
    "Talk right away" to "صحبت مستقیم",
    "Fast" to "سریع",
    "Normal" to "معمولی",
    "Slow" to "آهسته",
    "Default" to "پیش‌فرض",
    "Large" to "بزرگ",
    "Largest" to "بسیار بزرگ",
    "Device language" to "زبان دستگاه",
    "Follow system" to "مطابق سیستم",
    "Light" to "روشن",
    "Dark" to "تاریک",
    "Off" to "خاموش",
    "On" to "روشن",
    "Allowed" to "مجاز",
    "Short" to "کوتاه",
    "Detailed" to "مفصل",
    "Formal" to "رسمی (شما)",
    "Casual" to "دوستانه (تو)",
    "Personalization" to "شخصی‌سازی",
    "Tone, name, about me" to "لحن، نام، درباره من",
    "Tone and name" to "لحن و نام",
    "Tell me about you" to "درباره خودتان بگویید",
    "Name to call you" to "نام مورد خطاب",
    "Tone" to "لحن",
    "Answer length" to "طول پاسخ",
    "AI models" to "مدل‌های هوش مصنوعی",
    "Connected AIs" to "سرویس‌های متصل",
    "No AI connected yet" to "هنوز هوش مصنوعی متصل نشده",
    "Connect one to start a task." to "برای شروع کار یکی را متصل کنید.",
    "No model chosen" to "مدلی انتخاب نشده",
    "Auto · " to "خودکار · ",
    "Not connected" to "متصل نیست",
    "ChatGPT, Claude, Gemini, Grok or your own server" to "ChatGPT، Claude، Gemini، Grok یا سرور شخصی",
    "Your own server" to "سرور شخصی شما",
    "ChatGPT subscription" to "اشتراک ChatGPT",
    "OpenAI API key" to "کلید API اوپن‌ای‌آی",
    "Make default" to "پیش‌فرض کردن",
    "Model" to "مدل",
    "Account" to "حساب",
    "Server" to "سرور",
    "API key" to "کلید API",
    "Change server" to "تغییر سرور",
    "Change key" to "تغییر کلید",
    "Search" to "جستجو",
    "Web search" to "جستجوی وب",
    "Speed" to "سرعت",
    "Connections" to "اتصالات",
    "Connectors" to "رابط‌ها",
    "Safety and data" to "امنیت و داده",
    "Permissions" to "دسترسی‌ها",
    "Accessibility needed" to "نیاز به دسترسی‌پذیری",
    "Phone access, accounts and keys" to "دسترسی‌های گوشی، حساب‌ها و کلیدها",
    "Phone control" to "کنترل گوشی",
    "What it asks before doing" to "مواردی که پیش از اجرا تأیید می‌گیرد",
    "Always protected" to "همیشه محافظت‌شده",
    "Confirm before payments and transfers" to "تأیید پیش از پرداخت و انتقال وجه",
    "You enter passwords yourself" to "ورود رمز عبور فقط توسط خودتان",
    "Confirm before deleting" to "تأیید پیش از حذف",
    "Asks first" to "پیش از اجرا می‌پرسد",
    "Confirm before sending messages" to "تأیید پیش از ارسال پیام",
    "Control" to "کنترل",
    "Control speed" to "سرعت کنترل",
    "Press and hold side button" to "فشار طولانی دکمه کناری",
    "Privacy and data" to "حریم خصوصی و داده",
    "History, export, delete" to "تاریخچه، خروجی گرفتن، حذف",
    "What the AI sees" to "اطلاعاتی که به هوش مصنوعی ارسال می‌شود",
    "The whole screen while it works" to "تمام صفحه در حین انجام کار",
    "Screenshots and the screen's text go to your AI provider only during a task you started" to
        "تصویر و متن صفحه فقط در حین کاری که خودتان شروع کرده‌اید به ارائه‌دهنده هوش مصنوعی انتخابی ارسال می‌شود",
    "Permissions and keys" to "دسترسی‌ها و کلیدها",
    "See and revoke what the app can do" to "مشاهده و لغو دسترسی‌های برنامه",
    "The model always sees the whole screen, screenshots included, so it can act reliably." to
        "مدل برای اجرای دقیق همیشه کل صفحه (همراه با تصویر صفحه) را می‌بیند.",
    "Keep chat history" to "نگهداری تاریخچه گفتگوها",
    "Export chats" to "خروجی گرفتن از گفتگوها",
    "Delete all chats and memory" to "حذف همه گفتگوها و حافظه",
    "Delete all" to "حذف همه",
    "App" to "برنامه",
    "Notification settings" to "تنظیمات اعلان‌ها",
    "Quiet hours" to "ساعات سکوت",
    "Voice" to "صدا",
    "Speaking to it" to "صحبت با دستیار",
    "Speak by voice" to "زبان ورودی صوتی",
    "Dictation wait time" to "زمان انتظار مکث گفتار",
    "It speaks" to "خواندن پاسخ",
    "Read answers aloud" to "خواندن پاسخ‌ها با صدا",
    "Reads the answer when a task finishes" to "پس از پایان کار، پاسخ را با صدا می‌خواند",
    "Display" to "نمایش",
    "Theme" to "پوسته",
    "Text size" to "اندازه متن",
    "Usage" to "مصرف",
    "Advanced" to "پیشرفته",
    "Show diagnostic controls" to "نمایش ابزارهای عیب‌یابی",
    "App info in Android settings" to "اطلاعات برنامه در تنظیمات اندروید",
    "Experimental features" to "قابلیت‌های آزمایشی",
    "About" to "درباره برنامه",
    "Version" to "نسخه",
    "Open-source licenses" to "مجوزهای متن‌باز",
    "An open-source AI that uses your phone for you" to "دستیار هوش مصنوعی متن‌باز که گوشی را برای شما کنترل می‌کند",
    "Sign-in needed" to "نیاز به ورود",
    "Signed in to ChatGPT" to "وارد ChatGPT شده‌اید",
    "Using API key" to "در حال استفاده از کلید API",
    "Enter an API key" to "کلید API را وارد کنید",
    "Enter the server address" to "نشانی سرور را وارد کنید",
    "Choose a model" to "یک مدل انتخاب کنید",
    "Disconnect" to "قطع اتصال",
    "Disconnect and delete key" to "قطع اتصال و حذف کلید",
    "Disconnect this server" to "قطع اتصال این سرور",
    "Sign out and disconnect" to "خروج و قطع اتصال",
    "Read notifications" to "خواندن اعلان‌ها",
)

private val persianConfirm: Map<String, String> = mapOf(
    "Confirm delete" to "تأیید حذف",
    "Move to trash" to "انتقال به سطل زباله",
    "Confirm text message" to "تأیید ارسال پیامک",
    "Send text → " to "ارسال پیامک به ",
    "Send" to "ارسال",
    "Confirm call" to "تأیید تماس",
    "Call" to "تماس",
    "The call starts right away." to "تماس بلافاصله برقرار می‌شود.",
    "Confirm alarm" to "تأیید هشدار",
    "Set" to "تنظیم",
    "Confirm timer" to "تأیید تایمر",
    "Start" to "شروع",
    "Confirm new contact" to "تأیید ذخیره مخاطب",
    "Confirm payment" to "تأیید پرداخت",
    "This leads to a payment. Continue?" to "این اقدام به پرداخت منجر می‌شود. ادامه می‌دهید؟",
    "Allow payment" to "اجازه پرداخت",
    "Confirm security action" to "تأیید اقدام امنیتی",
    "This affects your account or permissions. Continue?" to "این اقدام روی حساب یا دسترسی‌های شما اثر می‌گذارد. ادامه می‌دهید؟",
    "This deletes something. Continue?" to "این اقدام چیزی را حذف می‌کند. ادامه می‌دهید؟",
    "Allow delete" to "اجازه حذف",
    "Confirm send" to "تأیید ارسال",
    "Send it as is?" to "همین‌طور ارسال شود؟",
    "Confirm change" to "تأیید تغییر",
    "This changes a phone setting. Go ahead?" to "این اقدام یکی از تنظیمات گوشی را تغییر می‌دهد. ادامه می‌دهید؟",
    "Continue" to "ادامه",
    "Couldn't get a token because of a network error" to "به‌دلیل خطای شبکه توکن دریافت نشد",
)
