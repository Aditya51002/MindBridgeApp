package com.example.mindbridgeapp.core.ui.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CalmWeekMultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = "Type your thoughts here...",
    errorMessage: String? = null,
    minHeight: Dp = 120.dp,
    maxLines: Int = 6,
    enabled: Boolean = true
) {
    CalmWeekTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        errorMessage = errorMessage,
        enabled = enabled,
        singleLine = false,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
    )
}
