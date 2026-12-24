package com.phoneuse.i18n

/** Persian translations for Settings, Connectors, Auth, MCP, and secondary UI screens. */
internal val persianSettingsAll: Map<String, String> = mapOf(
    // ---- ui/settings ----
    " API key" to " (کلید API)",
    " · plan use not allowed" to " · استفاده از اشتراک مجاز نیست",
    "A copy of your conversations to keep or move elsewhere. Memories and result cards are not included." to
        "یک نسخه از گفتگوهای شما برای نگهداری یا انتقال. حافظه و کارت‌های نتیجه در آن نیستند.",
    "About 1.5x faster; uses your plan or credits faster" to "حدود ۱٫۵ برابر سریع‌تر؛ مصرف اشتراک یا اعتبار را بیشتر می‌کند",
    "Access token · MCP" to "توکن دسترسی · MCP",
    "Allow plan use to run tasks" to "اجازه استفاده از اشتراک برای انجام کارها",
    "Always used when answering. Write only what you want me to know, like your job, where you live or your interests." to
        "همیشه هنگام پاسخ‌گویی استفاده می‌شود. فقط مواردی را بنویسید که می‌خواهید دستیار بداند، مثل شغل، شهر یا علاقه‌مندی‌ها.",
    "Anthropic's Claude models." to "مدل‌های Claude شرکت Anthropic.",
    "Any server with an OpenAI-style API. The model must support tool calling and read images: the model always gets screenshots." to
        "هر سروری با API سازگار با OpenAI. مدل باید از فراخوانی ابزار و خواندن تصویر پشتیبانی کند؛ مدل همیشه تصویر صفحه را دریافت می‌کند.",
    "Asks before sending messages or mail, calling, posting, or changing alarms and wallpaper. A call, alarm or timer you asked for yourself, or a text you dictated word for word, goes ahead without asking. Off: still confirms in tasks that read SMS or outside content" to
        "پیش از ارسال پیام یا ایمیل، تماس، انتشار پست یا تغییر هشدار و تصویر زمینه تأیید می‌گیرد. تماس، هشدار یا تایمری که خودتان مستقیماً خواسته‌اید، یا پیامی که کلمه‌به‌کلمه دیکته کرده‌اید، بدون سؤال انجام می‌شود. در حالت خاموش نیز در کارهایی که پیامک یا محتوای بیرونی خوانده شده همچنان تأیید می‌گیرد.",
    "Billed per use on your OpenAI account." to "محاسبه هزینه به‌ازای مصرف روی حساب OpenAI شما.",
    "Change the model of a chat from the model name at the top of the chat." to "مدل هر گفتگو را از نام مدل در بالای گفتگو تغییر دهید.",
    "ChatGPT didn't accept the sign-in. Sign in again in Settings › AI models." to
        "ChatGPT این ورود را نپذیرفت. دوباره از مسیر تنظیمات › مدل‌های هوش مصنوعی وارد شوید.",
    "ChatGPT plan use isn't allowed for this sign-in. Allow it to use this account for tasks." to
        "استفاده از اشتراک ChatGPT برای این ورود مجاز نشده است. برای انجام کارها با این حساب، اجازه آن را فعال کنید.",
    "Chats and routines use it from now on" to "از این پس گفتگوها و روتین‌ها از آن استفاده می‌کنند",
    "Chats older than this, counted from the last message, are cleared every day. Deleted chats can't be restored." to
        "گفتگوهای قدیمی‌تر از این بازه (بر اساس آخرین پیام) هر روز پاک می‌شوند. گفتگوهای حذف‌شده قابل بازیابی نیستند.",
    "Claude models, with an API key." to "مدل‌های Claude با کلید API.",
    "Connect as many as you like and switch between them from the model menu. Keys stay encrypted on this phone." to
        "هر تعداد مدل که می‌خواهید متصل کنید و از منوی مدل بین آن‌ها جابه‌جا شوید. کلیدها به‌صورت رمزگذاری‌شده روی گوشی می‌مانند.",
    "Continue as " to "ادامه با حساب ",
    "Couldn't check the key: " to "بررسی کلید انجام نشد: ",
    "Drive, a folder or another app" to "Google Drive، یک پوشه یا برنامه دیگر",
    "During this time, OpenPhoneUse notifications arrive without sound or vibration." to
        "در این بازه زمانی، اعلان‌های OpenPhoneUse بدون صدا و لرزش نمایش داده می‌شوند.",
    "Easy to read, and opens in note apps like Obsidian or Notion." to
        "خوانا و مناسب برای باز کردن در برنامه‌های یادداشت مثل Obsidian یا Notion.",
    "Eligible AI requests in this app use your ChatGPT plan. Its 5-hour and weekly usage shows in the model menu and in Settings › AI models. " to
        "درخواست‌های مجاز هوش مصنوعی در این برنامه از اشتراک ChatGPT شما استفاده می‌کنند. مصرف ۵ ساعته و هفتگی در منوی مدل و تنظیمات › مدل‌های هوش مصنوعی نمایش داده می‌شود. ",
    "Every message with its time and steps; for other apps and backups." to
        "همه پیام‌ها همراه با زمان و مراحل؛ مناسب برای برنامه‌های دیگر و پشتیبان‌گیری.",
    "Experimental: may change or stop working. Adds it to the chat's ⋯ menu." to
        "آزمایشی: ممکن است تغییر کند یا متوقف شود. گزینه آن را به منوی ⋯ گفتگو اضافه می‌کند.",
    "Floats over other apps, by voice or typing" to "شناور روی برنامه‌های دیگر، با صدا یا تایپ",
    "Follows the newest supported model" to "از جدیدترین مدل پشتیبانی‌شده پیروی می‌کند",
    "GPT models, with your ChatGPT plan or an API key." to "مدل‌های GPT با اشتراک ChatGPT یا کلید API.",
    "Gemini Live uses this key too." to "Gemini Live نیز از همین کلید استفاده می‌کند.",
    "Gemini models, with an API key." to "مدل‌های Gemini با کلید API.",
    "Get a key at " to "دریافت کلید از ",
    "Google connector" to "متصل‌کننده Google",
    "Google's Gemini models." to "مدل‌های Gemini شرکت Google.",
    "Google, Notion, MCP servers" to "Google، Notion و سرورهای MCP",
    "Grok models, with an API key." to "مدل‌های Grok با کلید API.",
    "How long it waits for the screen to change. If it keeps mis-tapping on a slow phone or app, try ‘Slow’." to
        "مدت انتظار برای تغییر صفحه. اگر روی گوشی یا برنامه کند اشتباه لمس می‌کند، گزینه «آهسته» را امتحان کنید.",
    "How long the mic waits for your first word. In the chat box and the floating panel it also waits this long through a pause." to
        "مدت انتظار میکروفون برای اولین کلمه شما. در کادر گفتگو و پنل شناور، هنگام مکث نیز همین مدت منتظر می‌ماند.",
    "It is deleted from this phone. Features that use it stop working until you connect again." to
        "از این گوشی حذف می‌شود. قابلیت‌هایی که به آن وابسته‌اند تا زمان اتصال مجدد کار نمی‌کنند.",
    "JSON · Markdown · Text" to "JSON · Markdown · متن",
    "Job, where you live, interests" to "شغل، محل زندگی، علاقه‌مندی‌ها",
    "Libraries bundled in this app" to "کتابخانه‌های همراه این برنامه",
    "License texts" to "متن مجوزها",
    "Looks things up on the web when needed and shows sources" to "در صورت نیاز در وب جستجو می‌کند و منابع را نشان می‌دهد",
    "Newest supported · now " to "جدیدترین پشتیبانی‌شده · اکنون ",
    "On · quiet " to "روشن · سکوت ",
    "OpenAI's GPT models, billed per use." to "مدل‌های GPT شرکت OpenAI، محاسبه هزینه به‌ازای مصرف.",
    "OpenPhoneUse's own code is under the MIT License. This build also bundles the libraries below, each under its own license." to
        "کد خود OpenPhoneUse تحت مجوز MIT منتشر شده است. این نسخه شامل کتابخانه‌های زیر نیز هست که هرکدام مجوز خود را دارند.",
    "OpenRouter, a local server or any OpenAI-style API." to "OpenRouter، یک سرور محلی یا هر API سازگار با OpenAI.",
    "Photos and file text go into a ZIP with the chats" to "تصاویر و متن فایل‌ها همراه با گفتگوها در یک فایل ZIP قرار می‌گیرند",
    "Plain text that opens anywhere." to "متن ساده که در همه‌جا باز می‌شود.",
    "Record masked tool details for new steps and preview one run before saving." to
        "جزئیات پنهان‌شده ابزارها را برای مراحل جدید ثبت می‌کند و پیش از ذخیره، یک اجرا را پیش‌نمایش می‌دهد.",
    "Removed on this phone, but the provider didn't confirm. You can also end the session on its website." to
        "از این گوشی حذف شد، اما ارائه‌دهنده آن را تأیید نکرد. می‌توانید نشست را از وب‌سایت آن هم ببندید.",
    "Removed on this phone; the provider didn't confirm" to "از این گوشی حذف شد؛ ارائه‌دهنده تأیید نکرد",
    "Requests in this app use your ChatGPT plan. The model menu shows its 5-hour and weekly usage. " to
        "درخواست‌ها در این برنامه از اشتراک ChatGPT شما استفاده می‌کنند. منوی مدل مصرف ۵ ساعته و هفتگی را نمایش می‌دهد. ",
    "Requests use the usage included in your ChatGPT plan. After approving in the browser, the app reopens to verify. " to
        "درخواست‌ها از سهمیه اشتراک ChatGPT شما استفاده می‌کنند. پس از تأیید در مرورگر، برنامه برای بررسی دوباره باز می‌شود. ",
    "Routines can also run in the background and use your plan without you tapping anything." to
        "روتین‌ها می‌توانند در پس‌زمینه هم اجرا شوند و بدون لمس شما از اشتراک‌تان استفاده کنند.",
    "Saved chats and messages, memories, app tips, 'About me', notification history, routines and usage will all be deleted. " to
        "گفتگوها و پیام‌های ذخیره‌شده، حافظه‌ها، راهنماهای برنامه‌ها، «درباره من»، تاریخچه اعلان‌ها، روتین‌ها و آمار مصرف همگی حذف می‌شوند. ",
    "Sign in with your ChatGPT plan" to "ورود با اشتراک ChatGPT",
    "Signed in · MCP" to "وارد‌شده · MCP",
    "Signed out on this phone, but OpenAI didn't confirm it ended the session. You can disconnect the app in ChatGPT Settings." to
        "از این گوشی خارج شدید، اما OpenAI پایان نشست را تأیید نکرد. می‌توانید برنامه را از تنظیمات ChatGPT قطع کنید.",
    "Signing in with a Claude plan isn't allowed in other apps under Anthropic's policy." to
        "طبق سیاست Anthropic، ورود با اشتراک Claude در برنامه‌های دیگر مجاز نیست.",
    "Signing in with a Gemini plan isn't allowed in other apps under Google's policy." to
        "طبق سیاست Google، ورود با اشتراک Gemini در برنامه‌های دیگر مجاز نیست.",
    "Skydive ChatGPT sign-in" to "ورود ChatGPT برای Skydive",
    "Sound, vibration and which kinds arrive" to "صدا، لرزش و نوع اعلان‌ها",
    "Storage, battery use, force stop" to "حافظه، مصرف باتری و توقف اجباری",
    "Summaries of the notifications you get" to "خلاصه اعلان‌هایی که دریافت می‌کنید",
    "The server didn't answer with a model list: " to "سرور فهرست مدل‌ها را برنگرداند: ",
    "The sign-in or key is deleted from this phone." to "اطلاعات ورود یا کلید از این گوشی حذف می‌شود.",
    "These are deleted from this phone, and tasks can't run until you connect an AI again:" to
        "این موارد از این گوشی حذف می‌شوند و تا زمانی که دوباره هوش مصنوعی متصل نکنید، کارها اجرا نمی‌شوند:",
    "This app is in a separate phone profile. If approval times out, open the app and browser in the same profile." to
        "این برنامه در یک پروفایل جداگانه گوشی قرار دارد. اگر مهلت تأیید تمام شد، برنامه و مرورگر را در همان پروفایل باز کنید.",
    "This app registers itself with OpenAI the first time you sign in, so OpenAI's consent page may say it hasn't verified this app. Continue only if you trust it." to
        "این برنامه در اولین ورود خود را نزد OpenAI ثبت می‌کند؛ بنابراین ممکن است صفحه رضایت OpenAI بگوید این برنامه تأیید نشده است. فقط در صورت اعتماد ادامه دهید.",
    "This can't be undone. Sign-ins and keys stay (you can remove them under Permissions)." to
        "این عمل قابل بازگشت نیست. اطلاعات ورود و کلیدها باقی می‌مانند (می‌توانید آن‌ها را از بخش دسترسی‌ها حذف کنید).",
    "This is the default AI; another connected AI takes over, if there is one. The sign-in or key is deleted from this phone." to
        "این هوش مصنوعی پیش‌فرض است؛ در صورت وجود، هوش مصنوعی متصل دیگری جایگزین آن می‌شود. اطلاعات ورود یا کلید از این گوشی حذف می‌شود.",
    "Use a different ChatGPT account" to "استفاده از حساب ChatGPT دیگر",
    "Uses the usage included in your plan. No key." to "از سهمیه اشتراک شما استفاده می‌کند. بدون نیاز به کلید.",
    "Using your ChatGPT plan" to "در حال استفاده از اشتراک ChatGPT شما",
    "Waiting for browser approval. Use the same phone profile for both apps." to
        "در انتظار تأیید در مرورگر. برای هر دو برنامه از یک پروفایل گوشی استفاده کنید.",
    "What OpenPhoneUse may do on this phone, and what it is signed in to. You can take any of it back here." to
        "کارهایی که OpenPhoneUse می‌تواند روی این گوشی انجام دهد و سرویس‌هایی که به آن متصل است. از اینجا می‌توانید هرکدام را لغو کنید.",
    "Your ChatGPT plan's GPT models. No API key." to "مدل‌های GPT اشتراک ChatGPT شما. بدون کلید API.",
    "e.g. Alex" to "مثلاً علی",
    "e.g. I work as a developer in Seattle. I hike on weekends." to "مثلاً در تهران برنامه‌نویس هستم و آخر هفته‌ها کوهنوردی می‌روم.",
    "xAI's Grok models." to "مدل‌های Grok شرکت xAI.",
    "‘Ideas for this screen’ sends the screen to a light model, which suggests things to do. Nothing happens before you press." to
        "گزینه «پیشنهاد برای این صفحه» تصویر صفحه را به یک مدل سبک می‌فرستد تا کارهایی را پیشنهاد دهد. تا وقتی لمس نکنید کاری انجام نمی‌شود.",

    // ---- ui/connectors & connectors ----
    "Add your own" to "افزودن مورد دلخواه",
    "Asks when needed" to "در صورت نیاز می‌پرسد",
    "Bearer token" to "توکن Bearer",
    "Check again" to "بررسی دوباره",
    "Client ID (…apps.googleusercontent.com)" to "شناسه کلاینت (…apps.googleusercontent.com)",
    "Client secret" to "رمز کلاینت",
    "Client secret (only to change it)" to "رمز کلاینت (فقط برای تغییر)",
    "Connect Google" to "اتصال Google",
    "Connect with Google" to "اتصال با Google",
    "Connect with token" to "اتصال با توکن",
    "Connected Google" to "Google متصل شد",
    "Couldn't read the connector settings" to "خواندن تنظیمات متصل‌کننده انجام نشد",
    "Finish signing in to Google in your browser" to "ورود به Google را در مرورگر کامل کنید",
    "For servers that can't sign in, paste an access token to connect." to
        "برای سرورهایی که ورود با مرورگر ندارند، برای اتصال یک توکن دسترسی وارد کنید.",
    "Google client ID" to "شناسه کلاینت Google",
    "Google client secret" to "رمز کلاینت Google",
    "MCP server address" to "نشانی سرور MCP",
    "MCP server address https://…" to "نشانی سرور MCP ‏https://…",
    "No authentication" to "بدون احراز هویت",
    "On your phone" to "روی گوشی شما",
    "Read mail and drafts · search Drive" to "خواندن ایمیل و پیش‌نویس‌ها · جستجو در Drive",
    "Sign in with browser" to "ورود با مرورگر",
    "The more you connect, the more it answers directly without operating the screen. Sending and deleting are always confirmed, even when connected." to
        "هرچه بیشتر متصل کنید، دستیار بیشتر می‌تواند بدون کنترل صفحه مستقیماً پاسخ دهد. ارسال و حذف حتی در صورت اتصال همیشه تأیید می‌گیرند.",
    "Use an MCP server's tools right in chat. If the server asks you to sign in, a browser opens. Tools that send, delete or pay are confirmed every time." to
        "از ابزارهای یک سرور MCP مستقیماً در گفتگو استفاده کنید. اگر سرور نیاز به ورود داشته باشد، مرورگر باز می‌شود. ابزارهای ارسال، حذف یا پرداخت هر بار تأیید می‌گیرند.",
    "Uses Gmail reading and drafts, and Drive search. Sending mail is always confirmed." to
        "از خواندن و پیش‌نویس‌های Gmail و جستجوی Drive استفاده می‌کند. ارسال ایمیل همیشه تأیید می‌گیرد.",
    "Using token" to "در حال استفاده از توکن",
    "When the browser opens, finish signing in" to "وقتی مرورگر باز شد، ورود را تکمیل کنید",
    "While in use" to "در حال استفاده",
    "Authentication expired" to "احراز هویت منقضی شده است",
    "Couldn't reach Google because of a network error" to "به‌دلیل خطای شبکه ارتباط با Google برقرار نشد",
    "Couldn't read the Google response" to "خواندن پاسخ Google انجام نشد",
    "Didn't receive a draft id" to "شناسه پیش‌نویس دریافت نشد",
    "Error" to "خطا",
    "Google isn't connected" to "Google متصل نیست",
    "No permission (check the scope or that the API is enabled)" to "بدون دسترسی (محدوده دسترسی یا فعال بودن API را بررسی کنید)",
    "Not found" to "پیدا نشد",
    "Server not found" to "سرور پیدا نشد",
    "The Google connection expired. Reconnect it under Connectors" to "اتصال Google منقضی شد. از بخش متصل‌کننده‌ها دوباره متصل کنید",
    "The Google credentials are invalid" to "اطلاعات احراز هویت Google نامعتبر است",
    "The Google response is too large" to "پاسخ Google بیش‌ازحد بزرگ است",
    "The address must start with https://" to "نشانی باید با https://‎ شروع شود",
    "The client ID must end with '…apps.googleusercontent.com'" to "شناسه کلاینت باید به «…apps.googleusercontent.com» ختم شود",
    "The id is invalid" to "شناسه نامعتبر است",
    "Too many requests" to "تعداد درخواست‌ها بیش‌ازحد است",

    // ---- auth ----
    "Approval received, but the session could not be saved. Try again." to "تأیید دریافت شد، اما ذخیره نشست انجام نشد. دوباره تلاش کنید.",
    "ChatGPT plan usage isn't allowed for this sign-in. Sign in again and allow it" to
        "استفاده از اشتراک ChatGPT برای این ورود مجاز نشده است. دوباره وارد شوید و اجازه آن را بدهید",
    "Check your API key" to "کلید API خود را بررسی کنید",
    "Could not read the saved session. Unlock the phone and try again." to
        "خواندن نشست ذخیره‌شده انجام نشد. قفل گوشی را باز کنید و دوباره تلاش کنید.",
    "Couldn't get a token because of a network error" to "به‌دلیل خطای شبکه دریافت توکن انجام نشد",
    "Couldn't open the sign-in server" to "باز کردن سرور ورود انجام نشد",
    "Couldn't read the sign-in server response" to "خواندن پاسخ سرور ورود انجام نشد",
    "Couldn't read the sign-in token" to "خواندن توکن ورود انجام نشد",
    "Couldn't read the token response" to "خواندن پاسخ توکن انجام نشد",
    "Couldn't revoke the token because of a network error" to "به‌دلیل خطای شبکه لغو توکن انجام نشد",
    "Couldn't start sign-in. Try again." to "شروع فرایند ورود انجام نشد. دوباره تلاش کنید.",
    "Didn't receive a sign-in code" to "کد ورود دریافت نشد",
    "No sign-in code received. Please try again in the app" to "کد ورودی دریافت نشد. لطفاً دوباره در برنامه تلاش کنید",
    "Sign-in code received. If the app does not reopen, close this tab and return to OpenPhoneUse." to
        "کد ورود دریافت شد. اگر برنامه به‌طور خودکار باز نشد، این زبانه را ببندید و به OpenPhoneUse برگردید.",
    "Sign-in failed. Please try again in the app" to "ورود ناموفق بود. لطفاً دوباره در برنامه تلاش کنید",
    "Sign-in timed out waiting for the browser. Open the app and browser in the same phone profile and try again." to
        "زمان انتظار برای مرورگر به پایان رسید. برنامه و مرورگر را در یک پروفایل گوشی باز کنید و دوباره تلاش کنید.",
    "That's a different ChatGPT account than the one you chose" to "این حساب ChatGPT با حسابی که انتخاب کردید متفاوت است",
    "The app registration didn't finish. Please try again" to "ثبت برنامه کامل نشد. لطفاً دوباره تلاش کنید",
    "The refresh response has no access_token" to "پاسخ تازه‌سازی فاقد access_token است",
    "The sign-in came back for another app registration" to "پاسخ ورود برای ثبت برنامه دیگری بازگشته است",
    "The sign-in provider denied workspace access. Check which account and workspace you selected. The app cannot grant access." to
        "ارائه‌دهنده ورود دسترسی به فضای کاری را رد کرد. حساب و فضای کاری انتخاب‌شده را بررسی کنید. برنامه نمی‌تواند این دسترسی را بدهد.",
    "The sign-in response has no access_token" to "پاسخ ورود فاقد access_token است",
    "The sign-in response has no id_token" to "پاسخ ورود فاقد id_token است",
    "The sign-in response has no refresh_token" to "پاسخ ورود فاقد refresh_token است",
    "The sign-in server ran into a problem" to "سرور ورود با مشکل مواجه شد",
    "The sign-in token didn't check out. Please try again" to "اعتبار توکن ورود تأیید نشد. لطفاً دوباره تلاش کنید",
    "The token response has no access_token" to "پاسخ توکن فاقد access_token است",
    "Waiting for browser approval" to "در انتظار تأیید در مرورگر",
    "Your ChatGPT sign-in expired. Please sign in again" to "ورود ChatGPT شما منقضی شده است. لطفاً دوباره وارد شوید",

    // ---- mcp ----
    "Couldn't connect to the MCP server" to "اتصال به سرور MCP برقرار نشد",
    "Couldn't find the MCP server address or session" to "نشانی یا نشست سرور MCP پیدا نشد",
    "Couldn't read the MCP server response" to "خواندن پاسخ سرور MCP انجام نشد",
    "Couldn't read the app registration response" to "خواندن پاسخ ثبت برنامه انجام نشد",
    "Couldn't register the app because of a network error" to "به‌دلیل خطای شبکه ثبت برنامه انجام نشد",
    "The MCP server address or credentials are invalid" to "نشانی یا اطلاعات ورود سرور MCP نامعتبر است",
    "The MCP server denied access" to "سرور MCP دسترسی را رد کرد",
    "The MCP server didn't answer in time" to "سرور MCP به‌موقع پاسخ نداد",
    "The MCP server didn't answer initialize" to "سرور MCP به درخواست راه‌اندازی (initialize) پاسخ نداد",
    "The MCP server disconnected before answering" to "سرور MCP پیش از پاسخ‌گویی قطع شد",
    "The MCP server needs authentication" to "سرور MCP نیاز به احراز هویت دارد",
    "The MCP server response is too large" to "پاسخ سرور MCP بیش‌ازحد بزرگ است",
    "The MCP server response was empty" to "پاسخ سرور MCP خالی بود",
    "The MCP server's session id is invalid" to "شناسه نشست سرور MCP نامعتبر است",
    "The app registration response has no client_id" to "پاسخ ثبت برنامه فاقد client_id است",
    "The auth server address is invalid" to "نشانی سرور احراز هویت نامعتبر است",
    "The auth server address must be https" to "نشانی سرور احراز هویت باید https باشد",
    "The auth server info doesn't match" to "اطلاعات سرور احراز هویت همخوانی ندارد",
    "The response is too large" to "پاسخ بیش‌ازحد بزرگ است",
    "The response line is too long" to "طول خط پاسخ بیش‌ازحد مجاز است",
    "The server address is invalid" to "نشانی سرور نامعتبر است",
    "The server's auth info doesn't match its address" to "اطلاعات احراز هویت سرور با نشانی آن همخوانی ندارد",
    "This server doesn't support app registration. Connect with a token instead" to
        "این سرور از ثبت برنامه پشتیبانی نمی‌کند. به‌جای آن با توکن متصل شوید",
    "Timed out" to "زمان انتظار به پایان رسید",
    "Unknown error" to "خطای ناشناخته",
    "You need to sign in again" to "باید دوباره وارد شوید",

    // ---- misc ui ----
    " connected" to " متصل",
    "Signed in. Allow ChatGPT plan use in Settings." to "وارد شدید. استفاده از اشتراک ChatGPT را در تنظیمات مجاز کنید.",
    " selected" to " انتخاب شده",
    ", selected" to "، انتخاب شده",
    "In Korean" to "به زبان کره‌ای",
    ": about 1.5x faster, uses your plan or credits faster" to ": حدود ۱٫۵ برابر سریع‌تر، مصرف اشتراک یا اعتبار را بیشتر می‌کند",
    "e.g. Mom's birthday is Nov 20" to "مثلاً تولد مادر ۲۰ آبان است",
    "Unofficial: it uses an access path OpenAI has not published, which can stop working at any time. Your account could be restricted, and it uses your ChatGPT limits. During a session, other apps' screens and the microphone are sent to OpenAI, so close anything sensitive." to
        "غیررسمی: از مسیر دسترسی منتشرنشده OpenAI استفاده می‌کند و ممکن است هر لحظه متوقف شود. حساب شما ممکن است محدود شود و از سهمیه ChatGPT شما مصرف می‌کند. در حین نشست، تصویر صفحه برنامه‌های دیگر و میکروفون به OpenAI ارسال می‌شوند، پس موارد حساس را ببندید.",
    "Requests per day, last 7 days: " to "درخواست‌ها در روز، ۷ روز گذشته: ",
)
