package com.touhid.composeform.formbuilder

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import com.touhid.composeform.designsystem.components.input.AppTextFieldType
import com.touhid.composeform.formbuilder.schema.FormTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormFieldMappersTest {

    @Test
    fun `null style maps to an empty font style`() {
        val fontStyle = (null as FormTextStyle?).toFontStyle()
        assertTrue(fontStyle.fontSize.isUnspecified)
        assertNull(fontStyle.fontWeight)
        assertTrue(fontStyle.color.isUnspecified())
    }

    @Test
    fun `size maps to sp`() {
        val fontStyle = FormTextStyle(size = 20).toFontStyle()
        assertEquals(20.sp, fontStyle.fontSize)
    }

    @Test
    fun `weight strings map to FontWeight, unrecognized maps to null`() {
        assertEquals(FontWeight.Light, FormTextStyle(weight = "light").toFontStyle().fontWeight)
        assertEquals(FontWeight.Normal, FormTextStyle(weight = "normal").toFontStyle().fontWeight)
        assertEquals(FontWeight.Medium, FormTextStyle(weight = "medium").toFontStyle().fontWeight)
        assertEquals(FontWeight.SemiBold, FormTextStyle(weight = "semibold").toFontStyle().fontWeight)
        assertEquals(FontWeight.Bold, FormTextStyle(weight = "bold").toFontStyle().fontWeight)
        assertNull(FormTextStyle(weight = "ultra-bold").toFontStyle().fontWeight)
    }

    @Test
    fun `six digit hex color gets full alpha`() {
        val fontStyle = FormTextStyle(color = "#D81B60").toFontStyle()
        assertEquals(Color(0xFFD81B60), fontStyle.color)
    }

    @Test
    fun `eight digit hex color keeps given alpha`() {
        val fontStyle = FormTextStyle(color = "#80D81B60").toFontStyle()
        assertEquals(Color(0x80D81B60), fontStyle.color)
    }

    @Test
    fun `invalid hex color falls back to unspecified`() {
        val fontStyle = FormTextStyle(color = "not-a-color").toFontStyle()
        assertTrue(fontStyle.color.isUnspecified())
    }

    @Test
    fun `inputType strings map correctly, unrecognized falls back to Text`() {
        assertEquals(AppTextFieldType.Number, "number".toAppTextFieldType())
        assertEquals(AppTextFieldType.Email, "email".toAppTextFieldType())
        assertEquals(AppTextFieldType.Password, "password".toAppTextFieldType())
        assertEquals(AppTextFieldType.Text, "text".toAppTextFieldType())
        assertEquals(AppTextFieldType.Text, "unknown".toAppTextFieldType())
    }

    private fun Color.isUnspecified(): Boolean = this == Color.Unspecified
}
