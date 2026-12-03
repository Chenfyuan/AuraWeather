package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TempUnit
import com.example.data.model.ThemeAppearance
import com.example.data.model.UserPreferences
import com.example.data.model.WindUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  preferences: UserPreferences,
  onTempUnitSelected: (TempUnit) -> Unit,
  onWindUnitSelected: (WindUnit) -> Unit,
  onAppearanceSelected: (ThemeAppearance) -> Unit,
  onDynamicWeatherColorChanged: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("settings_bottom_sheet"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Text(
        text = "显示与单位设置",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "温度单位",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          TempUnit.entries.forEachIndexed { index, unit ->
            SegmentedButton(
              selected = preferences.tempUnit == unit,
              onClick = { onTempUnitSelected(unit) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = TempUnit.entries.size),
              modifier = Modifier.testTag("temp_unit_${unit.name.lowercase()}"),
            ) {
              Text(unit.label)
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "风速单位",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          WindUnit.entries.forEachIndexed { index, unit ->
            SegmentedButton(
              selected = preferences.windUnit == unit,
              onClick = { onWindUnitSelected(unit) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = WindUnit.entries.size),
              modifier = Modifier.testTag("wind_unit_${unit.name.lowercase()}"),
            ) {
              Text(unit.symbol)
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "界面主题外观",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          ThemeAppearance.entries.forEachIndexed { index, appearance ->
            SegmentedButton(
              selected = preferences.themeAppearance == appearance,
              onClick = { onAppearanceSelected(appearance) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = ThemeAppearance.entries.size,
                ),
              modifier = Modifier.testTag("appearance_${appearance.name.lowercase()}"),
            ) {
              Text(appearance.label)
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
          Text(
            text = "随天气动态变换色彩",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "开启后主题色板会随晴雨昼夜变化；关闭则优先使用系统莫奈取色",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = preferences.dynamicWeatherColor,
          onCheckedChange = onDynamicWeatherColorChanged,
          modifier = Modifier.testTag("dynamic_weather_color_switch"),
        )
      }
    }
  }
}
