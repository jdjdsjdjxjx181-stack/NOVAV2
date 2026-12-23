package com.nova.browser.ui

import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

internal object NovaIcons {
    private fun outline(name: String, data: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(pathData = PathParser().parsePathString(data).toNodes(), stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round).build()
    val More by lazy { outline("More", "M4 12a.65.65 0 1 1 1.3 0a.65.65 0 1 1-1.3 0M11.35 12a.65.65 0 1 1 1.3 0a.65.65 0 1 1-1.3 0M18.7 12a.65.65 0 1 1 1.3 0a.65.65 0 1 1-1.3 0") }
    val SwitchGrid by lazy { outline("SwitchGrid","M4 4h6v6H4ZM14 4h6v6h-6ZM4 14h6v6H4ZM14 14h6v6h-6Z") }
    val ListRows by lazy { outline("ListRows","M3 5h4v4H3ZM3 15h4v4H3ZM11 7h10M11 17h10") }
    val SoundOn by lazy { outline("SoundOn", "M3 9h4l5-4v14l-5-4H3Z M16 9a5 5 0 0 1 0 6M19 6a9 9 0 0 1 0 12") }
    val SoundOff by lazy { outline("SoundOff", "M3 9h4l5-4v14l-5-4H3Z M16 10l5 5m0-5-5 5") }
    val Sparkle by lazy { outline("Sparkle", "M10 3Q11 12 19 13Q11 14 10 22Q9 14 1 13Q9 12 10 3Z M19 2v6m-3-3h6") }
    val Favorite by lazy { outline("Favorite", "M12 21 3.8 13C-2 6 6 0 12 6.6 18 0 26 6 20.2 13Z") }
    val SmartToy by lazy { outline("SmartToy", "M20 11a8 8 0 0 1-8 8H9l-6 3 1.5-6A8.5 8.5 0 1 1 20 11Z M8 10h8m-8 4h5") }
    val History by lazy { outline("History", "M3 10a9 9 0 1 1 2 8M3 4v6h6m3-3v5l4 2") }
    val Send by lazy { outline("Send", "M3 9 21 3l-6 18-3-9ZM12 12l9-9") }
    val Settings by lazy { outline("Settings", "M10 2h4l.8 2.6 2 .9 2.5-1 2.1 3.4-1.8 2.2v3.7l1.8 2.3-2.1 3.4-2.5-1-2 .9L14 22h-4l-.8-2.6-2-.9-2.5 1-2.1-3.4 1.8-2.3v-3.7L2.6 8l2.1-3.5 2.5 1 2-.9Z M15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 0 1 7 0") }
    val Close by lazy { outline("Close", "M5 5l14 14M5 19 19 5") }
    val Delete by lazy { outline("Delete", "M3 6h18M9 6V3h6v3m4 0-1 15H6L5 6m5 4v7m4-7v7") }
    val Download by lazy { outline("Download", "M12 2v13m-5-5 5 5 5-5M4 15v6h16v-6") }
    val WbSunny by lazy { outline("WbSunny", "M17 12a5 5 0 1 1-10 0 5 5 0 0 1 10 0ZM12 2v2m0 16v2M2 12h2m16 0h2M5 5l1 1m12 12 1 1M5 19l1-1M18 6l1-1") }
    val DarkMode by lazy { outline("DarkMode", "M21 14A9 9 0 0 1 10 3a9 9 0 1 0 11 11Z") }
    val Mic by lazy { outline("Mic", "M9 5a3 3 0 0 1 6 0v7a3 3 0 0 1-6 0ZM5 11a7 7 0 0 0 14 0m-7 7v4m-3 0h6") }
    val Cup by lazy { outline("Cup", "M4 5h13v9a6 6 0 0 1-6 6h-1a6 6 0 0 1-6-6Z M17 7h2a3.5 3.5 0 0 1 0 7h-2 M8 2h5") }
    val Thunderstorm by lazy { outline("Thunderstorm", "M14 2 4 14h7l-1 8 10-13h-7Z") }
    val Tab by lazy { outline("Tab", "M4 5h16v15H4ZM8 2h10M4 9h16") }
    val Bookmark by lazy { outline("Bookmark", "M6 3H18V21L12 17L6 21Z") }
    val Language by lazy { outline("Language", "M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12ZM2 12H22M12 2Q3 12 12 22Q21 12 12 2") }
    val Search by lazy { outline("Search", "M17 10a7 7 0 1 1-14 0a7 7 0 1 1 14 0ZM15 15L21 21") }
    val ArrowBack by lazy { outline("ArrowBack", "M20 12H4M11 5L4 12L11 19") }
    val ArrowForward by lazy { outline("ArrowForward", "M4 12H20M13 5L20 12L13 19") }
    val Home by lazy { outline("Home", "M3 10L12 3L21 10V21H15V14H9V21H3Z") }
    val Refresh by lazy { outline("Refresh", "M21 11A9 9 0 1 0 20 17M21 4V11H14") }
    val Add by lazy { outline("Add", "M12 4V20M4 12H20") }
    val ChevronRight by lazy { outline("ChevronRight", "M9 5L16 12L9 19") }
    val ExpandMore by lazy { outline("ExpandMore", "M5 9L12 16L19 9") }
    val ExpandLess by lazy { outline("ExpandLess", "M5 15L12 8L19 15") }
    val Check by lazy { outline("Check", "M4 12L10 18L20 6") }
    val OpenInNew by lazy { outline("OpenInNew", "M12 4H4V20H20V12M13 3H21V11M21 3L10 14") }
    val SportsEsports by lazy { outline("SportsEsports", "M8 5H16Q20 5 21 13L22 18Q21 22 16 16H8Q3 22 2 18L3 13Q4 5 8 5ZM6 10H10M8 8V12M15 11H15.2M18 9H18.2") }
    val Tune by lazy { outline("Tune", "M3 7H8M12 7H21M3 17H13M17 17H21M8 5H12V9H8ZM13 15H17V19H13Z") }
    val Info by lazy { outline("Info", "M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12ZM12 11V17M12 7V7.2") }
    val Palette by lazy { outline("Palette","M12 3a9 9 0 1 0 0 18h1q3 0 1.5-3T17 14h1Q22 14 21 10Q19 3 12 3ZM7 10v.6m5-4v.6m4.5 2v.6M7 15v.6") }
    val CloudQueue by lazy { outline("CloudQueue","M7 18a5 5 0 0 1-.7-10A6 6 0 0 1 18 10a4 4 0 0 1 0 8Z") }
    val MyLocation by lazy { outline("MyLocation","M19 12a7 7 0 1 1-14 0a7 7 0 1 1 14 0ZM2 12h3m14 0h3M12 2v3m0 14v3M14 12a2 2 0 1 1-4 0 2 2 0 1 1 4 0Z") }
    val BlurOn by lazy { outline("BlurOn","M4 8h16M2 12h13m3 0h4M5 16h14") }
    val Grain by lazy { outline("Grain","M5 8h.1M12 8h.1M19 8h.1M8 13h.1M15 13h.1M5 18h.1M12 18h.1M19 18h.1") }
    val Umbrella by lazy { outline("Umbrella","M2 12a10 9 0 0 1 20 0Q17 10 12 12Q7 10 2 12ZM12 2v1m0 9v7q0 4 4 1") }
    val AcUnit by lazy { outline("AcUnit","M12 2v20M3 7l18 10M3 17 21 7M9 4l3 3 3-3M9 20l3-3 3 3") }
    val WaterDrop by lazy { outline("WaterDrop","M12 2Q5 11 5 14a7 7 0 0 0 14 0Q19 11 12 2ZM8 14q0 3 3 4") }
    val ArrowDown by lazy { outline("ArrowDown","M12 4v16m-7-7 7 7 7-7") }
    val Rotate by lazy { outline("Rotate","M20 10a8 8 0 1 0-1 7M20 4v6h-6") }
    val Play by lazy { outline("Play","M5 5h14q3 0 3 3v8q0 3-3 3H5q-3 0-3-3V8q0-3 3-3ZM10 9l5 3-5 3Z") }
    val Code by lazy { outline("Code","M7 6l-5 6 5 6m10-12 5 6-5 6M14 4l-4 16") }
}
