package com.example.util

enum class AppLang(val code: String) {
    HI("hi"),
    EN("en")
}

object AppStrings {
    fun tr(lang: AppLang, hi: String, en: String): String =
        if (lang == AppLang.HI) hi else en
}
