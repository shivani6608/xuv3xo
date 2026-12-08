package com.sravan.xuv3xo.feature.fuel

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.sravan.xuv3xo.core.design.XuvTheme
import com.sravan.xuv3xo.domain.usecase.FuelInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class FuelFormTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun formSubmitsFuelFields() {
        var saved: FuelInput? = null
        compose.setContent {
            XuvTheme {
                FuelForm(null, FuelOperation(), onSave = { saved = it }, onCancel = {})
            }
        }
        compose.onNodeWithText("Odometer (km)").performScrollTo().performTextInput("1420")
        compose.onNodeWithText("Litres").performScrollTo().performTextInput("30")
        compose.onNodeWithText("Price per litre (₹)").performScrollTo().performTextInput("100")
        compose.onNodeWithText("Filled to full tank").performScrollTo().performClick()
        compose.onNodeWithText("Save fuel").performScrollTo().performClick()
        compose.runOnIdle {
            assertNotNull(saved)
            assertEquals("1420", saved?.odometer)
            assertEquals("30", saved?.litres)
            assertEquals("100", saved?.pricePerLitre)
            assertEquals(true, saved?.fullTank)
        }
    }
}
