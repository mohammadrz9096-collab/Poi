package com.example.data

import com.example.model.SearchableWord
import com.example.model.WordMeaning

val searchableGlossaryExtraBank: List<SearchableWord> = listOf(
    SearchableWord(
        id = "w_saj",
        word = "سَجع",
        lessonId = 7,
        lessonTitle = "درس ۷: جمال و کمال",
        sectionAndPage = "درس ۷ • درسنامه سجع • جزوه ص ۱۳۹ و ۱۴۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "هم‌آهنگی و هم‌قافیگی واژه‌های پایانی جمله‌های نثر", "قرینه‌های مسجّع در تفسیر طوسی", isBookContext = true),
            WordMeaning("معنی لغوی", "آواز نرم و پیوستهٔ کبوتر و فاخته", "سجع قمریان بر شاخسار"),
            WordMeaning("معنی ادبی", "قافیهٔ نثر که در متوازی، مطرف و متوازن می‌آید", "نثر مسجع سعدی و خواجه عبدالله")
        ),
        cognateRoot = "ریشه عربی: س ج ع",
        cognates = listOf("مسجّع", "تسجیع", "ساجع"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_mokremat",
        word = "مَکرُمت",
        lessonId = 7,
        lessonTitle = "درس ۷: جمال و کمال",
        sectionAndPage = "درس ۷ • بند ۵ تفسیر طوسی • جزوه ص ۱۳۵",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "بزرگواری، عزت، بخشش و گرامی داشتن", "زیادت نعمت دیدند و مکرمت عزیز مصر", isBookContext = true),
            WordMeaning("معنی ادبی", "جوانمردی و کرامت نفس", "اخلاق و مکرمت انسانی"),
            WordMeaning("معنی اصطلاحی", "نیکوکاری و عطای کریمانه", "مکارم اخلاق")
        ),
        cognateRoot = "ریشه عربی: ک ر م",
        cognates = listOf("کَرَم", "کرامت", "مکارم", "تکریم", "کریم"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_shouk",
        word = "شوخ",
        lessonId = 8,
        lessonTitle = "درس ۸: سفر به بصره",
        sectionAndPage = "درس ۸ • سفرنامه و کارگاه • جزوه ص ۱۵۹",
        meanings = listOf(
            WordMeaning("معنی متنی کهن", "چرک، کثافت، آلوده و ژولیده", "چون جامهٔ پرشوخ و برهنگی داشتیم", isBookContext = true),
            WordMeaning("معنی ادبی قرن ۶ و ۷", "گستاخ، بی‌باک و بی‌پروا", "نرگس شوخ و فتنه‌گر"),
            WordMeaning("معنی امروزی (تحول معنایی)", "بذله‌گو و خوش‌طبع و خنده‌رو", "انسان شوخ‌طبع و خوش‌سخن")
        ),
        cognateRoot = "واژه اصیل فارسی با تحول معنایی",
        cognates = listOf("شوخی", "شوخ‌طبع", "شوخ‌چشم"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_faragh",
        word = "فَراغ",
        lessonId = 8,
        lessonTitle = "درس ۸: سفر به بصره",
        sectionAndPage = "درس ۸ • کارگاه هم‌خانواده • جزوه ص ۱۵۹",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "آسودگی، فراغت و رهایی از دغدغه", "با فراغ خاطر به مطالعه پرداختیم", isBookContext = true),
            WordMeaning("معنی ادبی", "آرامش روحی و دل کندن از مشغلهٔ دنیا", "فراغ بال و آسایش دل"),
            WordMeaning("معنی لغوی", "خالی بودن ظرف یا وقت از چیزی", "اوقات فراغت")
        ),
        cognateRoot = "ریشه عربی: ف ر غ",
        cognates = listOf("فارغ", "فراغت", "مُفَرَّغ", "تفرّغ"),
        isHighFrequency = false
    ),
    SearchableWord(
        id = "w_magar",
        word = "مگر",
        lessonId = 8,
        lessonTitle = "درس ۸: سفر به بصره",
        sectionAndPage = "درس ۸ (سفرنامه و گنج حکمت) و درس ۱۴ • جزوه ص ۱۴۶ و ۱۵۳",
        meanings = listOf(
            WordMeaning("معنی متنی کهن", "شاید، احتمال دارد (در نثر قرن ۵ و ۶)", "در گرماوه رویم مگر گرم شویم", isBookContext = true),
            WordMeaning("معنی در درس ۶", "به جز / الّا (حدیث دوست نگویم مگر به حضرت دوست)", "جز دوست کس نباشد"),
            WordMeaning("معنی پرسشی امروز", "آیا؟ (حرف استفهام انکاری یا تعجب)", "مگر فراموش کردی؟")
        ),
        cognateRoot = "واژه فارسی (م + اگر)",
        cognates = listOf("اگر", "گر", "ار"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_feraset",
        word = "فراست",
        lessonId = 9,
        lessonTitle = "درس ۹: کلاس نقاشی",
        sectionAndPage = "درس ۹ • روان‌خوانی پیرمرد چشم ما بود • جزوه ص ۱۷۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "زیرکی، تیزهوشی و ژرف‌بینی", "با فراست و بصیرت افق شعر نو را دید", isBookContext = true),
            WordMeaning("معنی عرفانی", "شناخت حقایق با نور ایمان و شهود باطنی", "فراست مؤمن"),
            WordMeaning("معنی اصطلاحی", "هوش سرشار در درک موقعیت", "تیزفراست و هوشیار")
        ),
        cognateRoot = "ریشه عربی: ف ر س",
        cognates = listOf("فرس", "فارس", "تیزفراست"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_bak",
        word = "باک",
        lessonId = 10,
        lessonTitle = "درس ۱۰: دریادلان صف‌شکن",
        sectionAndPage = "درس ۱۰ • شعر شفیعی کدکنی • جزوه ص ۱۸۷",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "ترس، واهمه و پروا", "دریایم و نیست باکم از طوفان", isBookContext = true),
            WordMeaning("معنی ادبی", "ملاحظه و نگرانی از پیامد کار", "بی‌باک و دلاور"),
            WordMeaning("معنی اصطلاحی", "چه باک = چه اهمیتی دارد / جای نگرانی نیست", "از سرزنش مدعیان باکی نیست")
        ),
        cognateRoot = "واژه فارسی کهن (باک)",
        cognates = listOf("بی‌باک", "بی‌باکی", "باک‌داشتن"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_takrim",
        word = "تکریم",
        lessonId = 11,
        lessonTitle = "درس ۱۱: خاک آزادگان",
        sectionAndPage = "درس ۱۱ • بیت ۶ سپیده کاشانی • جزوه ص ۲۰۰",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "بزرگداشت، تعظیم و کرنش در برابر دشمن", "نه تسلیم و سازش نه تکریم و خواهش", isBookContext = true),
            WordMeaning("معنی اجتماعی", "ارجمند شمردن و احترام نهادن به انسان‌ها", "تکریم ارباب رجوع و مقام معلم"),
            WordMeaning("معنی ادبی", "گرامی‌داشت نام بزرگان", "تکریم پیشکسوتان")
        ),
        cognateRoot = "ریشه عربی: ک ر م",
        cognates = listOf("کَرَم", "مکرمت", "اکرام", "کرامت", "کریم"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_salih",
        word = "سَلیح",
        lessonId = 12,
        lessonTitle = "درس ۱۲: رستم و اشکبوس",
        sectionAndPage = "درس ۱۲ • مقدمه و کارگاه شاهنامه • جزوه ص ۲۱۲ و ۲۳۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "سلاح و جنگ‌افزار جنگی (اِماله شده از سِلاح)", "به پوشیدن سلیح و ابزار رزم", isBookContext = true),
            WordMeaning("معنی آوایی و زبانی", "نمونهٔ برجستهٔ اماله در زبان فارسی (تبدیل آ به ای)", "سلیح = سلاح، رکیب = رکاب"),
            WordMeaning("معنی تاریخی", "مجموعه زره، کمان، نیزه و سپر جنگجوی قدیم", "سلیح‌دار شاه")
        ),
        cognateRoot = "ریشه عربی: س ل ح (مُمال فارسی)",
        cognates = listOf("سِلاح", "مُسلّح", "اسلحه", "سلیح‌شور"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_sofar",
        word = "سوفار",
        lessonId = 12,
        lessonTitle = "درس ۱۲: رستم و اشکبوس",
        sectionAndPage = "درس ۱۲ • تیراندازی رستم • جزوه ص ۲۲۴ و ۲۳۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "شکاف انتهای تیر که زه کمان در آن قرار می‌گیرد", "سوفار تیر در زه کمان نهاد", isBookContext = true),
            WordMeaning("معنی فنی قدیم", "ته‌بند و سوراخ سوزن یا تیر", "سوفار سوزن و تیر"),
            WordMeaning("معنی اصطلاحی", "آماده شدن برای پرتاب ضربه یا سخن", "پیکان و سوفار و خدنگ")
        ),
        cognateRoot = "واژه اصیل فارسی (سوفار)",
        cognates = listOf("تیر و سوفار", "زه و سوفار"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_chach",
        word = "چاچ",
        lessonId = 12,
        lessonTitle = "درس ۱۲: رستم و اشکبوس",
        sectionAndPage = "درس ۱۲ • بیت ۱۹ شاهنامه • جزوه ص ۲۲۸",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "نام قدیمی شهر تاشکند که به ساخت کمان‌های بسیار مرغوب مشهور بود", "چنین داد پاسخ که از چاچ بود", isBookContext = true),
            WordMeaning("معنی ادبی", "کمان سخت و استوار ساخت منطقه چاچ", "کمان چاچی"),
            WordMeaning("معنی جغرافیایی", "شهری در ماوراءالنهر و خراسان بزرگ قدیم", "ناحیه چاچ و سمرقند")
        ),
        cognateRoot = "نام تاریخی جغرافیایی (چاچ / شاش)",
        cognates = listOf("چاچی", "کمان چاچی"),
        isHighFrequency = false
    ),
    SearchableWord(
        id = "w_khaftan",
        word = "خفتان",
        lessonId = 13,
        lessonTitle = "درس ۱۳: گردآفرید",
        sectionAndPage = "درس ۱۳ • بیت ۲ شاهنامه • جزوه ص ۲۴۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "جامهٔ ضخیم و پنبه دوزی‌شدهٔ جنگی زیر زره", "بپوشید خفتان و بربست بند", isBookContext = true),
            WordMeaning("معنی تاریخی", "نوعی جبه و ردا که جنگاوران بر تن می‌کردند", "خفتان رزم و خود رومی"),
            WordMeaning("معنی ادبی", "لباس پوشیدهٔ دفاعی در میدان نبرد", "چو خفتان بر تن پهلوان")
        ),
        cognateRoot = "واژه فارسی تاریخی (خَفتان)",
        cognates = listOf("خفتان‌پوش"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_khoude",
        word = "خُود",
        lessonId = 13,
        lessonTitle = "درس ۱۳: گردآفرید",
        sectionAndPage = "درس ۱۳ • بیت ۱۳ شاهنامه • جزوه ص ۲۵۲",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "کلاه‌خود آهنی یا زرین جنگجویان", "بزد دست و بگرفت خودِ سرش", isBookContext = true),
            WordMeaning("معنی تاریخی", "مغفر و تَرگ رومی محافظ سر در رزم", "خود رومی و درع"),
            WordMeaning("معنی املایی/تلفظی", "با فتح یا ضم خاء و واو معدوله/ظاهر (با «خُود/خویش» متفاوت است)", "خودِ سر ≠ خودِ شخص")
        ),
        cognateRoot = "واژه فارسی پهلوی (خُود)",
        cognates = listOf("کلاه‌خود", "تَرگ و خود"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_migh",
        word = "میغ",
        lessonId = 14,
        lessonTitle = "درس ۱۴: طوطی و بقال",
        sectionAndPage = "درس ۱۴ • بیت ۹ مثنوی معنوی • جزوه ص ۲۷۹",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "ابر تیره و مه غلیظ", "کآفتاب نعمتم شد زیر میغ", isBookContext = true),
            WordMeaning("معنی استعاری در درس", "گرفتاری و تیرگی که مانع روزی و خوشبختی می‌شود", "زیر میغ شدن آفتاب دولت"),
            WordMeaning("معنی جغرافیایی", "مه آلوده و تودهٔ بخار نزدیک زمین", "کوه و دره در میغ")
        ),
        cognateRoot = "ریشه کهن فارسی / اوستایی (مَئِغَه)",
        cognates = listOf("مه‌آلود", "میغ‌گرفته"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_jolaqi",
        word = "جولَقی",
        lessonId = 14,
        lessonTitle = "درس ۱۴: طوطی و بقال",
        sectionAndPage = "درس ۱۴ • بیت ۱۰ مثنوی معنوی • جزوه ص ۲۸۰",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "درویش پشمینه‌پوش و سر تراشیده (بی‌موی)", "جولقی‌ای سر برهنه می‌گذشت", isBookContext = true),
            WordMeaning("معنی تاریخی", "پیروان فرقهٔ قلندران و صوفیان ژنده‌پوش", "جولق و خرقه"),
            WordMeaning("معنی لغوی", "منسوب به جولق یا جامهٔ پشمین خشن", "درویش جولقی")
        ),
        cognateRoot = "جولق + ی نسبت",
        cognates = listOf("جولق", "جولقیان"),
        isHighFrequency = false
    ),
    SearchableWord(
        id = "w_gorde",
        word = "گُرده",
        lessonId = 14,
        lessonTitle = "درس ۱۴: طوطی و بقال",
        sectionAndPage = "درس ۱۴ • گنج حکمت ای رفیق • جزوه ص ۲۸۵",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "قرص نان گِرد", "یکی از سه گُردهٔ نان را پنهان بخورد", isBookContext = true),
            WordMeaning("معنی دوم فارسی", "کلیه، قلوه و پهلوی انسان یا جانور", "گرده و کمر"),
            WordMeaning("معنی اصطلاحی", "حمایت و پشت‌گرمی (از پشت کسی)", "بر گردهٔ کسی بار نهادن")
        ),
        cognateRoot = "واژه فارسی (گِرد / گُرده)",
        cognates = listOf("گرد", "گرده‌نان", "گرداکرد"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_tarraran",
        word = "طَرّاران",
        lessonId = 16,
        lessonTitle = "درس ۱۶: خسرو",
        sectionAndPage = "درس ۱۶ • روان‌خوانی طراران عوفی • جزوه ص ۳۰۴",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "دزدان زبردست، جیب‌بران و عیاران حیله‌گر", "دو طرّار به فریب جوانی هم‌پیمان شدند", isBookContext = true),
            WordMeaning("معنی ادبی", "چابک‌دستان در ربودن همیان و کیسهٔ زر", "طرار شب‌رو"),
            WordMeaning("معنی لغوی", "جمع طرّار (برندهٔ همیان و کیسه از کمر مردم)", "حیلهٔ طراران")
        ),
        cognateRoot = "ریشه عربی: ط ر ر",
        cognates = listOf("طرّار", "طرّاری", "طُرّه"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_tangdast",
        word = "تنگ‌دست",
        lessonId = 16,
        lessonTitle = "درس ۱۶: خسرو",
        sectionAndPage = "درس ۱۶ • داستان خسرو • جزوه ص ۲۹۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "فقیر، تهی‌دست و نیازمند (کنایه)", "خسرو شاگردی تنگ‌دست و باعزت بود", isBookContext = true),
            WordMeaning("معنی ادبی", "محروم از امکانات مادی زندگی", "مخور طعمه در گوشهٔ تنگ‌دست"),
            WordMeaning("معنی تقابلی", "متضاد فراخ‌دست و توانگر", "دستیاری از تنگ‌دستان")
        ),
        cognateRoot = "ترکیب فارسی: تنگ + دست",
        cognates = listOf("تنگ‌دستی", "تهی‌دست", "فراخ‌دست"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_samfoni",
        word = "سمفونی",
        lessonId = 17,
        lessonTitle = "درس ۱۷: سپیده‌دم",
        sectionAndPage = "درس ۱۷ • سمفونی پنجم جنوب نزار قبانی • جزوه ص ۳۱۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "نغمهٔ هماهنگ و کوبندهٔ مقاومت و ایستادگی", "سمفونی پنجم جنوب صدای تپش قلب آزادگان است", isBookContext = true),
            WordMeaning("معنی هنری و موسیقی", "قطعهٔ مفصل و چندبخشی موسیقی برای ارکستر بزرگ", "اجرای سمفونی کلاسیک"),
            WordMeaning("معنی اصطلاحی", "هماهنگی و هم‌صدایی عناصر گوناگون", "سمفونی رنگ و نور")
        ),
        cognateRoot = "واژه بین‌المللی با منشأ یونانی (هم‌آوایی)",
        cognates = listOf("سمفونیک"),
        isHighFrequency = false
    ),
    SearchableWord(
        id = "w_nazer",
        word = "ناظر",
        lessonId = 18,
        lessonTitle = "درس ۱۸ و نیایش: عظمت نگاه و نیایش الهی",
        sectionAndPage = "نیایش الهی • بند ۴ • جزوه ص ۳۳۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "نگرنده، بینا و مراقب اعمال بندگان", "چون تو ناظری چه گوییم", isBookContext = true),
            WordMeaning("معنی اداری و قانونی", "بازرس و کنترل‌کنندهٔ اجرای درست کار", "مهندس ناظر"),
            WordMeaning("معنی ادبی", "معطوف و اشاره‌کننده به موضوعی", "این بیت ناظر به داستان یوسف است")
        ),
        cognateRoot = "ریشه عربی: ن ظ ر",
        cognates = listOf("نظر", "منظر", "نظارت", "منظور", "نظریه"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_tehi",
        word = "تهی",
        lessonId = 18,
        lessonTitle = "درس ۱۸ و نیایش: عظمت نگاه و نیایش الهی",
        sectionAndPage = "نیایش الهی • بند ۲ • جزوه ص ۳۳۱",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "خالی و بی‌بهره (دست تهی مگردان = ناامید مکن)", "دست نیاز ما را از درگاه خود تهی مگردان", isBookContext = true),
            WordMeaning("معنی ادبی", "پوچ و بی‌محتوا یا خالی از حضور دیگری", "جای تهی و دل تهی از کینه"),
            WordMeaning("معنی ترکیبی", "ندار و فقیر (تهی‌دست)", "تهی‌دستی و قناعت")
        ),
        cognateRoot = "واژه اصیل فارسی (تُهی)",
        cognates = listOf("تهی‌دست", "تهی‌مایه", "تهی‌مغز"),
        isHighFrequency = true
    )
)
