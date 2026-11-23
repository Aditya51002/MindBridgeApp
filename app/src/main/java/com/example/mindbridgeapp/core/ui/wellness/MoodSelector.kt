package com.example.mindbridgeapp.core.ui.wellness

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

val defaultMoodOptions = listOf(
    MoodItem(id = "great", emoji = "😃", label = "Great"),
    MoodItem(id = "good", emoji = "🙂", label = "Good"),
    MoodItem(id = "okay", emoji = "😐", label = "Okay"),
    MoodItem(id = "anxious", emoji = "😰", label = "Anxious"),
    MoodItem(id = "exhausted", emoji = "😫", label = "Exhausted")
)

@Composable
fun MoodSelector(
    selectedMoodId: String?,
    onMoodSelected: (MoodItem) -> Unit,
    modifier: Modifier = Modifier,
    moods: List<MoodItem> = defaultMoodOptions
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        moods.forEach { mood ->
            MoodOption(
                moodItem = mood,
                isSelected = mood.id == selectedMoodId,
                onSelect = onMoodSelected
            )
        }
    }
}
