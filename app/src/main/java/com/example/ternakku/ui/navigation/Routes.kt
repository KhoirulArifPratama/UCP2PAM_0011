package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val KATALOG = "katalog"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    const val ARG_ID = "id"

    fun detail(id: Int): String = "detail/$id"

    fun form(id: Int? = null): String = if (id == null) "form" else "form?id=$id"
}
