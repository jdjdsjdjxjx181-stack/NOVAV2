package com.nova.browser.ui

import android.Manifest
import android.content.Context
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.nova.browser.briefing.*
import com.nova.browser.data.NovaPreferences
import kotlinx.coroutines.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.round

internal fun NovaPreferences.withPlace(place: Place) = copy(locationName = place.name, latitude = place.lat, longitude = place.lon)

@Composable
internal fun CityPicker(close: () -> Unit, choose: (Place) -> Unit) {
    val context = LocalContext.current
    val lang = LocalOptions.current.language
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<Place>()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val missing = tr("Местоположение недоступно. Проверь разрешение и геолокацию или введи город.","Location unavailable. Check permissions or enter a city.")
    val nearby = tr("Рядом со мной","Near me")
    val signal = remember { CancellationSignal() }
    DisposableEffect(Unit) { onDispose { signal.cancel() } }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (!allowed) error = missing else {
            busy = true
            runCatching {
                val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                LocationManagerCompat.getCurrentLocation(manager, LocationManager.NETWORK_PROVIDER, signal,
                    ContextCompat.getMainExecutor(context)) { location ->
                    busy = false
                    if (location == null) error = missing
                    else choose(Place(nearby,round(location.latitude * 100)/100,round(location.longitude * 100)/100))
                }
            }.onFailure { busy = false; error = missing }
        }
    }
    val empty = tr("Город не найден. Уточни название.","City not found. Try a different spelling.")
    val offline = tr("Не удалось загрузить список городов. Проверь интернет.","Cannot load cities. Check your connection.")
    androidx.activity.compose.BackHandler(onBack = close)
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Город","City"),Modifier.weight(1f),style=MaterialTheme.typography.headlineSmall)
            TextButton(onClick = close) { Text(tr("Закрыть","Close")) }
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical=12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, { query = it; results = emptyList(); error = "" },
                modifier = Modifier.fillMaxWidth(), enabled = !busy, singleLine = true, label = { Text(tr("Название города","City name")) })
            TextButton(enabled = !busy && query.trim().length >= 2, onClick = {
                error = ""
                busy = true
                scope.launch {
                    try {
                        results = withContext(Dispatchers.IO) { findCities(query,lang) }
                        if (results.isEmpty()) error = empty
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { error = offline } finally { busy = false }
                }
            }) { Text(tr("Найти","Search")) }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            results.forEach { place -> Line(place.name, onClick = { choose(place) }) }
            if (error.isNotBlank()) Text(error,color = MaterialTheme.colorScheme.error)
            TextButton(enabled = !busy, onClick = { error = ""; permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }) {
                Icon(Icons.Default.MyLocation,null)
                Text(tr(" Определить один раз"," Locate once"))
            }
            Text(tr("Open-Meteo получит название города при поиске или округлённые координаты для прогноза. Фоновое отслеживание выключено.",
                "Open-Meteo receives your city search or rounded coordinates for forecasts. No background tracking."),style=MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun conditions(code: Int, daylight: Boolean = true) = when (code) {
    0 -> (if (daylight) Icons.Default.WbSunny else Icons.Default.DarkMode) to tr("Ясно","Clear")
    1,2 -> Icons.Default.CloudQueue to tr("Малооблачно","Partly cloudy")
    3 -> Icons.Default.Cloud to tr("Пасмурно","Overcast")
    45,48 -> Icons.Default.BlurOn to tr("Туман","Fog")
    in 51..57 -> Icons.Default.Grain to tr("Морось","Drizzle")
    in 61..67, in 80..82 -> Icons.Default.Umbrella to tr("Дождь","Rain")
    in 71..77,85,86 -> Icons.Default.AcUnit to tr("Снег","Snow")
    95,96,99 -> Icons.Default.Thunderstorm to tr("Гроза","Thunderstorm")
    else -> Icons.Default.CloudQueue to tr("Нет описания","Unknown")
}

private fun percent(value: Int?) = value?.let { "$it%" } ?: "—"

@Composable
internal fun WeatherPanel(place: Place, data: Forecast?, failed: Boolean, busy: Boolean,
    refresh: () -> Unit, city: () -> Unit, open: (String) -> Unit) {
    var expanded by remember(place) { mutableStateOf(false) }
    val lang = LocalOptions.current.language
    Pane {
        if (place.name.isEmpty()) {
            Line(tr("Погода","Weather"),tr("Выбрать город","Choose a city"),Icons.Default.CloudQueue,city)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(city,Modifier.weight(1f)) { Text(place.name, maxLines=2, overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                IconButton(refresh,enabled = !busy) { Icon(Icons.Default.Refresh,tr("Обновить погоду","Refresh weather")) }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (failed) Text(tr("Прогноз недоступен. Проверь подключение и повтори.","Forecast unavailable. Check connection and retry."))
            if (data != null) {
                val (symbol,label) = conditions(data.code,data.daylight)
                Line("${data.degrees}°C  ·  $label",
                    tr("Ощущается как ${data.feels}°  ·  Осадки ${percent(data.hours.first().rain)}",
                       "Feels like ${data.feels}°  ·  Precipitation ${percent(data.hours.first().rain)}"),
                    symbol,{ expanded = !expanded }) {
                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,tr("Прогноз","Forecast"))
                }
                if (expanded) {
                    val dayFormat = remember(lang) { DateTimeFormatter.ofPattern("EEE, d MMM",Locale.forLanguageTag(lang)) }
                    Text(tr("По часам · местное время","Hourly · local time"),fontWeight=FontWeight.Bold)
                    data.hours.forEach { hour ->
                        ForecastLine(hour.time.toLocalTime().toString(),"${hour.degrees}°",hour.rain)
                    }
                    HorizontalDivider()
                    Text(tr("По дням · минимум и максимум","Daily · low and high"),fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=10.dp))
                    data.days.forEach { day ->
                        ForecastLine(day.date.format(dayFormat),"${day.min}° / ${day.max}°",day.rain,day.code)
                    }
                }
                TextButton({ open("https://open-meteo.com/") }) {
                    Text("Open-Meteo  ·  ${data.time.toLocalTime()}",style=MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable private fun ForecastLine(label:String,degrees:String,rain:Int?,code:Int?=null) {
    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(label,Modifier.weight(1.3f),fontSize=13.sp)
        if(code!=null) {
            val (icon,description)=conditions(code)
            Icon(icon,description,Modifier.size(18.dp))
        }
        Text(degrees,Modifier.weight(1f),fontSize=13.sp)
        Icon(Icons.Default.WaterDrop,null,Modifier.size(14.dp),tint=MaterialTheme.colorScheme.primary)
        Text(percent(rain),fontSize=13.sp)
    }
}
