package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiManager {
    private const val TAG = "GeminiManager"
    private const val MODEL_NAME = "gemini-3.5-flash"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Queries the chat model with custom items & traits and returns a formulated strategy advice.
     */
    suspend fun queryTftCoach(
        selectedItems: List<String>,
        selectedTraits: List<String>,
        additionalContext: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // If the API Key is empty or placeholder, generate an authentic local Challenger coaching response
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            Log.d(TAG, "API Key is empty or default placeholder. Using local simulation.")
            return@withContext simulateChallengerResponse(selectedItems, selectedTraits, additionalContext)
        }

        val prompt = designPrompt(selectedItems, selectedTraits, additionalContext)

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"

            // Construct JSON request using native Android JSON classes for maximum stability
            val rootJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partText = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partText)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val generationConfig = JSONObject().apply {
                    put("temperature", 0.7)
                }
                put("generationConfig", generationConfig)

                // Optional system instruction
                val systemInstruction = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partText = JSONObject().apply {
                            put("text", "You are a professional TFT Challenger Coach. Speak in clean, witty esports gamer terminology (use terms like 'pivot', 'fast 8', 'BiS items', 'frontline/backline', 'flex'). Keep answers actionable, short, to-the-point, with clear bold headers. Limit response to 120 words.")
                        }
                        put(partText)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstruction)
            }

            val requestBody = rootJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val errMsg = "HTTP Error ${response.code}: $body"
                    Log.e(TAG, errMsg)
                    return@withContext "I encountered a minor network glitch from the Rift (HTTP ${response.code}). Let's fallback to our local tactical system:\n\n" +
                            simulateChallengerResponse(selectedItems, selectedTraits, additionalContext)
                }

                val jsonResponse = JSONObject(body)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "No training advice acquired. Hold your board!")
                        }
                    }
                }
                "Challenger Coach database returned no text results. Pivot into generic Sentinel frontlines and slam item stacks!"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed calling Gemini API", e)
            "Riot Server Delay! Falling back to local offline tactical advice:\n\n" +
                    simulateChallengerResponse(selectedItems, selectedTraits, additionalContext)
        }
    }

    private fun designPrompt(items: List<String>, traits: List<String>, context: String): String {
        return """
            The player is asking for advice in Teamfight Tactics (Set 13: Into the Arcane).
            
            - Selected Items they have slammable / on bench: ${items.joinToString(", ").ifEmpty { "None" }}
            - Traits or champions they want to draft play around: ${traits.joinToString(", ").ifEmpty { "Default Flex" }}
            - Current game situation details: ${context.ifEmpty { "None" }}
            
            Answer these 3 strategic aspects clearly:
            1. **Primary Pivot Comp**: What best Set 13 comp should they match into? (e.g., Chem-Baron Sevika, Enforcer Caitlyn, Rebel Jinx, or Academy Heimerdinger).
            2. **Perfect Item Slam**: Which of their selected items is BiS (Best in Slot) or which items should they combine next?
            3. **Late-game positioning hint**: A quick hex placement coordinate advice for their primary carries or tanks.
        """.trimIndent()
    }

    private fun simulateChallengerResponse(
        items: List<String>,
        traits: List<String>,
        context: String
    ): String {
        val hasAp = items.any { it.contains("Rabadon") || it.contains("Blue Buff") || it.contains("Jeweled") || it.contains("Shojin") }
        val hasAd = items.any { it.contains("Infinity") || it.contains("Deathblade") || it.contains("Bloodthirster") || it.contains("Titan") }
        val hasTank = items.any { it.contains("Warmog") || it.contains("Stoneplate") || it.contains("Sunfire") || it.contains("Bramble") }

        val hasChem = traits.any { it.contains("Chem") }
        val hasFamily = traits.any { it.contains("Family") || it.contains("Rebel") }
        val hasEnforcer = traits.any { it.contains("Enforcer") || it.contains("Sniper") }

        return buildString {
            append("### 🏆 Challenger Coach Analysis\n\n")

            if (hasAp || traits.contains("Academy") || traits.contains("Visionary")) {
                append("**1. Suggested Pivot:** Pivot hard towards **Academy Visionary Heimer**. Your AP items are optimal on Heimerdinger. Slow roll at Level 7 to three-star Heimerdinger, then search for Mel 5-cost to clean up late-game lobbies!\n\n")
                append("**2. Item Priorities:** Slam **Blue Buff** on Heimerdinger immediately. If you have extra staff/rods, build **Rabadon's Deathcap** to skyrocket rocket damage.\n\n")
            } else if (hasAd || hasChem || hasFamily) {
                append("**1. Suggested Pivot:** Run **Chem-Baron Sevika Carry** or **Rebel Jinx Reroll**. Sevika acts as a fantastic hybrid melee slaughterer with Shimmer cashing rewards.\n\n")
                append("**2. Item Priorities:** Slam **Bloodthirster** and **Titan's Resolve** on Sevika for extreme survivability. Slam any secondary AD items on Jinx on the backline.\n\n")
            } else if (hasEnforcer || traits.contains("Conqueror")) {
                append("**1. Suggested Pivot:** Look for **Enforcer Caitlyn Snipe** at Fast-8/9. Frontline Vi and secondary carry Ambessa while Caitlyn executes the furthest targets.\n\n")
                append("**2. Item Priorities:** Your AD items (like **Deathblade** or **Infinity Edge**) fit perfectly on Caitlyn. Ensure Vi gets a **Gargoyle Stoneplate** to soak physical lobbies.\n\n")
            } else {
                append("**1. Suggested Pivot:** Go **Chem-Baron Flex**. Win-streak early if possible, otherwise lose-streak with 3 Chem-Barons to hit the 50-stack shimmer weapon cashout. Level to 8, slide raw 5-cost units, and stomp the lobby!\n\n")
                append("**2. Item Priorities:** Focus on slamming **Warmog's Armor** representing generic strong frontline, then flex items on Sevika or Caitlyn.\n\n")
            }

            append("**3. Hex Positioning Tip:** Place your main tank (like Vander or Blitzcrank) on **Hex Row 3, Column 3 (Center Front)**. Place carrying mages/snipers deep in corners (Row 0, Col 0 or Col 6) to insulate from Ambusher jumps.")
        }
    }
}
