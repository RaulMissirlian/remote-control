package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ControlElementId
import com.example.model.ControllerCustomization
import com.example.model.ControllerProfile
import com.example.model.ElementPlacement
import com.example.model.GamepadButton
import com.example.model.StickTuning
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tv_gamepad_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val PROFILE = stringPreferencesKey("controller_profile")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val LAST_TV_ADDRESS = stringPreferencesKey("last_tv_address")
        val LAST_TV_NAME = stringPreferencesKey("last_tv_name")

        fun placementsKey(profile: ControllerProfile, isLandscape: Boolean): Preferences.Key<String> =
            stringPreferencesKey("placements_${profile.name}_${if (isLandscape) "land" else "port"}")

        fun mappingKey(profile: ControllerProfile): Preferences.Key<String> =
            stringPreferencesKey("button_mapping_${profile.name}")

        fun stickTuningKey(profile: ControllerProfile): Preferences.Key<String> =
            stringPreferencesKey("stick_tuning_${profile.name}")
    }

    val selectedProfile: Flow<ControllerProfile> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.PROFILE]) {
            ControllerProfile.XBOX.name -> ControllerProfile.XBOX
            ControllerProfile.KEYBOARD_MOUSE.name -> ControllerProfile.KEYBOARD_MOUSE
            else -> ControllerProfile.PLAYSTATION
        }
    }

    val hapticsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HAPTICS_ENABLED] ?: true
    }

    val lastTvName: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_TV_NAME]
    }

    val allCustomizations: Flow<Map<Pair<ControllerProfile, Boolean>, ControllerCustomization>> =
        context.dataStore.data.map { prefs ->
            buildMap {
                for (profile in ControllerProfile.entries) {
                    val mapping = decodeButtonMapping(prefs[Keys.mappingKey(profile)])
                    val tuning = decodeStickTuning(prefs[Keys.stickTuningKey(profile)])
                    for (landscape in listOf(false, true)) {
                        val placements = decodePlacements(prefs[Keys.placementsKey(profile, landscape)])
                        put(
                            profile to landscape,
                            ControllerCustomization(
                                placements = placements,
                                buttonMapping = mapping,
                                stickTuning = tuning
                            )
                        )
                    }
                }
            }
        }

    suspend fun setProfile(profile: ControllerProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE] = profile.name
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun saveLastTv(name: String, address: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_TV_NAME] = name
            prefs[Keys.LAST_TV_ADDRESS] = address
        }
    }

    suspend fun updatePlacements(
        profile: ControllerProfile,
        isLandscape: Boolean,
        placements: Map<ControlElementId, ElementPlacement>
    ) {
        context.dataStore.edit { prefs ->
            val key = Keys.placementsKey(profile, isLandscape)
            if (placements.isEmpty()) {
                prefs.remove(key)
            } else {
                prefs[key] = encodePlacements(placements)
            }
        }
    }

    suspend fun updateButtonMapping(
        profile: ControllerProfile,
        mapping: Map<GamepadButton, GamepadButton>
    ) {
        context.dataStore.edit { prefs ->
            val key = Keys.mappingKey(profile)
            if (mapping.isEmpty()) {
                prefs.remove(key)
            } else {
                prefs[key] = encodeButtonMapping(mapping)
            }
        }
    }

    suspend fun updateStickTuning(
        profile: ControllerProfile,
        tuning: StickTuning
    ) {
        context.dataStore.edit { prefs ->
            val key = Keys.stickTuningKey(profile)
            if (tuning == StickTuning()) {
                prefs.remove(key)
            } else {
                prefs[key] = "${tuning.deadzone}|${tuning.sensitivity}|${tuning.invertRightY}"
            }
        }
    }

    suspend fun resetAllCustomizations(profile: ControllerProfile, isLandscape: Boolean) {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.placementsKey(profile, isLandscape))
            prefs.remove(Keys.mappingKey(profile))
            prefs.remove(Keys.stickTuningKey(profile))
        }
    }

    private fun encodePlacements(map: Map<ControlElementId, ElementPlacement>): String =
        map.entries.joinToString(";") { (id, p) ->
            "${id.name}:${p.offsetX},${p.offsetY},${p.scale},${p.visible}"
        }

    private fun decodePlacements(raw: String?): Map<ControlElementId, ElementPlacement> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(";").forEach { entry ->
                val parts = entry.split(":")
                if (parts.size != 2) return@forEach
                val id = runCatching { ControlElementId.valueOf(parts[0]) }.getOrNull() ?: return@forEach
                val nums = parts[1].split(",")
                if (nums.size != 4) return@forEach
                val ox = nums[0].toFloatOrNull() ?: 0f
                val oy = nums[1].toFloatOrNull() ?: 0f
                val sc = (nums[2].toFloatOrNull() ?: 1f).coerceIn(0.65f, 1.45f)
                val vis = nums[3].toBooleanStrictOrNull() ?: true
                put(id, ElementPlacement(ox, oy, sc, vis))
            }
        }
    }

    private fun encodeButtonMapping(map: Map<GamepadButton, GamepadButton>): String =
        map.entries.joinToString(";") { (k, v) -> "${k.name}=${v.name}" }

    private fun decodeButtonMapping(raw: String?): Map<GamepadButton, GamepadButton> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(";").forEach { entry ->
                val parts = entry.split("=")
                if (parts.size != 2) return@forEach
                val src = runCatching { GamepadButton.valueOf(parts[0]) }.getOrNull() ?: return@forEach
                val dst = runCatching { GamepadButton.valueOf(parts[1]) }.getOrNull() ?: return@forEach
                if (src != dst) put(src, dst)
            }
        }
    }

    private fun decodeStickTuning(raw: String?): StickTuning {
        if (raw.isNullOrBlank()) return StickTuning()
        val parts = raw.split("|")
        if (parts.size != 3) return StickTuning()
        return StickTuning(
            deadzone = (parts[0].toFloatOrNull() ?: 0.08f).coerceIn(0f, 0.35f),
            sensitivity = (parts[1].toFloatOrNull() ?: 1.0f).coerceIn(0.5f, 1.6f),
            invertRightY = parts[2].toBooleanStrictOrNull() ?: false
        )
    }
}
