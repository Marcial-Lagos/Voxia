package com.example.guia8.navigation

sealed class Screen(val route: String) {

    object Home : Screen("home")

    object Registro : Screen("registro")

    object Resumen : Screen("resumen")

    object Perfil : Screen("perfil")

    object Settings : Screen("settings")

    object Juego : Screen("juego")
    object Traductor : Screen("traductor")
    object Practica : Screen("practica")
}
