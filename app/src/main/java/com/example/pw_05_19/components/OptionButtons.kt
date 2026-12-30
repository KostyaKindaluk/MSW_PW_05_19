package com.example.pw_05_19.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OptionButtons(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column {
        Text(title, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, option ->
                if (index == selectedIndex) {
                    Button(
                        onClick = { onSelect(index) },
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(option, fontSize = 12.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = { onSelect(index) },
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(option, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
