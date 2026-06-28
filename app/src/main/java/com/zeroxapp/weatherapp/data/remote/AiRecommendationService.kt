package com.zeroxapp.weatherapp.data.remote

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.zeroxapp.weatherapp.BuildConfig
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import javax.inject.Inject
import javax.inject.Singleton

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatRequest(
    val model: String = "meta/llama-3.1-8b-instruct",
    val messages: List<ChatMessage>,
    val temperature: Double = 0.3,
    @SerializedName("max_tokens") val maxTokens: Int = 600
)

data class ChatResponse(
    val choices: List<ChoiceDto>
)

data class ChoiceDto(
    val message: MessageDto
)

data class MessageDto(
    val content: String
)

interface NvidiaNimApi {
    @POST("chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authHeader: String,
        @Body request: ChatRequest
    ): ChatResponse
}

@Singleton
class AiRecommendationService @Inject constructor(
    private val api: NvidiaNimApi,
    private val gson: Gson
) {
    suspend fun getRecommendations(
        city: String,
        temp: Int,
        condition: String,
        humidity: Int,
        windSpeed: Double,
        uvIndex: Double,
        aqi: Int?
    ): String {
        if (BuildConfig.NVIDIA_NIMS_API_KEY.isBlank()) {
            return generateLocalFallback(temp, condition, humidity, windSpeed, uvIndex, aqi)
        }

        val prompt = """
            City: $city
            Temperature: $temp°C
            Condition: $condition
            Humidity: $humidity%
            Wind Speed: $windSpeed km/h
            UV Index: $uvIndex
            Air Quality Index (AQI): ${aqi ?: "Unknown"}

            Generate a recommendation for the following activities:
            - Running
            - Walking
            - Cycling
            - Driving
            - Travel
            - Workout
            - Outdoor Activities

            Rules:
            1. Return ONLY a valid JSON object. No extra text, explanation, or markdown backticks.
            2. Keys MUST be: "Running", "Walking", "Cycling", "Driving", "Travel", "Workout", "Outdoor Activities".
            3. Values must be short, actionable advice (maximum 10 words per activity).
        """.trimIndent()

        val request = ChatRequest(
            messages = listOf(
                ChatMessage(role = "system", content = "You are SkyCast, a premium AI weather advisor. You output ONLY valid raw JSON with specific keys and concise weather recommendations."),
                ChatMessage(role = "user", content = prompt)
            )
        )

        return runCatching {
            val authHeader = "Bearer ${BuildConfig.NVIDIA_NIMS_API_KEY}"
            val response = api.chatCompletions(authHeader, request)
            val content = response.choices.firstOrNull()?.message?.content?.trim().orEmpty()
            
            // Clean up any potential markdown code blocks returned by LLM
            val cleanJson = content
                .replace("```json", "")
                .replace("```", "")
                .trim()
            
            // Verify if it is valid JSON
            gson.fromJson(cleanJson, Map::class.java)
            cleanJson
        }.getOrElse {
            generateLocalFallback(temp, condition, humidity, windSpeed, uvIndex, aqi)
        }
    }

    private fun generateLocalFallback(
        temp: Int,
        condition: String,
        humidity: Int,
        windSpeed: Double,
        uvIndex: Double,
        aqi: Int?
    ): String {
        val cond = condition.lowercase()
        val isRainy = "rain" in cond || "drizzle" in cond || "shower" in cond
        val isStormy = "thunder" in cond || "storm" in cond
        val isSnowy = "snow" in cond || "blizzard" in cond
        val isFoggy = "fog" in cond || "mist" in cond || "haze" in cond
        
        val running = when {
            isStormy -> "Thunderstorm danger. Do not run outdoors today."
            isRainy -> "Wet pathways. Opt for treadmill running indoors."
            isSnowy -> "Slippery underfoot. Wear trail shoes or run inside."
            temp < 0 -> "Freezing cold. Dress in warm thermal layers."
            temp > 35 -> "Extreme heat hazard. Exercise in air conditioning."
            else -> "Perfect temperature for a refreshing outdoor run."
        }

        val walking = when {
            isStormy -> "Severe weather hazard. Stay indoors for safety."
            isRainy -> "Light rain possible. Carry an umbrella or raincoat."
            isFoggy -> "Low visibility. Walk on lit sidewalks only."
            else -> "Comfortable weather for a relaxing stroll outside."
        }

        val cycling = when {
            isStormy -> "Danger: high winds and lightning risk. Avoid riding."
            isRainy -> "Slippery roads. Cycle with reduced speed and caution."
            windSpeed > 30 -> "Strong headwinds. Hard work; stay alert."
            else -> "Great weather conditions for cycling and trail riding."
        }

        val driving = when {
            isStormy -> "High accident risk. Delay driving until storm passes."
            isRainy -> "Wet road surfaces. Maintain double safety distance."
            isFoggy -> "Dense fog. Use fog lights and drive slowly."
            isSnowy -> "Icy roads. Drive carefully or use winter tires."
            else -> "Clear skies and good dry road grip today."
        }

        val travel = when {
            isStormy -> "Expect significant flight and train delays. Check alerts."
            isSnowy -> "Road closures possible. Avoid long-distance journeys."
            isFoggy -> "Delays possible due to low visibility conditions."
            else -> "Favorable conditions. Perfect timing for travels."
        }

        val workout = when {
            isStormy || isRainy || temp < 5 || temp > 32 -> "Weather unsuitable outside. Perfect day for home gym workouts."
            else -> "Enjoy an outdoor bodyweight workout in the fresh air."
        }

        val outdoors = when {
            isStormy -> "Danger: lightning risk. Avoid all outdoor ventures."
            aqi != null && aqi > 4 -> "Poor air quality. Stay indoors to protect health."
            uvIndex > 8.0 -> "Extreme UV. Stay in the shade; apply sunscreen."
            isRainy -> "Bring rain protection if participating in outdoor events."
            else -> "Excellent weather for picnics, parks, and outdoor fun."
        }

        val map = mapOf(
            "Running" to running,
            "Walking" to walking,
            "Cycling" to cycling,
            "Driving" to driving,
            "Travel" to travel,
            "Workout" to workout,
            "Outdoor Activities" to outdoors
        )
        return gson.toJson(map)
    }
}
