package com.example.data.model

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}

enum class PortalLanguage(
    val code: String,
    val shortLabel: String,
    val nativeName: String,
    val flag: String,
    val isRtl: Boolean = false
) {
    UK("uk", "UA", "Українська", "🇺🇦"),
    DE("de", "DE", "Deutsch", "🇩🇪"),
    EN("en", "EN", "English", "🇬🇧"),
    HE("he", "HE", "עברית", "🇮🇱", isRtl = true),
    FR("fr", "FR", "Français", "🇫🇷"),
    RU("ru", "RU", "Русский", "🌐");

    companion object {
        fun fromCode(code: String): PortalLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UK
    }
}

enum class DealCategory(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    ALL("Alle", "Усе на шару", "All Deals", "הכל", "Tout", "Все"),
    GRATISPROBEN("Gratisproben", "Пробники за так", "Free Samples", "דוגמיות חינם", "Échantillons", "Пробники"),
    GEWINNSPIELE("Gewinnspiele", "Розіграші призів", "Giveaways", "הגרלות ופרסים", "Concours", "Розыгрыши"),
    PRODUKTTESTS("Produkttests", "Тест-драйв", "Product Tests", "בדיקות מוצר", "Tests produits", "Тесты"),
    GUTSCHEINE("Gutscheine", "Промокоди", "Coupons", "קופונים", "Codes promo", "Промокоды");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): DealCategory =
            entries.firstOrNull { it.name == name } ?: GRATISPROBEN

        val editableCategories: List<DealCategory> =
            listOf(GRATISPROBEN, GEWINNSPIELE, PRODUKTTESTS, GUTSCHEINE)
    }
}

enum class DealBadge(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    HOT("HOT", "ВОГОНЬ", "HOT", "לוהט", "CHAUD", "ХИТ"),
    GRATIS("GRATIS", "НА ШАРУ", "FREE", "חינם", "GRATUIT", "БЕСПЛАТНО"),
    NEU("NEU", "СВІЖАК", "NEW", "חדש", "NOUVEAU", "НОВОЕ"),
    TOP("TOP", "ТОПЧИК", "TOP", "מוביל", "TOP", "ТОП"),
    NONE("", "", "", "", "", "");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): DealBadge =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class AdType(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    IMAGE_BANNER(
        "Bild-Banner",
        "Картинка-банер",
        "Image Banner",
        "באנר תמונה",
        "Bannière image",
        "Картинка-баннер"
    ),
    TEXT_AD(
        "Text-Anzeige",
        "Текстова реклама",
        "Text Ad",
        "מודעת טקסט",
        "Annonce texte",
        "Текстовая реклама"
    ),
    HTML_CODE(
        "HTML-Code (DE/Web)",
        "HTML-код (DE/Web)",
        "HTML Code",
        "קוד HTML",
        "Code HTML",
        "HTML-код рекламы"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): AdType =
            entries.firstOrNull { it.name == name } ?: IMAGE_BANNER
    }
}

enum class AdPlacementSlot(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    HEADER_BANNER(
        "Top-Banner (Startseite)",
        "Верхній банер (Головна)",
        "Top Banner (Home)",
        "באנר עליון",
        "Bannière haut",
        "Верхний баннер"
    ),
    FEED_INLINE(
        "Im Feed (Zwischen Deals)",
        "У стрічці (Між акціями)",
        "In Feed (Between Deals)",
        "בפיד (בין מבצעים)",
        "Dans le fil",
        "В ленте (Между акциями)"
    ),
    DETAIL_BOTTOM(
        "Detailseite Unten",
        "Внизу сторінки акції",
        "Deal Detail Bottom",
        "תחתית דף מבצע",
        "Bas de page offre",
        "Внизу страницы акции"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): AdPlacementSlot =
            entries.firstOrNull { it.name == name } ?: FEED_INLINE
    }
}
