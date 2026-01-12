package com.spanish.english.learn.spanish.utils

import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.model.TranslatorLanguage

object AppLanguages {
    val langNamesForSimple: ArrayList<TranslatorLanguage> = arrayListOf(
        TranslatorLanguage("Afrikaans", "", "af", "af-ZA", 0, R.drawable.lang_af_flag, false),
        TranslatorLanguage("Albanian ", "(shqiptare)", "sq", "", 1, R.drawable.lang_sq_flag, false),
        TranslatorLanguage("Amharic  ", "(አማርኛ)", "am", "", 2, R.drawable.lang_am_flag, false),
        TranslatorLanguage("Arabic ", "(عربي)", "ar", "ar-SA", 3, R.drawable.lang_ar_flag, false),
        TranslatorLanguage("Armenian ", "(հայերեն)", "hy", "", 4, R.drawable.lang_hy_flag, false),
        TranslatorLanguage(
            "Azerbaijani",
            " (Azərbaycan)",
            "az",
            "",
            5,
            R.drawable.lang_az_flag,
            false
        ),
        TranslatorLanguage("Basque", " (euskara)", "eu", "", 6, R.drawable.lang_eu_flag, false),
        TranslatorLanguage(
            "Belarusian",
            " (беларускі)",
            "be",
            "",
            7,
            R.drawable.lang_be_flag,
            false
        ),
        TranslatorLanguage("Bengali", " (বাংলা)", "bn", "bn-BD", 8, R.drawable.lang_bn_flag, false),
        TranslatorLanguage("Bosnian", " (bosanski)", "bs", "", 9, R.drawable.lang_bs_flag, false),
        TranslatorLanguage(
            "Bulgarian",
            " (български)",
            "bg",
            "bg-BG",
            10,
            R.drawable.lang_bg_flag,
            false
        ),
        TranslatorLanguage(
            "Catalan",
            " (català)",
            "ca",
            "ca-ES",
            11,
            R.drawable.lang_ca_flag,
            false
        ),
        TranslatorLanguage("Cebuano", "", "ceb", "", 12, R.drawable.lang_ceb_flag, false),
        TranslatorLanguage("Chichewa", "", "ny", "", 13, R.drawable.lang_ny_flag, false),
        TranslatorLanguage(
            "Chinese ",
            "(中国人)",
            "zh-CN",
            "cmn-Hans-CN",
            14,
            R.drawable.lang_zh_tw_flag,
            false
        ),
        TranslatorLanguage(
            "Chinese ",
            "(中國人)",
            "zh-TW",
            "cmn-Hant-TW",
            15,
            R.drawable.lang_zh_tw_flag,
            false
        ),
        TranslatorLanguage("Corsican ", "(Corsu)", "co", "", 16, R.drawable.lang_co_flag, false),
        TranslatorLanguage(
            "Croatian ",
            "(Hrvatski)",
            "hr",
            "hr-HR",
            17,
            R.drawable.lang_hr_flag,
            false
        ),
        TranslatorLanguage(
            "Czech ",
            "(čeština)",
            "cs",
            "cs-CZ",
            18,
            R.drawable.lang_cs_flag,
            false
        ),
        TranslatorLanguage("Danish", "(dansk)", "da", "da-DK", 19, R.drawable.lang_da_flag, false),
        TranslatorLanguage(
            "Dutch",
            " (Nederlands)",
            "nl",
            "nl-NL",
            20,
            R.drawable.lang_nl_flag,
            false
        ),
        TranslatorLanguage("English", "", "en", "en-US", 21, R.drawable.lang_en_flag, false),
        TranslatorLanguage("Esperanto", "", "eo", "", 22, R.drawable.lang_eo_flag, false),
        TranslatorLanguage(
            "Estonian ",
            "(eesti keel)",
            "et",
            "",
            23,
            R.drawable.lang_et_flag,
            false
        ),
        TranslatorLanguage("Filipino", "", "tl", "fil-PH", 24, R.drawable.lang_tl_flag, false),
        TranslatorLanguage(
            "Finnish ",
            "(Suomalainen)",
            "fi",
            "fi-FI",
            25,
            R.drawable.lang_fi_flag,
            false
        ),
        TranslatorLanguage(
            "French",
            " (Français)",
            "fr",
            "fr-FR",
            26,
            R.drawable.lang_fr_flag,
            false
        ),
        TranslatorLanguage("Frisian", " (Frysk)", "fy", "", 27, R.drawable.lang_fy_flag, false),
        TranslatorLanguage("Galician", " (galego)", "gl", "", 28, R.drawable.lang_gl_flag, false),
        TranslatorLanguage(
            "Georgian ",
            "(ქართული)",
            "ka",
            "ka-GE",
            29,
            R.drawable.lang_ka_flag,
            false
        ),
        TranslatorLanguage(
            "German ",
            "(Deutsch)",
            "de",
            "de-DE",
            30,
            R.drawable.lang_de_flag,
            false
        ),
        TranslatorLanguage(
            "Greek ",
            "(Ελληνικά)",
            "el",
            "el-GR",
            31,
            R.drawable.lang_el_flag,
            false
        ),
        TranslatorLanguage(
            "Gujarati",
            " (ગુજરાતી)",
            "gu",
            "gu-IN",
            32,
            R.drawable.lang_gu_flag,
            false
        ),
        TranslatorLanguage(
            "Haitian Creole ",
            "(Kreyòl ayisyen)",
            "ht",
            "",
            33,
            R.drawable.lang_ht_flag,
            false
        ),
        TranslatorLanguage("Hausa", "", "ha", "", 34, R.drawable.lang_ha_flag, false),
        TranslatorLanguage(
            "Hawaiian ",
            "(ʻŌlelo Hawaiʻi)",
            "haw",
            "",
            35,
            R.drawable.lang_haw_flag,
            false
        ),
        TranslatorLanguage(
            "Hebrew",
            " (עִברִית)",
            "iw",
            "he-IL",
            36,
            R.drawable.lang_iw_flag,
            false
        ),
        TranslatorLanguage("Hindi", " (हिंदी)", "hi", "hi-IN", 37, R.drawable.lang_hi_flag, false),
        TranslatorLanguage("Hmong ", "(Hmoob)", "hmn", "", 38, R.drawable.lang_hmn_flag, false),
        TranslatorLanguage(
            "Hungarian",
            " (Magyar)",
            "hu",
            "hu-HU",
            39,
            R.drawable.lang_hu_flag,
            false
        ),
        TranslatorLanguage(
            "Icelandic ",
            "(íslenskur)",
            "is",
            "is-IS",
            40,
            R.drawable.lang_is_flag,
            false
        ),
        TranslatorLanguage("Igbo", "", "ig", "", 41, R.drawable.lang_ig_flag, false),
        TranslatorLanguage(
            "Indonesian ",
            "(bahasa Indonesia)",
            "id",
            "id-ID",
            42,
            R.drawable.lang_id_flag,
            false
        ),
        TranslatorLanguage("Irish ", "(Gaeilge)", "ga", "", 43, R.drawable.lang_ga_flag, false),
        TranslatorLanguage(
            "Italian ",
            "(Italiana)",
            "it",
            "it-IT",
            44,
            R.drawable.lang_it_flag,
            false
        ),
        TranslatorLanguage(
            "Japanese",
            " (日本)",
            "ja",
            "ja-JP",
            45,
            R.drawable.lang_ja_flag,
            false
        ),
        TranslatorLanguage(
            "Javanese",
            " (basa jawa)",
            "jw",
            "jv-ID",
            46,
            R.drawable.lang_jw_flag,
            false
        ),
        TranslatorLanguage(
            "Kannada",
            " (ಕನ್ನಡ)",
            "kn",
            "kn-IN",
            47,
            R.drawable.lang_kn_flag,
            false
        ),
        TranslatorLanguage("Kazakh", " (қазақ)", "kk", "", 48, R.drawable.lang_kk_flag, false),
        TranslatorLanguage("Khmer", " (ខ្មែរ)", "km", "km-KH", 49, R.drawable.lang_km_flag, false),
        TranslatorLanguage(
            "Kinyarwanda ",
            "(Kinyarwanda)",
            "rw",
            "",
            50,
            R.drawable.lang_rw_flag,
            false
        ),
        TranslatorLanguage("Korean", " (한국인)", "ko", "ko-KR", 51, R.drawable.lang_ko_flag, false),
        TranslatorLanguage("Kurdish", " (Kurdî)", "ku", "", 52, R.drawable.lang_ku_flag, false),
        TranslatorLanguage("Kyrgyz ", "(Кыргызча)", "ky", "", 53, R.drawable.lang_ky_flag, false),
        TranslatorLanguage("Lao ", "(ພາສາລາວ)", "lo", "", 54, R.drawable.lang_lo_flag, false),
        TranslatorLanguage("Latin ", "(Latinus)", "la", "", 55, R.drawable.lang_la_flag, false),
        TranslatorLanguage(
            "Latvian ",
            "(latviski)",
            "lv",
            "lv-LV",
            56,
            R.drawable.lang_lv_flag,
            false
        ),
        TranslatorLanguage(
            "Lithuanian",
            " (lietuvių)",
            "lt",
            "",
            57,
            R.drawable.lang_lt_flag,
            false
        ),
        TranslatorLanguage(
            "Luxembourgish ",
            "(lëtzebuergesch)",
            "lb",
            "",
            58,
            R.drawable.lang_lb_flag,
            false
        ),
        TranslatorLanguage(
            "Macedonian ",
            "(македонски)",
            "mk",
            "",
            59,
            R.drawable.lang_mk_flag,
            false
        ),
        TranslatorLanguage("Malagasy", "", "mg", "", 60, R.drawable.lang_mg_flag, false),
        TranslatorLanguage("Malay ", "(Melayu)", "ms", "ms-MY", 61, R.drawable.lang_ms_flag, false),
        TranslatorLanguage(
            "Malayalam",
            " (മലയാളം)",
            "ml",
            "ml-IN",
            62,
            R.drawable.lang_ml_flag,
            false
        ),
        TranslatorLanguage("Maltese", " (Malti)", "mt", "", 63, R.drawable.lang_mt_flag, false),
        TranslatorLanguage("Maori", " (Maori)", "mi", "", 64, R.drawable.lang_mi_flag, false),
        TranslatorLanguage(
            "Marathi ",
            "(मराठी)",
            "mr",
            "mr-IN",
            65,
            R.drawable.lang_mr_flag,
            false
        ),
        TranslatorLanguage("Mongolian ", "(Монгол)", "mn", "", 66, R.drawable.lang_mn_flag, false),
        TranslatorLanguage("Myanmar", " (မြန်မာ)", "my", "", 67, R.drawable.lang_my_flag, false),
        TranslatorLanguage(
            "Nepali ",
            "(नेपाली)",
            "ne",
            "ne-NP",
            68,
            R.drawable.lang_ne_flag,
            false
        ),
        TranslatorLanguage(
            "Norwegian ",
            "(norsk)",
            "no",
            "nb-NO",
            69,
            R.drawable.lang_no_flag,
            false
        ),
        TranslatorLanguage(
            "Odia",
            " (ଓଡିଆ)",
            "or",
            "",
            70,
            R.drawable.lang_or_flag,
            false
        ), //change
        TranslatorLanguage("Pashto ", "(پښتو)", "ps", "", 71, R.drawable.lang_ps_flag, false),
        TranslatorLanguage("Persian", " (فارسی)", "fa", "", 72, R.drawable.lang_fa_flag, false),
        TranslatorLanguage(
            "Polish ",
            "(Polski)",
            "pl",
            "pl-PL",
            73,
            R.drawable.lang_pl_flag,
            false
        ),
        TranslatorLanguage(
            "Portuguese ",
            "(Português)",
            "pt",
            "pt-PT",
            74,
            R.drawable.lang_pt_flag,
            false
        ),
        TranslatorLanguage("Punjabi ", "(ਪੰਜਾਬੀ)", "pa", "", 75, R.drawable.lang_pa_flag, false),
        TranslatorLanguage(
            "Romanian ",
            "(Română)",
            "ro",
            "ro-RO",
            76,
            R.drawable.lang_ro_flag,
            false
        ),
        TranslatorLanguage(
            "Russian ",
            "(Русский)",
            "ru",
            "ru-RU",
            77,
            R.drawable.lang_ru_flag,
            false
        ),
        TranslatorLanguage("Samoan ", "(Samoa)", "sm", "", 78, R.drawable.lang_sm_flag, false),
        TranslatorLanguage(
            "Scots Gaelic ",
            "(Gàidhlig na h-Alba)",
            "gd",
            "",
            79,
            R.drawable.lang_gd_flag,
            false
        ),
        TranslatorLanguage(
            "Serbian",
            " (Српски)",
            "sr",
            "sr-RS",
            80,
            R.drawable.lang_sr_flag,
            false
        ),
        TranslatorLanguage("Sesotho", "", "st", "", 81, R.drawable.lang_st_flag, false),
        TranslatorLanguage("Shona", "", "sn", "", 82, R.drawable.lang_sn_flag, false),
        TranslatorLanguage("Sindhi ", "(سنڌي)", "sd", "", 83, R.drawable.lang_sd_flag, false),
        TranslatorLanguage(
            "Sinhala",
            " (සිංහල)",
            "si",
            "si-LK",
            84,
            R.drawable.lang_ta_flag,
            false
        ),
        TranslatorLanguage(
            "Slovak ",
            "(slovenský)",
            "sk",
            "sk-SK",
            85,
            R.drawable.lang_sk_flag,
            false
        ),
        TranslatorLanguage(
            "Slovenian",
            " (Slovenščina)",
            "sl",
            "",
            86,
            R.drawable.lang_sl_flag,
            false
        ),
        TranslatorLanguage("Somali", " (Soomaali)", "so", "", 87, R.drawable.lang_so_flag, false),
        TranslatorLanguage(
            "Spanish ",
            "(Española)",
            "es",
            "es-ES",
            88,
            R.drawable.lang_es_flag,
            false
        ),
        TranslatorLanguage(
            "Sundanese ",
            "(basa Sunda)",
            "su",
            "su-ID",
            89,
            R.drawable.lang_jw_flag,
            false
        ),
        TranslatorLanguage(
            "Swahili ",
            "(kiswahili)",
            "sw",
            "sw-TZ",
            90,
            R.drawable.lang_sw_flag,
            false
        ),
        TranslatorLanguage(
            "Swedish ",
            "(svenska)",
            "sv",
            "sv-SE",
            91,
            R.drawable.lang_sv_flag,
            false
        ),
        TranslatorLanguage("Tajik", " (тоҷикӣ)", "tg", "", 92, R.drawable.lang_tg_flag, false),
        TranslatorLanguage("Tamil", " (தமிழ்)", "ta", "ta-IN", 93, R.drawable.lang_ta_flag, false),
        TranslatorLanguage(
            "Tatar",
            " (Татар)",
            "tt",
            "",
            94,
            R.drawable.lang_tt_flag,
            false
        ), //change
        TranslatorLanguage(
            "Telugu",
            " (తెలుగు)",
            "te",
            "te-IN",
            95,
            R.drawable.lang_te_flag,
            false
        ),
        TranslatorLanguage("Thai ", "(แบบไทย)", "th", "th-TH", 96, R.drawable.lang_th_flag, false),
        TranslatorLanguage(
            "Turkish ",
            "(Türkçe)",
            "tr",
            "tr-TR",
            97,
            R.drawable.lang_tr_flag,
            false
        ),
        TranslatorLanguage(
            "Turkmen",
            " (Türkmenler)",
            "tk",
            "",
            98,
            R.drawable.lang_tk_flag,
            false
        ), //change
        TranslatorLanguage(
            "Ukrainian ",
            "(українська)",
            "uk",
            "uk-UA",
            99,
            R.drawable.lang_uk_flag,
            false
        ),
        TranslatorLanguage("Urdu ", "(اردو)", "ur", "ur-PK", 100, R.drawable.lang_ur_flag, false),
        TranslatorLanguage(
            "Uyghur",
            " (ئۇيغۇر)",
            "ug",
            "",
            101,
            R.drawable.lang_zh_tw_flag,
            false
        ), //change
        TranslatorLanguage("Uzbek ", "(o'zbek)", "uz", "", 102, R.drawable.lang_uz_flag, false),
        TranslatorLanguage(
            "Vietnamese ",
            "(Tiếng Việt)",
            "vi",
            "vi-VN",
            103,
            R.drawable.lang_vi_flag,
            false
        ),
        TranslatorLanguage("Welsh ", "(Cymraeg)", "cy", "", 104, R.drawable.lang_cy_flag, false),
        TranslatorLanguage("Xhosa", " (isiXhosa)", "xh", "", 105, R.drawable.lang_af_flag, false),
        TranslatorLanguage("Yiddish ", "(יידיש)", "yi", "", 106, R.drawable.lang_yi_flag, false),
        TranslatorLanguage("Yoruba", "", "yo", "", 107, R.drawable.lang_yo_flag, false),
        TranslatorLanguage("Zulu", "", "zu", "", 108, R.drawable.lang_af_flag, false)
    )
}