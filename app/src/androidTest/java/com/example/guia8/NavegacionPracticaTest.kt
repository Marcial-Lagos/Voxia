package com.example.guia8

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class NavegacionPracticaTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun abrePracticaDesdeInicioYVuelve() {
        ui.onNodeWithText("Practicar vocabulario").performScrollTo().performClick()
        ui.onNodeWithText("Toca para descubrir la palabra").performScrollTo().performClick()
        ui.onNodeWithText("Merhaba").assertExists()
        ui.onNodeWithText("‹  Inicio").performScrollTo().performClick()
        ui.onNodeWithText("Voxia").assertIsDisplayed()
    }

    @Test fun traduceUnaPalabraYCambiaDeTurcoAEspanol() {
        ui.onNodeWithText("Traducir una frase").performScrollTo().performClick()
        ui.onNode(hasSetTextAction()).performTextInput("Hola")
        ui.onNodeWithText("Traducir").performScrollTo().performClick()
        ui.onNodeWithText("Merhaba").assertExists()
        ui.onNodeWithText("Español · İspanyolca").performScrollTo().performClick()
        ui.onNodeWithText("Çevir").performScrollTo().performClick()
        ui.onNodeWithText("Hola").assertExists()
        ui.onNodeWithText("İspanyolca dinle").assertExists()
    }
}
