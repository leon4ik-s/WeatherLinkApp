package com.example.weatherlinkapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherApp()
                }
            }
        }
    }
}

@Composable
fun WeatherApp() {

    val context = LocalContext.current

    val cities = mapOf(
        "Москва" to "moscow-4368",
        "Санкт-Петербург" to "sankt-peterburg-4079",
        "Казань" to "kazan-4364",
        "Нижний Новгород" to "nizhny-novgorod-4355"
    )

    val periods = listOf(
        "Сегодня" to "",
        "10 дней" to "10-days/",
        "2 недели" to "14-days/"
    )

    val modes = listOf("Прогноз", "Радар")

    var selectedCity by rememberSaveable { mutableStateOf("Москва") }
    var selectedPeriod by rememberSaveable { mutableStateOf("Сегодня") }
    var selectedMode by rememberSaveable { mutableStateOf("Прогноз") }

    // 🔥 Если выбран радар — сбрасываем период
    LaunchedEffect(selectedMode) {
        if (selectedMode == "Радар") {
            selectedPeriod = "Сегодня"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Прогноз погоды",
            style = MaterialTheme.typography.headlineMedium
        )

        // ===== Город =====
        Text("Выберите город", style = MaterialTheme.typography.titleMedium)

        cities.keys.forEach { city ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedCity == city,
                    onClick = { selectedCity = city }
                )
                Text(city)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ===== Режим =====
        Text("Режим отображения", style = MaterialTheme.typography.titleMedium)

        modes.forEach { mode ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode }
                )
                Text(mode)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ===== Период (только если выбран прогноз)
        if (selectedMode == "Прогноз") {

            Text("Выберите период", style = MaterialTheme.typography.titleMedium)

            periods.forEach { (label, _) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedPeriod == label,
                        onClick = { selectedPeriod = label }
                    )
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                val citySlug = cities[selectedCity]

                val url = if (selectedMode == "Радар") {
                    "https://www.gismeteo.ru/nowcast-$citySlug/"
                } else {
                    val periodPath =
                        periods.find { it.first == selectedPeriod }?.second ?: ""
                    "https://www.gismeteo.ru/weather-$citySlug/$periodPath"
                }

                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Открыть в браузере")
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}