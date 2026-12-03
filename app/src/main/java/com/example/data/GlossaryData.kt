package com.example.data

import com.example.model.SearchableWord
import com.example.model.WordMeaning

val searchableGlossaryBank: List<SearchableWord> = listOf(
    SearchableWord(
        id = "w_aflak",
        word = "افلاک",
        lessonId = 0,
        lessonTitle = "ستایش: به نام کردگار",
        sectionAndPage = "ستایش • بیت ۱ • جزوه ص ۲",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "جمع فَلَک؛ آسمان‌ها و سپهرها", "به نام کردگارِ هفت افلاک", isBookContext = true),
            WordMeaning("معنی ادبی و مجازی", "کل هستی، کیهان و کاینات (مجاز به علاقهٔ کلیت)", "برتر از افلاک و کاینات"),
            WordMeaning("معنی نجومی کهن", "مدارهای هفت‌گانهٔ سیارگان در نجوم قدیم", "افلاک هفت‌گانه")
        ),
        cognateRoot = "ریشه عربی: ف ل ک (فَلَک / افلاک)",
        cognates = listOf("فَلَک", "افلاک", "فلکی", "فلکیّات"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_fazl",
        word = "فضل",
        lessonId = 0,
        lessonTitle = "ستایش: به نام کردگار",
        sectionAndPage = "ستایش و درس ۸ • جزوه ص ۳ و ص ۱۵۹",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "لطف، احسان، بخشش و رحمت الهی", "الهی، فضل خود را یار ما کن", isBookContext = true),
            WordMeaning("معنی دوم (کارگاه ص ۱۵۹)", "دانش، کمال، هنر و برتری علمی", "اهل فضل و دانش"),
            WordMeaning("معنی سوم", "افزونی، زیادتی و باقی‌مانده", "فضل و برکت در کار")
        ),
        cognateRoot = "ریشه عربی: ف ض ل",
        cognates = listOf("فاضل", "فضیلت", "افضل", "تفضّل", "فضلا"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_forough",
        word = "فروغ",
        lessonId = 0,
        lessonTitle = "ستایش: به نام کردگار",
        sectionAndPage = "ستایش • بیت ۶ • جزوه ص ۷",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "روشنایی، پرتو و تابش نور", "فروغ رویت اندازی سوی خاک", isBookContext = true),
            WordMeaning("معنی ادبی", "تجلی جمال و شکوه معنوی", "فروغ حقیقت و ایمان"),
            WordMeaning("معنی کاربردی", "رونق، گرمی و درخشندگی", "فروغ محفل ادبی")
        ),
        cognateRoot = "ریشه کهن فارسی (فُروغ)",
        cognates = listOf("فروزان", "فروزنده", "برافروختن", "پرفروغ"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_marake",
        word = "معرکه",
        lessonId = 1,
        lessonTitle = "درس ۱: چشمه",
        sectionAndPage = "درس ۱ • بیت ۳ • جزوه ص ۱۴",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "میدان کارزار، صحنهٔ نبرد و رقابت", "گفت در این معرکه یکتا منم", isBookContext = true),
            WordMeaning("معنی ادبی", "پهنهٔ نمایش و خودنمایی", "در معرکهٔ روزگار"),
            WordMeaning("معنی اصطلاحی", "میدان گرد آمدن مردم برای تماشا یا سخنوری", "معرکه‌گیری در میدان")
        ),
        cognateRoot = "ریشه عربی: ع ر ک",
        cognates = listOf("معرکه", "معرکه‌گیر", "عرایک"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_khajali",
        word = "خجلی",
        lessonId = 1,
        lessonTitle = "درس ۱: چشمه",
        sectionAndPage = "درس ۱ • بیت ۷ • جزوه ص ۱۷",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "شرمندگی و خجالت‌زدگی", "از خجلی سر به گریبان برد", isBookContext = true),
            WordMeaning("معنی ادبی", "سرافکندگی و حیا در برابر بزرگ‌تر", "خجالت و خجلت"),
            WordMeaning("معنی کاربردی", "کم آوردن و شرمسار شدن در مقایسه", "خجلی در برابر دریا")
        ),
        cognateRoot = "ریشه عربی: خ ج ل + پسوند مصدرساز «ی»",
        cognates = listOf("خَجِل", "خجالت", "خَجلت", "خجل‌زده"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_piraye",
        word = "پیرایه",
        lessonId = 1,
        lessonTitle = "درس ۱: چشمه",
        sectionAndPage = "درس ۱ و گنج حکمت • جزوه ص ۱۸ و ۲۹",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "زینت، آرایش و زیبایی", "باغ ز من صاحب پیرایه شد", isBookContext = true),
            WordMeaning("معنی در گنج حکمت", "نیکویی و آراستگی درونی به عقل («پیرایهٔ خرد»)", "خرد پیرایهٔ جان است"),
            WordMeaning("معنی ادبی", "تکلف و شاخ و برگ اضافی در سخن یا لباس", "سخن بی‌پیرایه و ساده")
        ),
        cognateRoot = "ریشه فارسی: پیراستن / پیرا",
        cognates = listOf("پیراستن", "پیرایش", "آراسته و پیراسته", "بی‌پیرایه"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_varte",
        word = "ورطه",
        lessonId = 1,
        lessonTitle = "درس ۱: چشمه",
        sectionAndPage = "درس ۱ • بیت ۱۶ • جزوه ص ۲۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "جای تنگ و هولناک، مهلکه و گرداب", "خواست کز آن ورطه قدم در کشد", isBookContext = true),
            WordMeaning("معنی ادبی", "چاه، گودال عمیق و زمین باتلاقی", "ورطهٔ دریای طوفانی"),
            WordMeaning("معنی اصطلاحی", "گرفتاری سخت و خطر بزرگ", "افتادن در ورطهٔ نادانی")
        ),
        cognateRoot = "ریشه عربی: و ر ط",
        cognates = listOf("تورّط", "ورطات"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_hazem",
        word = "حازم",
        lessonId = 1,
        lessonTitle = "درس ۱: چشمه",
        sectionAndPage = "گنج حکمت پیرایه خرد • جزوه ص ۲۹",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "دوراندیش، آینده‌نگر و بااحتیاط", "ماهی حازم توقف نکرد", isBookContext = true),
            WordMeaning("معنی ادبی", "استواررای و عاقبت‌اندیش", "مرد حازم در تدبیر امور"),
            WordMeaning("معنی اصطلاحی", "کسی که پیش از حادثه چاره می‌اندیشد", "حزم و احتیاط به خرج دادن")
        ),
        cognateRoot = "ریشه عربی: ح ز م",
        cognates = listOf("حزم", "احتزام", "احزم", "حازم"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_timar",
        word = "تیمار",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند اول قابوس‌نامه • جزوه ص ۴۳",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "غمخواری، دلسوزی و توجه و رسیدگی", "به آن کس گوی که او تیمار غم و شادی تو دارد", isBookContext = true),
            WordMeaning("معنی ادبی کهن", "غم، اندوه و پرستاری از بیمار", "تیمار داشتن و پرستاری"),
            WordMeaning("معنی کاربردی امروز", "مراقبت و رسیدگی (مانند تیمار درختان یا حیوانات)", "تیمارستان / تیمارگری")
        ),
        cognateRoot = "ریشه پهلوی و فارسی کهن (تیمار)",
        cognates = listOf("تیماردار", "تیمارگر", "بی‌تیمار", "تیمارستان"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_miasaa",
        word = "میاسا",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند اول قابوس‌نامه • جزوه ص ۴۳",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "خسته مشو، توقف مکن، دست از تلاش نکش", "تا توانی از نیکی کردن میاسا", isBookContext = true),
            WordMeaning("معنی لغوی", "استراحت و آسودگی نگزین (نهی از آسودن)", "شب و روز میاسای"),
            WordMeaning("معنی اصطلاحی", "تنبلی و کاهلی را رها کن", "در کار خیر لحظه‌ای میاسا")
        ),
        cognateRoot = "بن فارسی: آسودن / آسا (م + یاسا)",
        cognates = listOf("آسودن", "آسایش", "آسوده", "بی‌آسایش"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_mostaghni",
        word = "مستغنی",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند اول قابوس‌نامه • جزوه ص ۴۴",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "بی‌نیاز (کسی که نیاز به قاضی و داور ندارد)", "از داور مستغنی باشد", isBookContext = true),
            WordMeaning("معنی لغوی", "ثروتمند و توانگر", "مستغنی و قانع به داشته‌ها"),
            WordMeaning("معنی عرفانی و ادبی", "بی‌اعتنا به دنیا در سایهٔ استغنای طبع", "غنای نفس")
        ),
        cognateRoot = "ریشه عربی: غ ن ی",
        cognates = listOf("غَنی", "غنا", "استغنا", "مُغنی", "اغنیا"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_mahal",
        word = "محال",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند دوم قابوس‌نامه • جزوه ص ۴۵",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "سخن بیهوده، یاوه، باطل و اتفاق ناچیز", "به هر محالی از حال و نهاد خویش بنگردی", isBookContext = true),
            WordMeaning("معنی فلسفی/منطقی", "ناممکن و نشدنی", "جمع دو ضد محال است"),
            WordMeaning("معنی ادبی", "دگرگون‌شده و منحرف از حال راستین", "کار محال و بی‌اساس")
        ),
        cognateRoot = "ریشه عربی: ح و ل",
        cognates = listOf("حال", "تحوّل", "احوال", "حواله", "استحاله"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_qerabat",
        word = "قرابت",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند سوم • جزوه ص ۴۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "خویشاوندی، بستگان و خویشان", "خاصه قرابت خویش را حق‌شناس باش", isBookContext = true),
            WordMeaning("معنی لغوی", "نزدیکی معنوی یا نسبی", "قرابت فکری و فرهنگی"),
            WordMeaning("معنی حقوقی و فقهی", "نسبت خانوادگی (قرابت نسبی و سببی)", "ذوی‌القربی")
        ),
        cognateRoot = "ریشه عربی: ق ر ب",
        cognates = listOf("قریب", "تقرب", "قربان", "اقربا", "قُرب"),
        isHighFrequency = false
    ),
    SearchableWord(
        id = "w_moula",
        word = "مولَع",
        lessonId = 2,
        lessonTitle = "درس ۲: از آموختن، ننگ مدار",
        sectionAndPage = "درس ۲ • بند سوم قابوس‌نامه • جزوه ص ۴۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "بسیار شیفته، دلباخته و متعصب", "و لیکن به ایشان مولع مباش", isBookContext = true),
            WordMeaning("معنی لغوی", "حریص و آزمند در امری", "مولع به جمع مال یا سخن"),
            WordMeaning("معنی کاربردی", "دلبستگی افراطی که مانع دیدن عیب می‌شود", "مولع شدن به تعریف")
        ),
        cognateRoot = "ریشه عربی: و ل ع",
        cognates = listOf("وَلَع", "اولع"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_rafi",
        word = "رفیع",
        lessonId = 3,
        lessonTitle = "درس ۳: پاسداری از حقیقت",
        sectionAndPage = "درس ۳ • شعر سپید گرمارودی • جزوه ص ۶۳",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "بلندمرتبه، ارجمند و والاست", "هیچ گودالی چنین رفیع ندیده بودم", isBookContext = true),
            WordMeaning("معنی لغوی", "مرتفع، بلند از نظر مکان", "قصر رفیع و بلند"),
            WordMeaning("معنی ادبی", "دارای شأن و منزلت معنوی عظیم", "شرف المکان بالمکین")
        ),
        cognateRoot = "ریشه عربی: ر ف ع",
        cognates = listOf("رفع", "ترفیع", "مرتفع", "رفعت"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_mohje",
        word = "مُهجه",
        lessonId = 3,
        lessonTitle = "درس ۳: پاسداری از حقیقت",
        sectionAndPage = "درس ۳ • کارگاه و تحلیل اربعین • جزوه ص ۷۳",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "جان، روح و خونِ دل", "و بذل مهجته فیک لیستنقذ عبادک...", isBookContext = true),
            WordMeaning("معنی ادبی", "خونِ قلب و عزیزترین سرمایهٔ حیات", "مهجهٔ جان نثار کردن"),
            WordMeaning("معنی کاربردی در عرفان", "نفس پاک و خالص انسان", "بذل مهجه در راه حق")
        ),
        cognateRoot = "ریشه عربی: م هـ ج",
        cognates = listOf("مُهَج (جمع مهجه)"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_boum",
        word = "بوم",
        lessonId = 5,
        lessonTitle = "درس ۵: بیداد ظالمان",
        sectionAndPage = "درس ۵، درس ۹ و درس ۱۳ • جزوه ص ۷۸، ۱۶۵ و ۲۶۸",
        meanings = listOf(
            WordMeaning("معنی متنی درس ۵", "جغد (پرندهٔ شوم و نشانهٔ ویرانی در شعر قدیم)", "وین بوم محنت از پی آن تا کند خراب", isBookContext = true),
            WordMeaning("معنی دوم (درس ۱۳)", "سرزمین، دیار و اقلیم", "در این بوم جاوید نام‌آورند"),
            WordMeaning("معنی سوم (درس ۹)", "پارچه و صفحهٔ سفید نقاشی", "لکه نور روی بوم نقاشی")
        ),
        cognateRoot = "واژه دولفظی / چندمعنایی فارسی",
        cognates = listOf("مرز و بوم", "بوم‌شناسی", "بومی"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_jour",
        word = "جَور",
        lessonId = 5,
        lessonTitle = "درس ۵: بیداد ظالمان",
        sectionAndPage = "درس ۵ • بیت ۹ سیف فرغانی • جزوه ص ۸۵",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "ستم، بیدادگری و ظلم", "بر تیر جورتان ز تحمل سپر کنیم", isBookContext = true),
            WordMeaning("معنی ادبی", "بی‌مهری و جفای معشوق در غزل", "جور رقیب و جفای یار"),
            WordMeaning("معنی اجتماعی", "تعدی به حقوق مردم", "رفع جور و ستم")
        ),
        cognateRoot = "ریشه عربی: ج و ر (جور به فتح جیم ≠ جور به ضم/مخفف)",
        cognates = listOf("جائر", "جور و جفا"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_saba",
        word = "صبا",
        lessonId = 6,
        lessonTitle = "درس ۶: مهر و وفا",
        sectionAndPage = "درس ۶ • بیت ۵ و ۸ حافظ • جزوه ص ۱۱۵ و ۱۱۸",
        meanings = listOf(
            WordMeaning("معنی متنی درس", "نسیم ملایم سحرگاهی از سوی شرق", "صبا بر آن سر زلف ار دل مرا بینی", isBookContext = true),
            WordMeaning("معنی ادبی", "پیک و پیام‌رسان عاشقان در ادب فارسی", "به‌یادگار نسیم صبا نگه دارد"),
            WordMeaning("معنی اصطلاحی", "نام یکی از دستگاه‌های اصیل و ردیف‌های موسیقی ایرانی", "آواز ابوعطا و صبا")
        ),
        cognateRoot = "ریشه عربی: ص ب و",
        cognates = listOf("باد صبا", "نغمه‌پرداز صبا"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_hoqqe",
        word = "حقّه",
        lessonId = 6,
        lessonTitle = "درس ۶: مهر و وفا",
        sectionAndPage = "درس ۶ • گنج حکمت حقّهٔ راز • جزوه ص ۱۱۹",
        meanings = listOf(
            WordMeaning("معنی متنی کهن", "صندوقچهٔ کوچک یا ظرف دربستهٔ چوبی و عاجی", "حقّه‌ای سربسته پیش وی بنهاد", isBookContext = true),
            WordMeaning("معنی امروزی (تحول معنایی)", "فریب، نیرنگ، ترفند و کلک", "حقّه‌بازی کردن"),
            WordMeaning("معنی تاریخی", "مُهر یا کوزهٔ کوچک سرمهرشده در دربار", "حقّهٔ جواهرات")
        ),
        cognateRoot = "ریشه عربی: ح ق ق",
        cognates = listOf("حقّه", "حقّه‌باز", "محقّق"),
        isHighFrequency = true
    ),
    SearchableWord(
        id = "w_souda",
        word = "سودا",
        lessonId = 6,
        lessonTitle = "درس ۶: مهر و وفا",
        sectionAndPage = "درس ۶ (گنج حکمت) و درس ۷ • جزوه ص ۱۱۹ و ۱۳۶",
        meanings = listOf(
            WordMeaning("معنی متنی درس ۶", "آرزو، خیال و هوس درونی", "مرا از این سرّی و سودایی در دل است", isBookContext = true),
            WordMeaning("معنی در درس ۷", "عشق و شیدایی («دل سودایی» سعدی)", "وقتی دل سودایی می‌رفت به بستان‌ها"),
            WordMeaning("معنی سوم (هم‌آوا/اقتصادی)", "معامله، خرید و فروش و دادوستد", "سوداگران بازار")
        ),
        cognateRoot = "ریشه عربی/فارسی: س و د",
        cognates = listOf("سودایی", "سوداگر", "سودازده"),
        isHighFrequency = true
    )
)
