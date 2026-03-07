package com.example.islamicapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.GoldLight
import com.example.islamicapp.ui.theme.GoldPrimary
import com.example.islamicapp.ui.theme.HtmlAccent
import com.example.islamicapp.ui.theme.HtmlBackgroundDark
import com.example.islamicapp.ui.theme.HtmlSurfaceDark

@Composable
fun CitySelectionDialog(
    cities: List<SehirDto>,
    districts: List<IlceDto>,
    selectedCity: SehirDto?,
    selectedDistrict: IlceDto?,
    onCitySelected: (SehirDto) -> Unit,
    onDistrictSelected: (IlceDto) -> Unit,
    onAddClicked: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Şehir Seç"
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HtmlBackgroundDark, RoundedCornerShape(24.dp))
                .border(1.dp, HtmlAccent.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = GoldLight,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                // City Select
                var showCityMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showCityMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = HtmlSurfaceDark),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(selectedCity?.sehirAdi ?: "Şehir Seç", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = showCityMenu,
                        onDismissRequest = { showCityMenu = false },
                        modifier = Modifier.heightIn(max = 250.dp).background(HtmlSurfaceDark)
                    ) {
                        cities.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.sehirAdi, color = Color.White) },
                                onClick = {
                                    onCitySelected(city)
                                    showCityMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // District Select
                var showDistrictMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { if (districts.isNotEmpty()) showDistrictMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = HtmlSurfaceDark),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = districts.isNotEmpty()
                    ) {
                        Text(selectedDistrict?.ilceAdi ?: "İlçe Seç", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = showDistrictMenu,
                        onDismissRequest = { showDistrictMenu = false },
                        modifier = Modifier.heightIn(max = 250.dp).background(HtmlSurfaceDark)
                    ) {
                        districts.forEach { district ->
                            DropdownMenuItem(
                                text = { Text(district.ilceAdi, color = Color.White) },
                                onClick = {
                                    onDistrictSelected(district)
                                    showDistrictMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text("İptal", color = Color.White)
                    }
                    Button(
                        onClick = {
                            onAddClicked()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HtmlAccent),
                        modifier = Modifier.weight(1f),
                        enabled = selectedCity != null && selectedDistrict != null
                    ) {
                        Text("Seç", color = HtmlBackgroundDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
