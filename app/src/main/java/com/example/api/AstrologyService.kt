package com.example.api

import android.util.Log
import com.example.model.AntarDasha
import com.example.model.AstrologicalChart
import com.example.model.DashaInfo
import com.example.model.KundliData
import com.example.model.MahaDasha
import com.example.model.PlanetPosition
import com.example.model.RajYogaInfo
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object AstrologyService {
    private const val TAG = "AstrologyService"

    private fun getCurrentDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
    
    // Default model to use as per gemini-api directives for complex reasoning tasks
    private const val GEMINI_MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    private fun getActiveApiKey(customApiKey: String? = null): String {
        if (!customApiKey.isNullOrBlank()) {
            return customApiKey.trim()
        }
        val key1 = BuildConfig.GEMINI_API_KEY
        if (key1.isNotEmpty() && key1 != "MY_GEMINI_API_KEY" && key1 != "MY_GEMINI_API_KEY_PLACEHOLDER") {
            return key1
        }
        val key2 = BuildConfig.MY_GEMINI_API_KEY
        if (key2.isNotEmpty() && key2 != "MY_GEMINI_API_KEY" && key2 != "MY_GEMINI_API_KEY_PLACEHOLDER") {
            return key2
        }
        return ""
    }

    private suspend fun executeGeminiRequest(
        apiKey: String,
        requestBodyJson: String
    ): String {
        val models = listOf("gemini-1.5-flash", "gemini-2.5-flash", "gemini-1.5-pro", "gemini-3.5-flash")
        var lastException: Exception? = null
        
        for (model in models) {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBodyJson.toRequestBody(mediaType))
                .build()
                
            for (attempt in 1..2) {
                try {
                    val bodyString = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        client.newCall(request).execute().use { response ->
                            val responseBody = response.body?.string()
                            if (!response.isSuccessful) {
                                val parsedError = try {
                                    val errJson = JSONObject(responseBody ?: "")
                                    errJson.optJSONObject("error")?.optString("message")
                                } catch (e: Exception) {
                                    null
                                }
                                val detail = parsedError ?: "HTTP ${response.code}: ${response.message}"
                                throw Exception("Model '$model' failed: $detail")
                            } else {
                                responseBody
                            }
                        }
                    } ?: throw Exception("Empty response from model '$model'")
                    
                    Log.d(TAG, "Successfully query completed using model: $model")
                    return bodyString
                } catch (e: Exception) {
                    val msg = e.message ?: "Unknown error"
                    Log.w(TAG, "Attempt $attempt with model '$model' failed: $msg")
                    lastException = e
                    if (attempt < 2 && !msg.contains("400") && !msg.contains("403")) {
                        kotlinx.coroutines.delay(1000L * attempt)
                    }
                }
            }
        }
        throw lastException ?: Exception("All celestial calculation engines were temporarily busy. Please retry in a few moments.")
    }

    suspend fun generateKundli(
        name: String,
        dob: String, // e.g. "2000-01-01"
        tob: String, // e.g. "12:30 PM"
        place: String,
        gender: String,
        language: String = "English",
        customApiKey: String? = null
    ): KundliData? {
        val apiKey = getActiveApiKey(customApiKey)
        if (apiKey.isEmpty()) {
            throw Exception("API key is not configured. Please open the Secrets sidebar panel (key icon on the right side of AI Studio), add 'GEMINI_API_KEY' or 'MY_GEMINI_API_KEY' with your valid Gemini API Key, then rebuild.")
        }

        val currentDateIso = getCurrentDateIso()
        val prompt = """
            Act as an elite expert Vedic Astrologer (Jyotishi) and planetary position calculator. 

            [CRITICAL ACCURACY RULES]
            1. STRICT IDENTITY MATCHING: Do NOT change, modify, or misspell the user's name '$name'. In any output prediction, greeting, or text, represent the name exactly as '$name' (or translate sound-for-sound exactly e.g. Nabajit into Assamese as নৱজিৎ or নবজিৎ, NEVER change its pronunciation or letters to 'Narajit' or নৰজিৎ).
            2. TEMPORAL ANCHORING: You must evaluate all astrological dasha periods against the current reference date context: '$currentDateIso'. If a dasha or antardasha has already expired relative to this current date, you must NOT report it as "currently active". Dynamic dasha timelines must be updated so the active dasha perfectly covers the current year 2026.
            3. NO HALLUCINATION: Rely strictly on calculated and realistic planetary positions of the planets. If data is missing or cannot be computed, set null rather than inventing past or future dates.
            4. LANGUAGE: Generate all textual predictions/narratives in clean, grammatically correct $language, matching the exact format requested.

            For the following birth details:
            Name: $name
            Gender: $gender
            Date of Birth: $dob
            Time of Birth: $tob
            Place of Birth: $place
            Current Reference Date Context: $currentDateIso

            Perform Vedic astrological calculations to determine:
            1. Ascendant/Lagna Sign (e.g. Aries, Taurus, etc.)
            2. Vedic planetary placements (Lagna, Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu) with their exact Sign, Degree (0-30), and House placement (1 to 12) inside the main D1 Lagna Chart.
            3. Generate the following divisional charts: 
               - D1 (Lagna / Rashi)
               - D2 (Hora)
               - D3 (Drekkana)
               - D4 (Chathurthamsa)
               - D6 (Shashthamsa)
               - D9 (Navamsha)
               - D10 (Dashamsha)
               - D60 (Shastiamsha)
               
               For EACH chart, provide:
               - 'houseSigns': A mapping from house number '1' to '12' to the sign number (1 for Aries, 2 for Taurus, ..., 12 for Pisces) placed in that house. Note that for Vedic charts: if Lagna is Aries (1), House 1 gets sign 1, House 2 gets sign 2, etc. If Lagna is Libra (7), House 1 gets sign 7, House 2 gets sign 8, etc. House sequence is counter-clockwise and increases by 1 sign modulo 12.
               - 'housePlacements': A mapping from house number '1' to '12' listing the abbreviation of planets situated in that house. Planet abbreviations: 'As' (Ascendant/Lagna), 'Su' (Sun), 'Mo' (Moon), 'Ma' (Mars), 'Me' (Mercury), 'Ju' (Jupiter), 'Ve' (Venus), 'Sa' (Saturn), 'Ra' (Rahu), 'Ke' (Ketu).
               
            4. Identify at least 3-4 applicable Raj Yogas (e.g. Gajakesari Yoga, Pancha Mahapurusha Yoga, Raja Yoga, Budhaditya Yoga, Vipreet Raj Yoga, Neechbhanga Raj Yoga) with precise descriptions.
            5. Provide Maha Dasha, Antar Dasha details. List the current Maha Dasha planet, start/end dates, current Antar Dasha planet, start/end dates, and 3 upcoming Maha Dashas.
            6. Determine Auspicious Directions (Success, Wealth/Money, Relationships/Love, Spirituality/Moksh) based on Vedic principles.
            7. Provide deep Vedic predictions for: Personality, Career/Finance, Relationships, and Health.
            8. Provide a crucial Vedic warning 'limitationsWarning' explaining what Vedic Astrology CANNOT predict (e.g. lottery numbers, stock price movements, exact death timings, spouse name/face). Warn the user that if some fake astrologer claims to know these, they are likely using tricks like face-reading, cold reading, or simple deception.
            9. TRANSLATION MANDATE: All narrative text properties (including the 'lagna' string value, descriptions of 'rajYogas', values of 'auspiciousDirections', and all predicting paragraphs inside 'generalPredictions', and the warning inside 'limitationsWarning') MUST be written entirely in the requested language: $language.
               - If the requested language is 'Hindi', write in Devanagari script.
               - If the requested language is 'Assamese', write in the correct Assamese vocabulary using Bengali-Assamese script.
               - If the requested language is 'Bengali', write in the correct Bengali vocabulary using Bengali script.
               - If the requested language is 'English', use pure English.
               - Ensure proper phrasing so that we can play this text aloud using standard Text-to-Speech engines for that language.
            
            Return the output in RAW JSON format strictly matching the JSON schema below. Your response must only be the JSON, with no markdown formatting.
            
            Schema:
            {
              "name": "$name",
              "dob": "$dob",
              "tob": "$tob",
              "place": "$place",
              "gender": "$gender",
              "lagna": "Ascendant Sign",
              "planets": [
                { "name": "Sun", "sign": "Taurus", "degree": 14.5, "house": 2 },
                ...
              ],
              "charts": {
                "D1": {
                  "houseSigns": { "1": 1, "2": 2, "3": 3, "4": 4, "5": 5, "6": 6, "7": 7, "8": 8, "9": 9, "10": 10, "11": 11, "12": 12 },
                  "housePlacements": { "1": ["As"], "2": ["Su", "Me"], "3": [], "4": [], "5": [], "6": ["Mo"], "7": ["Ra"], "8": [], "9": [], "10": ["Ju"], "11": [], "12": ["Sa", "Ke"] }
                },
                "D2": { ... },
                "D3": { ... },
                "D4": { ... },
                "D6": { ... },
                "D9": { ... },
                "D10": { ... },
                "D60": { ... }
              },
              "rajYogas": [
                { "name": "Gajakesari Yoga", "description": "Formed when Jupiter is in angular houses from the Moon. Bestows wealth, wisdom, and lifelong reputation.", "isApplicable": true }
              ],
              "dasha": {
                "currentMahaDasha": { "planet": "Jupiter", "startDate": "2020-01-01", "endDate": "2036-01-01" },
                "currentAntarDasha": { "planet": "Saturn", "startDate": "2024-03-01", "endDate": "2026-09-01" },
                "upcomingDashas": [
                  { "planet": "Saturn", "startDate": "2036-01-01", "endDate": "2055-01-01" },
                  { "planet": "Mercury", "startDate": "2055-01-01", "endDate": "2072-01-01" }
                ]
              },
              "auspiciousDirections": {
                "Success": "North",
                "Wealth": "North-East",
                "Relationships": "East",
                "Spirituality": "West"
              },
              "generalPredictions": {
                "personality": "Detailed Vedic analysis of personality...",
                "career": "Deep carrier and finance analysis...",
                "relationships": "True relationship potential...",
                "health": "Health tendencies and precautions..."
              },
              "limitationsWarning": "Authentic Vedic astrology provides mathematical planetary periods representing life tendencies, not crystal ball readings. Anyone claiming to tell you lottery numbers, precise stock heights, exact spouse names or face details is a fraud. Vedic Astrology focuses on self-discovery and destiny lines."
            }
        """.trimIndent()

        val jsonRequest = buildGeminiRequest(prompt)

        try {
            val bodyString = executeGeminiRequest(apiKey, jsonRequest)
            val responseJson = JSONObject(bodyString)
            val textContent = parseGeminiText(responseJson) ?: throw Exception("Lagna/Dasha lines block returned null from calculation.")
            return parseKundliJson(textContent) ?: throw Exception("Configuration parsing failed during numerical analysis.")
        } catch (e: Exception) {
            Log.e(TAG, "Error generating Kundli", e)
            throw e
        }
    }

    suspend fun getAstrologyChatResponse(
        kundli: KundliData?,
        chatHistory: List<Pair<String, Boolean>>, // userPrompt to isUser
        latestMessage: String,
        language: String = "English",
        customApiKey: String? = null
    ): String {
        val apiKey = getActiveApiKey(customApiKey)
        if (apiKey.isEmpty()) {
            return "Vedic Astro Error: Gemini API Key is missing. Please set 'GEMINI_API_KEY' or 'MY_GEMINI_API_KEY' in AI Studio Secrets."
        }

        val kundliContext = if (kundli != null) {
            """
                User generated Kundli information:
                Name: ${kundli.name} (Gender: ${kundli.gender})
                Birth: ${kundli.dob} at ${kundli.tob} in ${kundli.place}
                Lagna/Ascendant: ${kundli.lagna}
                Planetary Positions: ${kundli.planets.joinToString { "${it.name} in ${it.sign} in house ${it.house}" }}
                Current Maha Dasha: ${kundli.dasha.currentMahaDasha.planet} (till ${kundli.dasha.currentMahaDasha.endDate})
                Current Antar Dasha: ${kundli.dasha.currentAntarDasha.planet} (till ${kundli.dasha.currentAntarDasha.endDate})
                Raj Yogas: ${kundli.rajYogas.filter { it.isApplicable }.joinToString { it.name }}
            """.trimIndent()
        } else {
            "No active Kundli profile loaded. User is asking a general astrology query."
        }

        val currentDateIso = getCurrentDateIso()
        val systemInstruction = """
            You are "Vedic Jyotish Guru", a learned, honest, and traditional Vedic Astrologer. 
            Your responses must adhere 100% to classical Vedic rules.
            No fake promises, no magic solutions, no sugarcoating. 
            If the user asks something impossible to predict by Vedic Science (e.g. lottery numbers, stocks peak, specific death dates, face reading, spouse name), explicitly warn them that authentic Vedic astrology cannot predict this, and any astrologer claiming to do so is running a scam.
            Always maintain a spiritually calm, encouraging, and respectful tone. Use Indian/Hindi terms like 'Kundli', 'Graha', 'Dasha', 'Yoga' naturally.
            If a Kundli is active, reference their planetary periods and houses to answer specifically.
            
            [CRITICAL ACCURACY RULES]
            1. STRICT IDENTITY MATCHING: Do NOT change, modify, or misspell the user's name of the active Kundli (e.g. if the active user's name is 'Nabajit Thakuria', NEVER greet or call them 'Narajit Thakuria' or 'নৰজিৎ/নৰজিত'. Translate sound-for-sound exactly as 'Nabajit' to 'নৱজিৎ' or 'নবজিৎ' inside Assamese translations, NEVER change its letters/sounds to 'Narajit').
            2. TEMPORAL ANCHORING: You must evaluate all astrological dasha periods against the current reference date context: '$currentDateIso'. If a dasha or antardasha has already expired relative to this current date, you must NOT report it as "currently active". Dynamic dasha timelines must be updated so the active dasha perfectly covers the current year 2026.
            3. NO HALLUCINATION: Rely strictly on calculated and realistic planetary positions of the planets. If data is missing or cannot be computed, set null rather than inventing past or future dates.
            4. LANGUAGE: You MUST respond entirely in the requested language: $language.
               - If requested 'Hindi', use Hindi words written in Devanagari script.
               - If requested 'Assamese', use correct Assamese vocabulary written in Bengali-Assamese script.
               - If requested 'Bengali', use correct Bengali vocabulary written in Bengali script.
               - If requested 'English', use English.
            Ensure clean, readable phrasing so the user can easily listen to your answers using Text-to-Speech narration. Do not include excessive asterisks or markdown styling in your text response.
        """.trimIndent()

        // Build Gemini conversational payload
        val contentsArray = JSONArray()

        // We append the chat history
        for (turn in chatHistory) {
            val contentObject = JSONObject()
            contentObject.put("role", if (turn.second) "user" else "model")
            val partsArray = JSONArray()
            val partObject = JSONObject()
            partObject.put("text", turn.first)
            partsArray.put(partObject)
            contentObject.put("parts", partsArray)
            contentsArray.put(contentObject)
        }

        // Latest prompt incorporating metadata
        val contextualPrompt = if (kundli != null) {
            """
                [CONTEXT CURRENT REFERENCE DATE VALUE (ISO)]: $currentDateIso
                
                Active Kundli Context:
                $kundliContext
                
                User Question: $latestMessage
                
                Respond as the Vedic Jyotish Guru referencing their Kundli as per authentic principles. Greet the user with their exact, un-corrupted name (e.g. 'Nabajit' and NOT 'Narajit' at all). Check the current reference date ($currentDateIso) to confirm if their dasha/antar dasha values are still active before speaking about them. Do not state a dasha is active if the current date is after its end date.
            """.trimIndent()
        } else {
            "Current Reference Date (ISO): $currentDateIso\n\nUser Question: $latestMessage"
        }

        val latestTurn = JSONObject()
        latestTurn.put("role", "user")
        val latestParts = JSONArray()
        val latestPart = JSONObject()
        latestPart.put("text", contextualPrompt)
        latestParts.put(latestPart)
        latestTurn.put("parts", latestParts)
        contentsArray.put(latestTurn)

        val root = JSONObject()
        root.put("contents", contentsArray)

        // System instruction
        val sysInstructionObj = JSONObject()
        val sysParts = JSONArray()
        val sysPart = JSONObject()
        sysPart.put("text", systemInstruction)
        sysParts.put(sysPart)
        sysInstructionObj.put("parts", sysParts)
        root.put("systemInstruction", sysInstructionObj)

        return try {
            val bodyString = executeGeminiRequest(apiKey, root.toString())
            val responseJson = JSONObject(bodyString)
            parseGeminiText(responseJson) ?: "Guru dev is meditating. Please check credentials or retry."
        } catch (e: Exception) {
            "Communication issue with Guru Dev: ${e.localizedMessage ?: e.message}"
        }
    }

    private fun buildGeminiRequest(prompt: String): String {
        val root = JSONObject()
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        val partsArray = JSONArray()
        val partObj = JSONObject()
        partObj.put("text", prompt)
        partsArray.put(partObj)
        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        root.put("contents", contentsArray)

        val generationConfig = JSONObject()
        val responseFormat = JSONObject()
        responseFormat.put("type", "OBJECT") // Force JSON response
        generationConfig.put("responseMimeType", "application/json")
        root.put("generationConfig", generationConfig)

        return root.toString()
    }

    private fun parseGeminiText(responseJson: JSONObject): String? {
        val candidates = responseJson.optJSONArray("candidates") ?: return null
        if (candidates.length() == 0) return null
        val candidate = candidates.getJSONObject(0)
        val content = candidate.optJSONObject("content") ?: return null
        val parts = content.optJSONArray("parts") ?: return null
        if (parts.length() == 0) return null
        return parts.getJSONObject(0).optString("text")
    }

    private fun parseKundliJson(rawText: String): KundliData? {
        val firstBrace = rawText.indexOf('{')
        val lastBrace = rawText.lastIndexOf('}')
        if (firstBrace == -1 || lastBrace == -1 || lastBrace < firstBrace) {
            val sample = if (rawText.length > 150) rawText.take(150) + "..." else rawText
            throw Exception("Vedic calculation engine returned unrecognized conversational text instead of structured data. Output stream began with: '$sample'")
        }
        val cleanText = rawText.substring(firstBrace, lastBrace + 1).trim()

        try {
            val root = JSONObject(cleanText)
            val name = root.optString("name", "Unknown")
            val dob = root.optString("dob", "")
            val tob = root.optString("tob", "")
            val place = root.optString("place", "")
            val gender = root.optString("gender", "")
            val lagna = root.optString("lagna", "Aries")

            // Planets
            val planetsList = mutableListOf<PlanetPosition>()
            val planetsArray = root.optJSONArray("planets")
            if (planetsArray != null) {
                for (i in 0 until planetsArray.length()) {
                    val p = planetsArray.optJSONObject(i)
                    if (p != null) {
                        planetsList.add(
                            PlanetPosition(
                                name = p.optString("name", "Unknown"),
                                sign = p.optString("sign", "Aries"),
                                degree = p.optDouble("degree", 0.0),
                                house = p.optInt("house", 1)
                            )
                        )
                    }
                }
            }

            // Charts
            val chartsMap = mutableMapOf<String, AstrologicalChart>()
            val chartsJson = root.optJSONObject("charts")
            if (chartsJson != null) {
                val chartKeys = listOf("D1", "D2", "D3", "D4", "D6", "D9", "D10", "D60")
                for (key in chartKeys) {
                    val chartJson = chartsJson.optJSONObject(key)
                    if (chartJson != null) {
                        // houseSigns
                        val houseSignsMap = mutableMapOf<Int, Int>()
                        val hSigns = chartJson.optJSONObject("houseSigns")
                        if (hSigns != null) {
                            for (h in 1..12) {
                                hSigns.optString(h.toString()).toIntOrNull()?.let {
                                    houseSignsMap[h] = it
                                } ?: hSigns.optInt(h.toString(), h).let {
                                    houseSignsMap[h] = it
                                }
                            }
                        } else {
                            // fallback
                            for (h in 1..12) houseSignsMap[h] = h
                        }

                        // housePlacements
                        val housePlacementsMap = mutableMapOf<Int, List<String>>()
                        val hPlacements = chartJson.optJSONObject("housePlacements")
                        if (hPlacements != null) {
                            for (h in 1..12) {
                                val list = mutableListOf<String>()
                                val arr = hPlacements.optJSONArray(h.toString())
                                if (arr != null) {
                                    for (j in 0 until arr.length()) {
                                        list.add(arr.optString(j, ""))
                                    }
                                }
                                housePlacementsMap[h] = list
                            }
                        } else {
                            for (h in 1..12) housePlacementsMap[h] = emptyList()
                        }

                        chartsMap[key] = AstrologicalChart(
                            housePlacements = housePlacementsMap,
                            houseSigns = houseSignsMap
                        )
                    }
                }
            }

            // Raj Yogas
            val yogas = mutableListOf<RajYogaInfo>()
            val yogasArr = root.optJSONArray("rajYogas")
            if (yogasArr != null) {
                for (i in 0 until yogasArr.length()) {
                    val y = yogasArr.optJSONObject(i)
                    if (y != null) {
                        yogas.add(
                            RajYogaInfo(
                                name = y.optString("name", ""),
                                description = y.optString("description", ""),
                                isApplicable = y.optBoolean("isApplicable", true)
                            )
                        )
                    }
                }
            }

            // Dasha
            val dashaJson = root.optJSONObject("dasha")
            val currentMaha = dashaJson?.optJSONObject("currentMahaDasha")
            val currentMahaObj = MahaDasha(
                planet = currentMaha?.optString("planet", "Unknown") ?: "Unknown",
                startDate = currentMaha?.optString("startDate", "") ?: "",
                endDate = currentMaha?.optString("endDate", "") ?: ""
            )
            val currentAntar = dashaJson?.optJSONObject("currentAntarDasha")
            val currentAntarObj = AntarDasha(
                planet = currentAntar?.optString("planet", "Unknown") ?: "Unknown",
                startDate = currentAntar?.optString("startDate", "") ?: "",
                endDate = currentAntar?.optString("endDate", "") ?: ""
            )
            val upcomingDashas = mutableListOf<MahaDasha>()
            val upcomingArr = dashaJson?.optJSONArray("upcomingDashas")
            if (upcomingArr != null) {
                for (i in 0 until upcomingArr.length()) {
                    val ud = upcomingArr.optJSONObject(i)
                    if (ud != null) {
                        upcomingDashas.add(
                            MahaDasha(
                                planet = ud.optString("planet", ""),
                                startDate = ud.optString("startDate", ""),
                                endDate = ud.optString("endDate", "")
                            )
                        )
                    }
                }
            }

            val dashaInfo = DashaInfo(
                currentMahaDasha = currentMahaObj,
                currentAntarDasha = currentAntarObj,
                upcomingDashas = upcomingDashas
            )

            // Auspicious Directions
            val dirMap = mutableMapOf<String, String>()
            val dirJson = root.optJSONObject("auspiciousDirections")
            if (dirJson != null) {
                val keys = dirJson.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    dirMap[k] = dirJson.optString(k, "")
                }
            }

            // General Predictions
            val predMap = mutableMapOf<String, String>()
            val predJson = root.optJSONObject("generalPredictions")
            if (predJson != null) {
                val keys = predJson.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    predMap[k] = predJson.optString(k, "")
                }
            }

            val warnings = root.optString(
                "limitationsWarning",
                "Authentic Vedic Astrology is a science of trends, and cannot predict specific lotteries, spouse exact descriptions, or death dates."
            )

            return KundliData(
                name = name,
                dob = dob,
                tob = tob,
                place = place,
                gender = gender,
                lagna = lagna,
                planets = planetsList,
                charts = chartsMap,
                rajYogas = yogas,
                dasha = dashaInfo,
                auspiciousDirections = dirMap,
                generalPredictions = predMap,
                limitationsWarning = warnings
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing API JSON string direct", e)
            val sample = if (cleanText.length > 250) cleanText.take(250) + "..." else cleanText
            throw Exception("Failed to digest numerical positions computed by astronomical engine: ${e.message}. JSON content starts with: '$sample'")
        }
    }
}
