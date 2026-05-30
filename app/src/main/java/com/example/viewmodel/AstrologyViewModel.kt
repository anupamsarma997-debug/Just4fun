package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.AstrologyService
import com.example.model.KundliData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

class AstrologyViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
    private val TAG = "AstrologyViewModel"
    private val prefs = application.getSharedPreferences("AstrologyPrefs", Context.MODE_PRIVATE)

    // TextToSpeech States
    private var tts: TextToSpeech? = null
    var isTtsReady by mutableStateOf(false)
        private set

    var currentlyPlayingText by mutableStateOf<String?>(null)
        private set

    // Language State
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage

    // Custom API Key & Saved Profiles Caching States
    var userGeminiApiKey by mutableStateOf("")
    private val _savedProfilesMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val savedProfilesMap: StateFlow<Map<String, String>> = _savedProfilesMap

    // Form inputs
    var inputName by mutableStateOf("")
    var inputDobDay by mutableStateOf("")
    var inputDobMonth by mutableStateOf("")
    var inputDobYear by mutableStateOf("")
    var inputTobHour by mutableStateOf("")
    var inputTobMin by mutableStateOf("")
    var inputTobAmPm by mutableStateOf("AM")
    var inputPlace by mutableStateOf("")
    var inputGender by mutableStateOf("Male")

    // Core States
    private val _kundliData = MutableStateFlow<KundliData?>(null)
    val kundliData: StateFlow<KundliData?> = _kundliData

    private val _selectedChartType = MutableStateFlow("D1")
    val selectedChartType: StateFlow<String> = _selectedChartType

    private val _chatHistory = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())
    val chatHistory: StateFlow<List<Pair<String, Boolean>>> = _chatHistory

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating

    private val _isSendingChat = MutableStateFlow(false)
    val isSendingChat: StateFlow<Boolean> = _isSendingChat

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        // Load language setting saved earlier
        val langCode = prefs.getString("app_language_code", "en")
        _currentLanguage.value = AppLanguage.values().find { it.code == langCode } ?: AppLanguage.ENGLISH

        userGeminiApiKey = prefs.getString("user_gemini_api_key", "") ?: ""
        loadSavedProfiles()
        loadCachedKundli()

        // Init TTS
        try {
            tts = TextToSpeech(application, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed creating TTS engine instance", e)
        }
    }

    override fun onInit(status: Int) {
        viewModelScope.launch {
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                setTtsLanguageForCurrentAppLanguage()
            } else {
                Log.e(TAG, "Initialization of TTS failed with status $status")
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
        prefs.edit().putString("app_language_code", lang.code).apply()
        if (isTtsReady) {
            setTtsLanguageForCurrentAppLanguage()
        }
        stopSpeaking()
    }

    fun speak(text: String) {
        if (!isTtsReady || tts == null) {
            Log.e(TAG, "TTS not ready or uninitialized")
            return
        }

        // Strip simple markdown characters so read back sounds natural
        val cleanText = text
            .replace(Regex("[*#_`~>•]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleanText.isEmpty()) return

        if (currentlyPlayingText == text) {
            stopSpeaking()
        } else {
            stopSpeaking() // stop previous playing track
            currentlyPlayingText = text
            setTtsLanguageForCurrentAppLanguage()
            try {
                tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "VedicKundliSpeechId")
            } catch (e: Exception) {
                Log.e(TAG, "TTS speak failed", e)
            }
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "TTS stop failed", e)
        }
        currentlyPlayingText = null
    }

    private fun setTtsLanguageForCurrentAppLanguage() {
        val locale = when (_currentLanguage.value) {
            AppLanguage.ENGLISH -> Locale.US
            AppLanguage.HINDI -> Locale("hi", "IN")
            AppLanguage.BENGALI -> Locale("bn", "IN")
            AppLanguage.ASSAMESE -> Locale("bn", "IN") // Bengali TTS language engine functions excellently for Assamese too
        }
        try {
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Set fallback
                if (_currentLanguage.value == AppLanguage.ASSAMESE) {
                    tts?.setLanguage(Locale("bn", "IN"))
                } else {
                    tts?.setLanguage(Locale.US)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed setting language on engine", e)
        }
    }

    fun selectChart(chartType: String) {
        _selectedChartType.value = chartType
    }

    fun generateKundli() {
        val name = inputName.trim()
        val day = inputDobDay.trim()
        val month = inputDobMonth.trim()
        val year = inputDobYear.trim()
        val hour = inputTobHour.trim()
        val min = inputTobMin.trim()
        val amPm = inputTobAmPm
        val place = inputPlace.trim()
        val gender = inputGender

        if (name.isEmpty() || day.isEmpty() || month.isEmpty() || year.isEmpty() ||
            hour.isEmpty() || min.isEmpty() || place.isEmpty()) {
            _errorMessage.value = when(_currentLanguage.value) {
                AppLanguage.ENGLISH -> "Please fill all fields."
                AppLanguage.HINDI -> "इस समय सभी जानकारी आवश्यक हैं!"
                AppLanguage.ASSAMESE -> "অনুগ্ৰহ কৰি সকলো তথ্য সম্পূৰ্ণ কৰক।"
                AppLanguage.BENGALI -> "দয়া করে সবগুলি তথ্য পূরণ করুন।"
            }
            return
        }

        val dob = "$year-$month-$day"
        val tob = "$hour:$min $amPm"

        // Build unique caching key representing coordinates & language
        val keyOfProfile = "${name.lowercase().trim()}_${dob}_${tob.trim().replace("\\s+".toRegex(), "")}_${place.lowercase().trim()}_${gender.lowercase()}_${_currentLanguage.value.promptName.lowercase()}"
        
        if (_savedProfilesMap.value.containsKey(keyOfProfile)) {
            Log.d(TAG, "Instant load via local cache hit: $keyOfProfile")
            selectSavedProfile(keyOfProfile)
            _errorMessage.value = null
            return
        }

        _errorMessage.value = null
        _isGenerating.value = true

        viewModelScope.launch {
            try {
                val data = AstrologyService.generateKundli(
                    name = name,
                    dob = dob,
                    tob = tob,
                    place = place,
                    gender = gender,
                    language = _currentLanguage.value.promptName,
                    customApiKey = userGeminiApiKey.takeIf { it.isNotBlank() }
                )
                if (data != null) {
                    _kundliData.value = data
                    cacheKundli(data, keyOfProfile)
                    // Reset chat history upon loading a new Kundli
                    _chatHistory.value = emptyList()
                } else {
                    _errorMessage.value = "Unable to compute planetary lines. Check your Gemini API Key or try again!"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during generation", e)
                _errorMessage.value = "Error connecting to astronomical engine: ${e.localizedMessage}"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(Pair(text, true)) // Add user turn
        _chatHistory.value = currentHistory

        _isSendingChat.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = AstrologyService.getAstrologyChatResponse(
                    kundli = _kundliData.value,
                    chatHistory = currentHistory.dropLast(1), // Send previous turns to Gemini
                    latestMessage = text,
                    language = _currentLanguage.value.promptName,
                    customApiKey = userGeminiApiKey.takeIf { it.isNotBlank() }
                )
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add(Pair(response, false)) // Add Guru response
                _chatHistory.value = updatedHistory
            } catch (e: Exception) {
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add(Pair("Forgive me, the celestial lines are faint currently. Please ask again.", false))
                _chatHistory.value = updatedHistory
            } finally {
                _isSendingChat.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TTS session in ViewModel", e)
        }
    }

    fun clearActiveProfile() {
        _kundliData.value = null
        _chatHistory.value = emptyList()
        prefs.edit().remove("cached_kundli_json").apply()
    }

    fun saveUserApiKey(key: String) {
        userGeminiApiKey = key.trim()
        prefs.edit().putString("user_gemini_api_key", userGeminiApiKey).apply()
    }

    private fun loadSavedProfiles() {
        val mapStr = prefs.getString("all_saved_profiles_map", null)
        val resMap = mutableMapOf<String, String>()
        if (mapStr != null) {
            try {
                val jo = JSONObject(mapStr)
                val keys = jo.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    resMap[k] = jo.getString(k)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed loading saved profiles map", e)
            }
        }
        _savedProfilesMap.value = resMap
    }

    fun selectSavedProfile(key: String) {
        val serialized = _savedProfilesMap.value[key] ?: return
        try {
            val data = deserializeKundli(serialized)
            if (data != null) {
                _kundliData.value = data
                _chatHistory.value = emptyList()
                prefs.edit().putString("cached_kundli_json", serialized).apply()
                // Update form fields for seamless experience
                inputName = data.name
                inputPlace = data.place
                inputGender = data.gender
                _errorMessage.value = null
                
                val dobParts = data.dob.split("-")
                if (dobParts.size == 3) {
                    inputDobYear = dobParts[0]
                    inputDobMonth = dobParts[1]
                    inputDobDay = dobParts[2]
                }
                
                val tobStr = data.tob
                val spaceIdx = tobStr.indexOf(" ")
                if (spaceIdx != -1) {
                    inputTobAmPm = tobStr.substring(spaceIdx + 1).trim()
                    val timeSub = tobStr.substring(0, spaceIdx).trim()
                    val colonIdx = timeSub.indexOf(":")
                    if (colonIdx != -1) {
                        inputTobHour = timeSub.substring(0, colonIdx).trim()
                        inputTobMin = timeSub.substring(colonIdx + 1).trim()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error selecting saved profile", e)
        }
    }

    fun deleteSavedProfile(key: String) {
        val currentMap = _savedProfilesMap.value.toMutableMap()
        if (currentMap.containsKey(key)) {
            currentMap.remove(key)
            _savedProfilesMap.value = currentMap
            try {
                val jo = JSONObject()
                for ((k, v) in currentMap) {
                    jo.put(k, v)
                }
                prefs.edit().putString("all_saved_profiles_map", jo.toString()).apply()
            } catch (e: Exception) {
                Log.e(TAG, "Error saving profiles map after delete", e)
            }
            
            // If deleted profile was the active loaded profile, clear active
            val activeData = _kundliData.value
            if (activeData != null) {
                val activeDob = activeData.dob
                val activeTob = activeData.tob
                val activeKey = "${activeData.name.lowercase().trim()}_${activeDob}_${activeTob.trim().replace("\\s+".toRegex(), "")}_${activeData.place.lowercase().trim()}_${activeData.gender.lowercase()}_${_currentLanguage.value.promptName.lowercase()}"
                if (activeKey == key) {
                    clearActiveProfile()
                }
            }
        }
    }

    private fun cacheKundli(data: KundliData, keyOfProfile: String) {
        viewModelScope.launch {
            try {
                val serialized = serializeKundli(data)
                // Write active profile
                prefs.edit().putString("cached_kundli_json", serialized).apply()
                
                // Add to multi-profile cache map
                val currentMap = _savedProfilesMap.value.toMutableMap()
                currentMap[keyOfProfile] = serialized
                _savedProfilesMap.value = currentMap
                
                val jo = JSONObject()
                for ((k, v) in currentMap) {
                    jo.put(k, v)
                }
                prefs.edit().putString("all_saved_profiles_map", jo.toString()).apply()
            } catch (e: Exception) {
                Log.e(TAG, "Failed serialization caching", e)
            }
        }
    }

    private fun loadCachedKundli() {
        val cached = prefs.getString("cached_kundli_json", null) ?: return
        try {
            val data = deserializeKundli(cached)
            if (data != null) {
                _kundliData.value = data
                // Populate inputs with cached data for premium experience
                inputName = data.name
                inputPlace = data.place
                inputGender = data.gender
                
                // Parse DOB back
                val dobParts = data.dob.split("-")
                if (dobParts.size == 3) {
                    inputDobYear = dobParts[0]
                    inputDobMonth = dobParts[1]
                    inputDobDay = dobParts[2]
                }
                
                // Parse TOB back
                val tobSpaceParts = data.tob.split(" ")
                if (tobSpaceParts.size == 2) {
                    inputTobAmPm = tobSpaceParts[1]
                    val timeParts = tobSpaceParts[0].split(":")
                    if (timeParts.size == 2) {
                        inputTobHour = timeParts[0]
                        inputTobMin = timeParts[1]
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed reading cached Kundli", e)
        }
    }

    private fun serializeKundli(data: KundliData): String {
        val root = JSONObject()
        root.put("name", data.name)
        root.put("dob", data.dob)
        root.put("tob", data.tob)
        root.put("place", data.place)
        root.put("gender", data.gender)
        root.put("lagna", data.lagna)
        root.put("limitationsWarning", data.limitationsWarning)

        // Planets
        val planetsArr = org.json.JSONArray()
        for (p in data.planets) {
            val jo = JSONObject()
            jo.put("name", p.name)
            jo.put("sign", p.sign)
            jo.put("degree", p.degree)
            jo.put("house", p.house)
            planetsArr.put(jo)
        }
        root.put("planets", planetsArr)

        // Charts
        val chartsObj = JSONObject()
        for ((key, chart) in data.charts) {
            val chartObj = JSONObject()
            
            // houseSigns
            val signsObj = JSONObject()
            for ((house, sign) in chart.houseSigns) {
                signsObj.put(house.toString(), sign)
            }
            chartObj.put("houseSigns", signsObj)

            // housePlacements
            val placementsObj = JSONObject()
            for ((house, list) in chart.housePlacements) {
                val arr = org.json.JSONArray()
                list.forEach { arr.put(it) }
                placementsObj.put(house.toString(), arr)
            }
            chartObj.put("housePlacements", placementsObj)

            chartsObj.put(key, chartObj)
        }
        root.put("charts", chartsObj)

        // Raj Yogas
        val yogasArr = org.json.JSONArray()
        for (y in data.rajYogas) {
            val jo = JSONObject()
            jo.put("name", y.name)
            jo.put("description", y.description)
            jo.put("isApplicable", y.isApplicable)
            yogasArr.put(jo)
        }
        root.put("rajYogas", yogasArr)

        // Dasha
        val dashaObj = JSONObject()
        val currentMaha = JSONObject()
        currentMaha.put("planet", data.dasha.currentMahaDasha.planet)
        currentMaha.put("startDate", data.dasha.currentMahaDasha.startDate)
        currentMaha.put("endDate", data.dasha.currentMahaDasha.endDate)
        dashaObj.put("currentMahaDasha", currentMaha)

        val currentAntar = JSONObject()
        currentAntar.put("planet", data.dasha.currentAntarDasha.planet)
        currentAntar.put("startDate", data.dasha.currentAntarDasha.startDate)
        currentAntar.put("endDate", data.dasha.currentAntarDasha.endDate)
        dashaObj.put("currentAntarDasha", currentAntar)

        val upcomingArr = org.json.JSONArray()
        for (ud in data.dasha.upcomingDashas) {
            val jo = JSONObject()
            jo.put("planet", ud.planet)
            jo.put("startDate", ud.startDate)
            jo.put("endDate", ud.endDate)
            upcomingArr.put(jo)
        }
        dashaObj.put("upcomingDashas", upcomingArr)
        root.put("dasha", dashaObj)

        // Auspicious Directions
        val directionsObj = JSONObject()
        for ((k, v) in data.auspiciousDirections) {
            directionsObj.put(k, v)
        }
        root.put("auspiciousDirections", directionsObj)

        // General Predictions
        val predictionsObj = JSONObject()
        for ((k, v) in data.generalPredictions) {
            predictionsObj.put(k, v)
        }
        root.put("generalPredictions", predictionsObj)

        return root.toString()
    }

    private fun deserializeKundli(jsonStr: String): KundliData? {
        try {
            val root = JSONObject(jsonStr)
            val name = root.optString("name", "Unknown")
            val dob = root.optString("dob", "")
            val tob = root.optString("tob", "")
            val place = root.optString("place", "")
            val gender = root.optString("gender", "")
            val lagna = root.optString("lagna", "")
            val limitationsWarning = root.optString("limitationsWarning", "")

            val planets = mutableListOf<com.example.model.PlanetPosition>()
            val pArr = root.optJSONArray("planets")
            if (pArr != null) {
                for (i in 0 until pArr.length()) {
                    val jo = pArr.getJSONObject(i)
                    planets.add(
                        com.example.model.PlanetPosition(
                            name = jo.getString("name"),
                            sign = jo.getString("sign"),
                            degree = jo.getDouble("degree"),
                            house = jo.getInt("house")
                        )
                    )
                }
            }

            val charts = mutableMapOf<String, com.example.model.AstrologicalChart>()
            val cObj = root.optJSONObject("charts")
            if (cObj != null) {
                val keys = listOf("D1", "D2", "D3", "D4", "D6", "D9", "D10", "D60")
                for (key in keys) {
                    val chartJson = cObj.optJSONObject(key) ?: continue
                    
                    val signsMap = mutableMapOf<Int, Int>()
                    val sObj = chartJson.getJSONObject("houseSigns")
                    for (h in 1..12) {
                        signsMap[h] = sObj.getInt(h.toString())
                    }

                    val placementsMap = mutableMapOf<Int, List<String>>()
                    val plObj = chartJson.getJSONObject("housePlacements")
                    for (h in 1..12) {
                        val arr = plObj.getJSONArray(h.toString())
                        val list = mutableListOf<String>()
                        for (idx in 0 until arr.length()) {
                            list.add(arr.getString(idx))
                        }
                        placementsMap[h] = list
                    }

                    charts[key] = com.example.model.AstrologicalChart(
                        housePlacements = placementsMap,
                        houseSigns = signsMap
                    )
                }
            }

            val rajYogas = mutableListOf<com.example.model.RajYogaInfo>()
            val yArr = root.optJSONArray("rajYogas")
            if (yArr != null) {
                for (i in 0 until yArr.length()) {
                    val jo = yArr.getJSONObject(i)
                    rajYogas.add(
                        com.example.model.RajYogaInfo(
                            name = jo.getString("name"),
                            description = jo.getString("description"),
                            isApplicable = jo.getBoolean("isApplicable")
                        )
                    )
                }
            }

            val dashaObj = root.getJSONObject("dasha")
            val currentMaha = dashaObj.getJSONObject("currentMahaDasha")
            val maha = com.example.model.MahaDasha(
                currentMaha.getString("planet"),
                currentMaha.getString("startDate"),
                currentMaha.getString("endDate")
            )
            val currentAntar = dashaObj.getJSONObject("currentAntarDasha")
            val antar = com.example.model.AntarDasha(
                currentAntar.getString("planet"),
                currentAntar.getString("startDate"),
                currentAntar.getString("endDate")
            )
            val upcoming = mutableListOf<com.example.model.MahaDasha>()
            val upcomingArr = dashaObj.getJSONArray("upcomingDashas")
            for (i in 0 until upcomingArr.length()) {
                val jo = upcomingArr.getJSONObject(i)
                upcoming.add(
                    com.example.model.MahaDasha(
                        jo.getString("planet"),
                        jo.getString("startDate"),
                        jo.getString("endDate")
                    )
                )
            }
            val dashaInfo = com.example.model.DashaInfo(maha, antar, upcoming)

            val auspiciousDirections = mutableMapOf<String, String>()
            val directionsObj = root.optJSONObject("auspiciousDirections")
            if (directionsObj != null) {
                val keys = directionsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    auspiciousDirections[k] = directionsObj.getString(k)
                }
            }

            val generalPredictions = mutableMapOf<String, String>()
            val predictionsObj = root.optJSONObject("generalPredictions")
            if (predictionsObj != null) {
                val keys = predictionsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    generalPredictions[k] = predictionsObj.getString(k)
                }
            }

            return KundliData(
                name = name,
                dob = dob,
                tob = tob,
                place = place,
                gender = gender,
                lagna = lagna,
                planets = planets,
                charts = charts,
                rajYogas = rajYogas,
                dasha = dashaInfo,
                auspiciousDirections = auspiciousDirections,
                generalPredictions = generalPredictions,
                limitationsWarning = limitationsWarning
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed deserialization parsing", e)
            return null
        }
    }
}
