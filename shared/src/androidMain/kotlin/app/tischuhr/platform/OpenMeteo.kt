package app.tischuhr.platform

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/** Wetterdaten von Open-Meteo (frei, ohne API-Schlüssel). */
internal object OpenMeteo {
    private val json = Json { ignoreUnknownKeys = true }

    /** Breiten- und Längengrad zu einem Ortsnamen, oder null wenn unbekannt. */
    fun geocode(city: String): Pair<Double, Double>? {
        val q = URLEncoder.encode(city.trim(), "UTF-8")
        val root = get("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=de&format=json")
        val first = root["results"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        return first.getValue("latitude").jsonPrimitive.double to first.getValue("longitude").jsonPrimitive.double
    }

    fun current(lat: Double, lon: Double): WeatherInfo {
        val root = get("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code")
        val current = root.getValue("current").jsonObject
        return WeatherInfo(
            temperatureC = current.getValue("temperature_2m").jsonPrimitive.double.roundToInt(),
            kind = kindOf(current.getValue("weather_code").jsonPrimitive.int),
        )
    }

    /** WMO-Wettercode auf unsere wenigen Symbole abbilden. */
    fun kindOf(code: Int): WeatherKind = when (code) {
        0 -> WeatherKind.CLEAR
        1, 2 -> WeatherKind.PARTLY_CLOUDY
        3 -> WeatherKind.CLOUDY
        45, 48 -> WeatherKind.FOG
        in 71..77, 85, 86 -> WeatherKind.SNOW
        in 95..99 -> WeatherKind.THUNDER
        in 51..67, in 80..82 -> WeatherKind.RAIN
        else -> WeatherKind.CLOUDY
    }

    private fun get(url: String): JsonObject {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        try {
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            return json.parseToJsonElement(conn.inputStream.bufferedReader().readText()).jsonObject
        } finally {
            conn.disconnect()
        }
    }
}
