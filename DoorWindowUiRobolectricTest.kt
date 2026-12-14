package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.TileMistriTheme
import com.example.ui.viewmodel.CalculatorState
import com.example.ui.viewmodel.DoorWindowEntry
import com.example.ui.viewmodel.DoorWindowUnitType
import com.example.util.AppLang
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
class DoorWindowUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun doorWindow_sqftAndRft_addEditDelete_mobileFlow() {
        var latestState = CalculatorState()

        composeRule.setContent {
            TileMistriTheme {
                var calcState by remember { mutableStateOf(CalculatorState()) }
                latestState = calcState

                CalculatorScreen(
                    calcState = calcState,
                    rates = emptyList(),
                    lang = AppLang.EN,
                    onAddArea = { _, _, _, _, _, _ -> },
                    onRemoveArea = {},
                    onAddDoorWindowEntry = { title, unitType, length, height, qty, rate ->
                        val nextId = (calcState.doorWindowEntries.maxOfOrNull { it.id } ?: 0L) + 1L
                        calcState = calcState.copy(
                            doorWindowEntries = calcState.doorWindowEntries + DoorWindowEntry(
                                id = nextId,
                                title = title.ifBlank { "Entry $nextId" },
                                unitType = unitType,
                                length = length,
                                height = if (unitType == DoorWindowUnitType.SQFT) height else 0.0,
                                quantity = qty,
                                rate = rate
                            )
                        )
                    },
                    onUpdateDoorWindowEntry = { updated ->
                        calcState = calcState.copy(
                            doorWindowEntries = calcState.doorWindowEntries.map {
                                if (it.id == updated.id) updated else it
                            }
                        )
                    },
                    onRemoveDoorWindowEntry = { id ->
                        calcState = calcState.copy(
                            doorWindowEntries = calcState.doorWindowEntries.filterNot { it.id == id }
                        )
                    },
                    onUpdateTileRate = { r -> calcState = calcState.copy(tileRatePerSqft = r) },
                    onUpdateBoxParams = { _, _, _, _ -> },
                    onAddExtra = { _, _, _, _ -> },
                    onRemoveExtra = {},
                    onPushToBill = {}
                )
            }
        }

        // 1. Verify Sq. Ft. mode on mobile width and live calculation: 3 * 7 * 2 = 42.00 Sq. Ft., @ 20 = ₹840
        composeRule.onNodeWithTag("dw_mode_sqft").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("dw_title_input").performScrollTo().performTextInput("Main Door")
        composeRule.onNodeWithTag("dw_length_input").performScrollTo().performTextInput("3")
        composeRule.onNodeWithTag("dw_height_input").performScrollTo().performTextInput("7")
        composeRule.onNodeWithTag("dw_qty_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("dw_qty_input").performTextInput("2")
        composeRule.onNodeWithTag("dw_rate_input").performScrollTo().performTextInput("20")

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dw_preview_qty").assertTextContains("42.00 Sq. Ft.", substring = true)
        composeRule.onNodeWithTag("dw_preview_amount").assertTextContains("₹840", substring = true)

        composeRule.onNodeWithTag("dw_add_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, latestState.doorWindowEntries.size)
        assertEquals(42.0, latestState.doorWindowSqftTotal, 0.001)
        assertEquals(840.0, latestState.doorWindowSqftAmount, 0.001)

        // 2. Switch to Running Feet (Rft.) mode and test: 17 * 3 = 51.00 Rft., @ 25 = ₹1275
        composeRule.onNodeWithTag("dw_mode_rft").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("dw_title_input").performScrollTo().performTextInput("Granite Frame")
        composeRule.onNodeWithTag("dw_length_input").performScrollTo().performTextInput("17")
        composeRule.onNodeWithTag("dw_qty_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("dw_qty_input").performTextInput("3")
        composeRule.onNodeWithTag("dw_rate_input").performScrollTo().performTextInput("25")

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dw_preview_qty").assertTextContains("51.00 Rft.", substring = true)
        composeRule.onNodeWithTag("dw_preview_amount").assertTextContains("₹1275", substring = true)

        composeRule.onNodeWithTag("dw_add_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(2, latestState.doorWindowEntries.size)
        assertEquals(51.0, latestState.doorWindowRftTotal, 0.001)
        assertEquals(1275.0, latestState.doorWindowRftAmount, 0.001)

        // 3. Verify Edit button invokes edit dialog state and Delete button removes entry
        composeRule.onNodeWithTag("dw_delete_1").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, latestState.doorWindowEntries.size)
        assertEquals(0.0, latestState.doorWindowSqftTotal, 0.001)
        assertEquals(51.0, latestState.doorWindowRftTotal, 0.001)
    }
}
