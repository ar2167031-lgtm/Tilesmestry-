package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.DoorWindowUnitType
import com.example.ui.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainViewModelDoorWindowTest {

    @Test
    fun doorWindow_sqftAndRft_addUpdateDelete_andPrepareBill() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        // Add room area: 12ft x 10ft = 120 Sq. Ft., rate ₹20/sqft
        vm.updateCalcRate(20.0)
        vm.addCalcArea("Living Room", 12.0, 0.0, 10.0, 0.0, isDeduction = false)

        // Add Sq. Ft. door subtraction: 3ft x 7ft x 2 qty = 42 Sq. Ft. @ ₹20 = ₹840
        vm.addDoorWindowEntry(
            title = "Doors",
            unitType = DoorWindowUnitType.SQFT,
            length = 3.0,
            height = 7.0,
            quantity = 2.0,
            rate = 20.0
        )

        // Add Rft. entry: 15ft x 3 qty = 45 Rft. @ ₹30 = ₹1350
        vm.addDoorWindowEntry(
            title = "Window Patti",
            unitType = DoorWindowUnitType.RFT,
            length = 15.0,
            height = 0.0,
            quantity = 3.0,
            rate = 30.0
        )

        var state = vm.calcState.value
        assertEquals(2, state.doorWindowEntries.size)
        assertEquals(42.0, state.doorWindowSqftTotal, 0.001)
        assertEquals(78.0, state.netSqft, 0.001)
        assertEquals(1560.0, state.tileLaborCost, 0.001)
        assertEquals(45.0, state.doorWindowRftTotal, 0.001)
        assertEquals(1350.0, state.doorWindowRftAmount, 0.001)
        assertEquals(2910.0, state.grandTotal, 0.001)

        // Edit Rft. entry: change qty to 4 and rate to 35 => 60 Rft., ₹2100
        val rftEntry = state.doorWindowEntries.first { it.unitType == DoorWindowUnitType.RFT }
        vm.updateDoorWindowEntry(rftEntry.copy(quantity = 4.0, rate = 35.0))
        state = vm.calcState.value
        assertEquals(60.0, state.doorWindowRftTotal, 0.001)
        assertEquals(2100.0, state.doorWindowRftAmount, 0.001)
        assertEquals(3660.0, state.grandTotal, 0.001)

        // Prepare bill from calculator & verify line items include net Sq. Ft. tile work + Rft. item
        val ok = vm.prepareBillFromCalculator()
        assertTrue(ok)
        val (billItems, _) = vm.consumePendingBillData()
        assertEquals(2, billItems?.size)
        assertEquals("sqft", billItems?.get(0)?.unit)
        assertEquals(78.0, billItems?.get(0)?.qty ?: 0.0, 0.001)
        assertEquals(1560.0, billItems?.get(0)?.amount ?: 0.0, 0.001)
        assertEquals("rft", billItems?.get(1)?.unit)
        assertEquals(60.0, billItems?.get(1)?.qty ?: 0.0, 0.001)
        assertEquals(2100.0, billItems?.get(1)?.amount ?: 0.0, 0.001)

        // Remove Sq. Ft. entry and verify netSqft restores to 120
        val sqftEntry = state.doorWindowEntries.first { it.unitType == DoorWindowUnitType.SQFT }
        vm.removeDoorWindowEntry(sqftEntry.id)
        state = vm.calcState.value
        assertEquals(120.0, state.netSqft, 0.001)
        assertEquals(2400.0, state.tileLaborCost, 0.001)
    }
}
