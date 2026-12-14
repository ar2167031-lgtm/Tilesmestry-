package com.example

import com.example.ui.viewmodel.CalcAreaItem
import com.example.ui.viewmodel.CalcExtraItem
import com.example.ui.viewmodel.CalculatorState
import com.example.ui.viewmodel.DoorWindowEntry
import com.example.ui.viewmodel.DoorWindowUnitType
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorCalculationsTest {

    @Test
    fun squareFeetDoorWindow_singleAndMultipleQuantities() {
        val window = DoorWindowEntry(
            title = "Window",
            unitType = DoorWindowUnitType.SQFT,
            length = 4.0,
            height = 3.5,
            quantity = 3.0,
            rate = 20.0
        )
        // Area = 4 * 3.5 * 3 = 42.0 Sq. Ft.
        assertEquals(42.0, window.totalMeasurement, 0.001)
        // Amount = 42.0 * 20 = 840.0
        assertEquals(840.0, window.totalAmount, 0.001)
    }

    @Test
    fun runningFeetDoorWindow_multipleQuantitiesAndRates() {
        val frame1 = DoorWindowEntry(
            title = "Main Door Frame",
            unitType = DoorWindowUnitType.RFT,
            length = 17.0,
            quantity = 2.0,
            rate = 25.0
        )
        val frame2 = DoorWindowEntry(
            title = "Window Granite Patti",
            unitType = DoorWindowUnitType.RFT,
            length = 14.5,
            quantity = 4.0,
            rate = 30.0
        )
        // Total Running Feet = 17 * 2 = 34.0 Rft; Amount = 34 * 25 = 850
        assertEquals(34.0, frame1.totalMeasurement, 0.001)
        assertEquals(850.0, frame1.totalAmount, 0.001)

        // Total Running Feet = 14.5 * 4 = 58.0 Rft; Amount = 58 * 30 = 1740
        assertEquals(58.0, frame2.totalMeasurement, 0.001)
        assertEquals(1740.0, frame2.totalAmount, 0.001)

        val state = CalculatorState(doorWindowEntries = listOf(frame1, frame2))
        assertEquals(92.0, state.doorWindowRftTotal, 0.001)
        assertEquals(2590.0, state.doorWindowRftAmount, 0.001)
        assertEquals(2590.0, state.grandTotal, 0.001)
    }

    @Test
    fun combinedWallArea_sqftDeduction_rftAndExtraWork() {
        val wall = CalcAreaItem(
            name = "Bathroom Wall",
            lengthFt = 10.0,
            lengthIn = 0.0,
            widthFt = 10.0,
            widthIn = 0.0,
            sqft = 100.0,
            isDeduction = false
        )
        val doorSqft = DoorWindowEntry(
            title = "Door Opening",
            unitType = DoorWindowUnitType.SQFT,
            length = 3.0,
            height = 7.0,
            quantity = 1.0,
            rate = 22.0
        )
        val doorRft = DoorWindowEntry(
            title = "Door Frame Patti",
            unitType = DoorWindowUnitType.RFT,
            length = 17.0,
            quantity = 1.0,
            rate = 35.0
        )
        val extra = CalcExtraItem(
            title = "Skirting",
            qty = 20.0,
            unit = "rft",
            rate = 15.0
        )

        val state = CalculatorState(
            areas = listOf(wall),
            doorWindowEntries = listOf(doorSqft, doorRft),
            tileRatePerSqft = 22.0,
            extras = listOf(extra)
        )

        // Net Sq.Ft = 100 - (3 * 7 * 1) = 79 Sq. Ft.
        assertEquals(79.0, state.netSqft, 0.001)
        // Tile Labor = 100*22 - 21*22 = 1738
        assertEquals(1738.0, state.tileLaborCost, 0.001)
        // Grand Total = 1738 (Tile) + 300 (Extra) + 595 (Door Rft) = 2633
        assertEquals(2633.0, state.grandTotal, 0.001)
    }

    @Test
    fun sqftDeduction_differentCustomRate() {
        val wall = CalcAreaItem(
            name = "Hall Wall",
            lengthFt = 20.0,
            lengthIn = 0.0,
            widthFt = 10.0,
            widthIn = 0.0,
            sqft = 200.0,
            isDeduction = false
        )
        val windows = DoorWindowEntry(
            title = "Windows",
            unitType = DoorWindowUnitType.SQFT,
            length = 4.0,
            height = 4.0,
            quantity = 2.0,
            rate = 25.0
        )
        val state = CalculatorState(
            areas = listOf(wall),
            doorWindowEntries = listOf(windows),
            tileRatePerSqft = 20.0
        )
        // Net Area = 200 - 32 = 168 Sq. Ft.
        assertEquals(168.0, state.netSqft, 0.001)
        // Tile Labor = 200*20 (4000) - 32*25 (800) = 3200
        assertEquals(3200.0, state.tileLaborCost, 0.001)
    }

    @Test
    fun editAndDeleteDoorWindowEntries_updatesTotalsAccurately() {
        val door = DoorWindowEntry(
            id = 1L,
            title = "Bedroom Door",
            unitType = DoorWindowUnitType.SQFT,
            length = 3.0,
            height = 7.0,
            quantity = 2.0,
            rate = 18.0
        )
        val frame = DoorWindowEntry(
            id = 2L,
            title = "Door Frame Patti",
            unitType = DoorWindowUnitType.RFT,
            length = 17.5,
            quantity = 3.0,
            rate = 25.5
        )
        val wall = CalcAreaItem(
            name = "Bedroom Wall",
            lengthFt = 15.0,
            lengthIn = 0.0,
            widthFt = 10.0,
            widthIn = 0.0,
            sqft = 150.0,
            isDeduction = false
        )

        var state = CalculatorState(
            areas = listOf(wall),
            doorWindowEntries = listOf(door, frame),
            tileRatePerSqft = 18.0
        )
        // Rft total = 17.5 * 3 = 52.5 Rft; Rft amount = 52.5 * 25.5 = 1338.75
        assertEquals(52.5, state.doorWindowRftTotal, 0.001)
        assertEquals(1338.75, state.doorWindowRftAmount, 0.001)
        // Sq. Ft. total = 3 * 7 * 2 = 42.0 Sq. Ft.; Net = 150 - 42 = 108 Sq. Ft.
        assertEquals(42.0, state.doorWindowSqftTotal, 0.001)
        assertEquals(108.0, state.netSqft, 0.001)

        // Edit frame quantity from 3 to 4 and rate to 30
        val editedFrame = frame.copy(quantity = 4.0, rate = 30.0)
        state = state.copy(
            doorWindowEntries = state.doorWindowEntries.map { if (it.id == 2L) editedFrame else it }
        )
        assertEquals(70.0, state.doorWindowRftTotal, 0.001)
        assertEquals(2100.0, state.doorWindowRftAmount, 0.001)

        // Delete Sq. Ft. door deduction
        state = state.copy(
            doorWindowEntries = state.doorWindowEntries.filterNot { it.id == 1L }
        )
        assertEquals(0.0, state.doorWindowSqftTotal, 0.001)
        assertEquals(150.0, state.netSqft, 0.001)
        // Tile Labor = 150 * 18 = 2700 + Rft 2100 = 4800
        assertEquals(4800.0, state.grandTotal, 0.001)
    }
}
