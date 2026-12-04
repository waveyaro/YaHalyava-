package com.example.ui

import com.example.data.model.PortalLanguage

object PortalText {
    fun tr(lang: PortalLanguage, de: String, ru: String): String =
        if (lang == PortalLanguage.DE) de else ru
}
