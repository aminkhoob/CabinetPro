
package com.cabinetpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CabinetApp()
            }
        }
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { s ->
            if (s.all { it.isDigit() }) onValueChange(s)
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
fun CabinetApp() {
    var standard by remember { mutableStateOf(true) }
    var cabinetType by remember { mutableStateOf("زمینی") }

    var width by remember { mutableStateOf("600") }
    var height by remember { mutableStateOf("720") }
    var depth by remember { mutableStateOf("560") }
    var thickness by remember { mutableStateOf("16") }
    var shelves by remember { mutableStateOf("1") }
    var doors by remember { mutableStateOf("2") }

    var calculate by remember { mutableStateOf(false) }

    val w = width.toDoubleOrNull() ?: 0.0
    val h = height.toDoubleOrNull() ?: 0.0
    val d = depth.toDoubleOrNull() ?: 0.0
    val t = thickness.toDoubleOrNull() ?: 0.0
    val sh = (shelves.toIntOrNull() ?: 0).coerceIn(0, 100)
    val dr = (doors.toIntOrNull() ?: 0).coerceIn(0, 20)

    val innerWidth = w - 2 * t
    val doorWidth = if (dr > 0) {
        (w - (dr + 1) * 2) / dr
    } else 0.0
    val doorHeight = h - 4

    val pvcSides = 2 * h
    val pvcTopBottom = 2 * innerWidth
    val pvcShelves = sh * innerWidth
    val pvcDoors = dr * 2 * (doorWidth + doorHeight)

    val pvcTotal = (
        pvcSides + pvcTopBottom + pvcShelves + pvcDoors
    ) * 1.10 / 1000.0

    val valid = w > 2 * t && h > 4 && d > 0 && t > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "CabinetPro",
            style = MaterialTheme.typography.headlineLarge
        )

        Text("محاسبه ابعاد کابینت و برش MDF")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                standard = true
                calculate = false
            }) {
                Text("استاندارد")
            }

            OutlinedButton(onClick = {
                standard = false
                calculate = false
            }) {
                Text("ابعاد دلخواه")
            }
        }

        if (standard) {
            Text("نوع کابینت")

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("زمینی", "دیواری", "ایستاده").forEach { type ->
                    if (cabinetType == type) {
                        Button(onClick = {
                            cabinetType = type
                            when (type) {
                                "زمینی" -> {
                                    height = "720"
                                    depth = "560"
                                }
                                "دیواری" -> {
                                    height = "720"
                                    depth = "320"
                                }
                                "ایستاده" -> {
                                    height = "2100"
                                    depth = "560"
                                }
                            }
                            calculate = false
                        }) {
                            Text(type)
                        }
                    } else {
                        OutlinedButton(onClick = {
                            cabinetType = type
                            when (type) {
                                "زمینی" -> {
                                    height = "720"
                                    depth = "560"
                                }
                                "دیواری" -> {
                                    height = "720"
                                    depth = "320"
                                }
                                "ایستاده" -> {
                                    height = "2100"
                                    depth = "560"
                                }
                            }
                            calculate = false
                        }) {
                            Text(type)
                        }
                    }
                }
            }
        } else {
            Text("ابعاد دلخواه خود را وارد کنید")
        }

        NumberField("عرض کابینت (میلی‌متر)", width) {
            width = it
            calculate = false
        }

        NumberField("ارتفاع کابینت (میلی‌متر)", height) {
            height = it
            calculate = false
        }

        NumberField("عمق کابینت (میلی‌متر)", depth) {
            depth = it
            calculate = false
        }

        NumberField("ضخامت MDF (میلی‌متر)", thickness) {
            thickness = it
            calculate = false
        }

        NumberField("تعداد طبقات", shelves) {
            shelves = it
            calculate = false
        }

        NumberField("تعداد درب‌ها", doors) {
            doors = it
            calculate = false
        }

        Button(
            onClick = { calculate = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = valid
        ) {
            Text("محاسبه ابعاد کابینت")
        }

        if (calculate && valid) {
            HorizontalDivider()

            Text(
                "لیست برش MDF",
                style = MaterialTheme.typography.titleLarge
            )

            Text("تمام اندازه‌ها به میلی‌متر هستند.")

            Text("۱. دیواره‌های کناری: ۲ عدد")
            Text("${fmt(h)} × ${fmt(d)}")

            Text("۲. سقف و کف: ۲ عدد")
            Text("${fmt(innerWidth)} × ${fmt(d)}")

            Text("۳. طبقات: $sh عدد")
            Text("${fmt(innerWidth)} × ${fmt(d)}")

            Text("۴. پشت کابینت: ۱ عدد")
            Text("${fmt(w)} × ${fmt(h)}")

            Text("۵. درب‌ها: $dr عدد")
            Text("${fmt(doorWidth)} × ${fmt(doorHeight)}")

            HorizontalDivider()

            Text(
                "محاسبه نوار PVC",
                style = MaterialTheme.typography.titleLarge
            )

            Text("PVC لبه جلویی دو طرف: ${fmt(pvcSides)} میلی‌متر")
            Text("PVC سقف و کف: ${fmt(pvcTopBottom)} میلی‌متر")
            Text("PVC طبقات: ${fmt(pvcShelves)} میلی‌متر")
            Text("PVC دور درب‌ها: ${fmt(pvcDoors)} میلی‌متر")

            Text(
                "مقدار کل PVC با ۱۰٪ پرت:",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "${String.format(Locale.US, "%.2f", pvcTotal)} متر",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            Text(
                "نکته: این محاسبه یک الگوی پایه برای کابینت ساده است. " +
                "ابعاد پشت، درب و محل نوار PVC بسته به نوع اتصال و طراحی " +
                "ممکن است تغییر کند."
            )
        }
    }
}

fun fmt(value: Double): String {
    return String.format(Locale.US, "%.0f", value)
}
