package com.touhid.composeform.formbuilder

import androidx.compose.ui.graphics.Color
import com.touhid.composeform.designsystem.components.input.AppTextFieldType
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.formbuilder.schema.FormTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormFieldMappersTest {

    @Test
    fun `null style maps to Body with no color`() {
        assertEquals(AppTextStyle.Body, (null as FormTextStyle?).toAppTextStyle())
        assertTrue((null as FormTextStyle?).toColor().isUnspecified())
    }

    @Test
    fun `size snaps to the nearest text style`() {
        assertEquals(AppTextStyle.HeadingLarge, FormTextStyle(size = 28).toAppTextStyle())
        assertEquals(AppTextStyle.Heading, FormTextStyle(size = 20).toAppTextStyle())
        assertEquals(AppTextStyle.Title, FormTextStyle(size = 17).toAppTextStyle())
        assertEquals(AppTextStyle.Body, FormTextStyle(size = 14).toAppTextStyle())
        assertEquals(AppTextStyle.Caption, FormTextStyle(size = 11).toAppTextStyle())
    }

    @Test
    fun `bold and semibold pick the bold variant, other weights the regular one`() {
        assertEquals(AppTextStyle.TitleBold, FormTextStyle(size = 16, weight = "bold").toAppTextStyle())
        assertEquals(AppTextStyle.BodyBold, FormTextStyle(weight = "SemiBold").toAppTextStyle())
        assertEquals(AppTextStyle.CaptionBold, FormTextStyle(size = 12, weight = "bold").toAppTextStyle())
        assertEquals(AppTextStyle.Body, FormTextStyle(weight = "medium").toAppTextStyle())
        assertEquals(AppTextStyle.Heading, FormTextStyle(size = 20, weight = "light").toAppTextStyle())
    }

    @Test
    fun `six digit hex color gets full alpha`() {
        assertEquals(Color(0xFFD81B60), FormTextStyle(color = "#D81B60").toColor())
    }

    @Test
    fun `eight digit hex color keeps given alpha`() {
        assertEquals(Color(0x80D81B60), FormTextStyle(color = "#80D81B60").toColor())
    }

    @Test
    fun `invalid hex color falls back to unspecified`() {
        assertTrue(FormTextStyle(color = "not-a-color").toColor().isUnspecified())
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
