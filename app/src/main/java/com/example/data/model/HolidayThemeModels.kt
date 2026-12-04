package com.example.data.model

import com.example.ui.PortalText
import java.util.Calendar

const val HOLIDAY_MODE_AUTO = "AUTO"

enum class HolidayTheme(
    val code: String,
    val badgeEmoji: String
) {
    NONE("NONE", "✨"),
    ST_NICHOLAS("ST_NICHOLAS", "🎅🎁"),
    CHRISTMAS("CHRISTMAS", "🎄⭐"),
    NEW_YEAR("NEW_YEAR", "🎆🥂"),
    VALENTINE("VALENTINE", "💘🌹"),
    EASTER("EASTER", "🐣🌷"),
    UKRAINE_DAY("UKRAINE_DAY", "🇺🇦🌾"),
    HALLOWEEN("HALLOWEEN", "🎃🕯️");

    fun title(language: PortalLanguage): String = when (this) {
        NONE -> PortalText.tr(language, "Звичайний режим", "Standard", "Standard", "רגיל", "Standard", "Обычный режим")
        ST_NICHOLAS -> PortalText.tr(
            language,
            uk = "Святий Миколай",
            de = "Nikolaustag",
            en = "St. Nicholas Day",
            he = "יום ניקולאס הקדוש",
            fr = "Saint-Nicolas",
            ru = "Святой Николай"
        )
        CHRISTMAS -> PortalText.tr(
            language,
            uk = "Різдво Христове",
            de = "Weihnachten",
            en = "Christmas",
            he = "חג המולד",
            fr = "Noël",
            ru = "Рождество"
        )
        NEW_YEAR -> PortalText.tr(
            language,
            uk = "Новий Рік",
            de = "Neujahr",
            en = "New Year",
            he = "שנה חדשה",
            fr = "Nouvel An",
            ru = "Новый год"
        )
        VALENTINE -> PortalText.tr(
            language,
            uk = "День закоханих",
            de = "Valentinstag",
            en = "Valentine's Day",
            he = "יום האהבה",
            fr = "Saint-Valentin",
            ru = "День влюблённых"
        )
        EASTER -> PortalText.tr(
            language,
            uk = "Великдень і Весна",
            de = "Ostern & Frühling",
            en = "Easter & Spring",
            he = "פסחא ואביב",
            fr = "Pâques & Printemps",
            ru = "Пасха и Весна"
        )
        UKRAINE_DAY -> PortalText.tr(
            language,
            uk = "День Незалежності України",
            de = "Unabhängigkeitstag der Ukraine",
            en = "Ukraine Independence Day",
            he = "יום העצמאות של אוקראינה",
            fr = "Fête de l'Indépendance d'Ukraine",
            ru = "День Независимости Украины"
        )
        HALLOWEEN -> PortalText.tr(
            language,
            uk = "Гелловін",
            de = "Halloween",
            en = "Halloween",
            he = "ליל כל הקדושים",
            fr = "Halloween",
            ru = "Хэллоуин"
        )
    }

    fun greetingBanner(language: PortalLanguage): String = when (this) {
        NONE -> ""
        ST_NICHOLAS -> PortalText.tr(
            language,
            uk = "Святий Миколай уже пакує шару під подушку — головне, щоб туди влізли всі промокоди та кава з бубликами!",
            de = "Der Nikolaus packt schon Gratis-Deals in die Stiefel — schnell Gutscheine abstauben!",
            en = "St. Nicholas is packing freebies under your pillow — grab every promo code before morning!",
            he = "ניקולאס הקדוש כבר אורז מתנות חינם מתחת לכרית — תפסו את כל הקופונים!",
            fr = "Saint-Nicolas prépare déjà des bons plans sous l'oreiller — attrapez les codes promo !",
            ru = "Святой Николай уже пакует халяву под подушку — главное, чтобы влезли все промокоды!"
        )
        CHRISTMAS -> PortalText.tr(
            language,
            uk = "Різдвяне диво поруч: зірка сяє, колядка лунає, а знижки на YaHalyava падають самі, як пухкий сніг!",
            de = "Weihnachtszauber auf YaHalyava: Festliche Deals und Rabatte rieseln wie frischer Schnee!",
            en = "Christmas magic is here: festive stars shine bright and fresh deals fall like snow!",
            he = "קסם חג המולד כבר כאן: כוכבים נוצצים ומבצעים חמים יורדים כמו שלג!",
            fr = "La magie de Noël est là : les étoiles brillent et les promos tombent comme la neige !",
            ru = "Рождественское чудо рядом: звезда сияет, а скидки на YaHalyava падают сами, как снег!"
        )
        NEW_YEAR -> PortalText.tr(
            language,
            uk = "З прийдешнім Новим Роком! Бажаємо, щоб у новому році ціни падали швидше за конфетті, а шара не закінчувалась!",
            de = "Frohes neues Jahr! Mögen die Preise schneller fallen als Konfetti und die Gratis-Deals nie enden!",
            en = "Happy New Year! May prices drop faster than confetti and freebies keep flowing all year!",
            he = "שנה טובה! שהמחירים ירדו מהר יותר מהקונפטי והמתנות לא ייגמרו לעולם!",
            fr = "Bonne année ! Que les prix tombent plus vite que les confettis et que les bons plans durent !",
            ru = "С Новым годом! Пусть в новом году цены падают быстрее конфетти, а халява не кончается!"
        )
        VALENTINE -> PortalText.tr(
            language,
            uk = "Кохання коханням, а безкоштовна кава та знижка 50% роблять серцебиття ще приємнішим!",
            de = "Liebe geht durch den Magen — und durch die besten Gratis-Deals des Tages!",
            en = "Love is in the air, and freebies make every heartbeat even sweeter!",
            he = "אהבה באוויר — ומתנות חינם עושות את הלב שמח עוד יותר!",
            fr = "L'amour est dans l'air — et les bons plans gratuits font battre le cœur plus vite !",
            ru = "Любовь любовью, а бесплатный кофе и скидки делают сердцебиение ещё приятнее!"
        )
        EASTER -> PortalText.tr(
            language,
            uk = "Весна розквітає! Смачної паски, сонячного настрою та найсвіжіших безкоштовних знахідок!",
            de = "Frühlingserwachen! Sonnige Grüße und die frischesten Gratis-Angebote der Saison!",
            en = "Spring is blooming! Wishing you warm sunshine and the freshest freebies!",
            he = "האביב פורח! שמש חמימה והפתעות חינמיות טריות במיוחד בשבילכם!",
            fr = "Le printemps fleurit ! Du soleil et les meilleurs bons plans gratuits de la saison !",
            ru = "Весна расцветает! Солнечного настроения и самых свежих бесплатных находок!"
        )
        UKRAINE_DAY -> PortalText.tr(
            language,
            uk = "З Днем Незалежності, незламна Україно! Синьо-жовте серце б'ється в ритмі свободи!",
            de = "Alles Gute zum Unabhängigkeitstag der Ukraine! Blau-gelbe Solidarität!",
            en = "Happy Independence Day, Ukraine! Strong, free, and full of unbreakable spirit!",
            he = "יום עצמאות שמח לאוקראינה! לב כחול-צהוב חזק וחופשי!",
            fr = "Bonne fête de l'Indépendance à l'Ukraine ! Un esprit libre et invincible !",
            ru = "С Днём Независимости, несокрушимая Украина! Сине-жёлтое сердце бьётся в ритме свободы!"
        )
        HALLOWEEN -> PortalText.tr(
            language,
            uk = "Цукерки або шара! Сьогодні страшні лише повні цінники без знижок!",
            de = "Süßes oder Gratis-Deals! Gruselig sind heute nur volle Preise ohne Rabatt!",
            en = "Trick or Freebie! The only scary thing today is paying full price!",
            he = "ממתק או חינם! הדבר המפחיד היחיד היום הוא לשלם מחיר מלא!",
            fr = "Des bonbons ou des promos ! Le seul truc effrayant aujourd'hui, c'est le plein tarif !",
            ru = "Сладость или халява! Сегодня страшны только полные ценники без скидок!"
        )
    }

    companion object {
        fun fromCode(code: String?): HolidayTheme =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE

        val selectablePresets: List<HolidayTheme> = listOf(
            ST_NICHOLAS,
            CHRISTMAS,
            NEW_YEAR,
            VALENTINE,
            EASTER,
            UKRAINE_DAY,
            HALLOWEEN
        )
    }
}

fun detectCalendarHoliday(calendar: Calendar = Calendar.getInstance()): HolidayTheme {
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    return when {
        // St. Nicholas anticipation & feast window (Dec 1 – Dec 19)
        month == Calendar.DECEMBER && day in 1..19 -> HolidayTheme.ST_NICHOLAS
        // Christmas celebrations (Dec 20 – Dec 26 & Jan 6 – Jan 7)
        (month == Calendar.DECEMBER && day in 20..26) ||
            (month == Calendar.JANUARY && day in 6..7) -> HolidayTheme.CHRISTMAS
        // New Year & Old New Year (Dec 27 – Jan 5 & Jan 8 – Jan 14)
        (month == Calendar.DECEMBER && day >= 27) ||
            (month == Calendar.JANUARY && day in 1..5) ||
            (month == Calendar.JANUARY && day in 8..14) -> HolidayTheme.NEW_YEAR
        // Valentine's Day window
        month == Calendar.FEBRUARY && day in 12..15 -> HolidayTheme.VALENTINE
        // Spring & Easter season
        (month == Calendar.APRIL) || (month == Calendar.MAY && day <= 5) -> HolidayTheme.EASTER
        // Ukraine Independence Day week
        month == Calendar.AUGUST && day in 20..26 -> HolidayTheme.UKRAINE_DAY
        // Halloween week
        (month == Calendar.OCTOBER && day >= 25) ||
            (month == Calendar.NOVEMBER && day <= 2) -> HolidayTheme.HALLOWEEN
        else -> HolidayTheme.NONE
    }
}

fun resolveEffectiveHoliday(
    enabled: Boolean,
    modeCode: String,
    calendar: Calendar = Calendar.getInstance()
): HolidayTheme {
    if (!enabled) return HolidayTheme.NONE
    if (modeCode.equals(HOLIDAY_MODE_AUTO, ignoreCase = true) || modeCode.isBlank()) {
        return detectCalendarHoliday(calendar)
    }
    return HolidayTheme.fromCode(modeCode)
}
