package com.example.data.model

enum class PortalLanguage(val code: String, val label: String) {
    DE("de", "DE"),
    RU("ru", "RU");

    companion object {
        fun fromCode(code: String): PortalLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DE
    }
}

enum class DealCategory(val labelDe: String, val labelRu: String) {
    ALL("Alle", "Все"),
    GRATISPROBEN("Gratisproben", "Пробники"),
    GEWINNSPIELE("Gewinnspiele", "Розыгрыши"),
    PRODUKTTESTS("Produkttests", "Тесты"),
    GUTSCHEINE("Gutscheine", "Промокоды");

    fun label(lang: PortalLanguage): String =
        if (lang == PortalLanguage.DE) labelDe else labelRu

    companion object {
        fun fromName(name: String): DealCategory =
            entries.firstOrNull { it.name == name } ?: GRATISPROBEN

        val editableCategories: List<DealCategory> =
            listOf(GRATISPROBEN, GEWINNSPIELE, PRODUKTTESTS, GUTSCHEINE)
    }
}

enum class DealBadge(val labelDe: String, val labelRu: String) {
    HOT("HOT", "ХИТ"),
    GRATIS("GRATIS", "БЕСПЛАТНО"),
    NEU("NEU", "НОВОЕ"),
    TOP("TOP", "ТОП"),
    NONE("", "");

    fun label(lang: PortalLanguage): String =
        if (lang == PortalLanguage.DE) labelDe else labelRu

    companion object {
        fun fromName(name: String): DealBadge =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class AdType(val labelDe: String, val labelRu: String) {
    IMAGE_BANNER("Bild-Banner", "Картинка-баннер"),
    HTML_CODE("HTML-Code (DE/Web)", "HTML-код рекламы");

    fun label(lang: PortalLanguage): String =
        if (lang == PortalLanguage.DE) labelDe else labelRu

    companion object {
        fun fromName(name: String): AdType =
            entries.firstOrNull { it.name == name } ?: IMAGE_BANNER
    }
}

enum class AdPlacementSlot(val labelDe: String, val labelRu: String) {
    HEADER_BANNER("Top-Banner (Startseite)", "Верхний баннер (Главная)"),
    FEED_INLINE("Im Feed (Zwischen Deals)", "В ленте (Между акциями)"),
    DETAIL_BOTTOM("Detailseite Unten", "Внизу страницы акции");

    fun label(lang: PortalLanguage): String =
        if (lang == PortalLanguage.DE) labelDe else labelRu

    companion object {
        fun fromName(name: String): AdPlacementSlot =
            entries.firstOrNull { it.name == name } ?: FEED_INLINE
    }
}
