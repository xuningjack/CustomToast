package com.example.android_custom_toast

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun longPressShowsOnlyTheShortToast() {
        rule.onNodeWithText("显示 Hello world!", substring = true)
            .performTouchInput { longClick() }
        rule.onNodeWithText("aaaa").assertIsDisplayed()
    }
}
