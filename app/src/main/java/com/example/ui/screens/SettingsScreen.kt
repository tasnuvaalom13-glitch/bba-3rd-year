package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.ThemePreference
import com.example.model.SourceMode
import com.example.model.UserProfile
import com.example.ui.components.SectionCard
import com.example.ui.components.SourceModeSelector
import kotlin.math.roundToLong

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    themePreference: ThemePreference,
    onThemeChange: (ThemePreference) -> Unit,
    onSaveStudyPrefs: (Long, SourceMode) -> Unit,
    onSignOut: () -> Unit
) {
    var goalMinutes by remember(profile?.dailyGoalMinutes) {
        mutableFloatStateOf((profile?.dailyGoalMinutes ?: 60L).toFloat())
    }
    var defaultSource by remember(profile?.preferredSourceMode) {
        mutableStateOf(
            SourceMode.entries.firstOrNull { it.name == profile?.preferredSourceMode } ?: SourceMode.SMART
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("সেটিংস ও অ্যাকাউন্ট (Settings)", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            SectionCard(title = "শিক্ষার্থী প্রোফাইল (Google Account)") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "Profile photo",
                            modifier = Modifier.size(56.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Filled.AccountCircle,
                            contentDescription = "Default profile avatar",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "NU Accounting Student",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        profile?.email?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "NU BBA Honours 3rd Year • Accounting",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = "অ্যাপ থিম (Dark / Light Mode)") {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePreference.entries.forEach { mode ->
                        FilterChip(
                            selected = mode == themePreference,
                            onClick = { onThemeChange(mode) },
                            label = { Text("${mode.labelBn} (${mode.labelEn})") }
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = "পড়াশোনার লক্ষ্য ও ডিফল্ট উৎস") {
                Text(
                    text = "দৈনিক অধ্যয়নের লক্ষ্য: ${goalMinutes.roundToLong()} মিনিট",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = goalMinutes,
                    onValueChange = { goalMinutes = it },
                    valueRange = 15f..240f,
                    steps = 14
                )
                SourceModeSelector(
                    selectedMode = defaultSource,
                    onSelect = { defaultSource = it }
                )
                Button(
                    onClick = { onSaveStudyPrefs(goalMinutes.roundToLong(), defaultSource) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("পছন্দ সংরক্ষণ করুন")
                }
            }
        }

        item {
            SectionCard(title = "সেশন পরিচালনা") {
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("সাইন আউট করুন (Sign Out)")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
