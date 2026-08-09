package com.nexar.hidbridge.mapping

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.profileDataStore by preferencesDataStore(name = "nexar_profiles")

class MappingRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val profilesKey = stringPreferencesKey("profiles")
    private val activeKey = stringPreferencesKey("active_profile")

    val profiles: Flow<List<ControllerProfile>> = context.profileDataStore.data.map { preferences ->
        preferences[profilesKey]?.let { encoded ->
            runCatching { json.decodeFromString<List<ControllerProfile>>(encoded) }.getOrNull()
        } ?: listOf(ControllerProfile.default())
    }

    val activeProfileId: Flow<String> = context.profileDataStore.data.map { preferences ->
        preferences[activeKey] ?: ControllerProfile.default().id
    }

    suspend fun saveProfile(profile: ControllerProfile) {
        context.profileDataStore.edit { preferences ->
            val current = preferences[profilesKey]?.let {
                runCatching { json.decodeFromString<List<ControllerProfile>>(it) }.getOrDefault(emptyList())
            }.orEmpty()
            val next = (current.filterNot { it.id == profile.id } + profile).ifEmpty {
                listOf(ControllerProfile.default())
            }
            preferences[profilesKey] = json.encodeToString(next)
            preferences[activeKey] = profile.id
        }
    }

    suspend fun deleteProfile(id: String) {
        if (id == ControllerProfile.default().id) return
        context.profileDataStore.edit { preferences ->
            val current = preferences[profilesKey]?.let {
                runCatching { json.decodeFromString<List<ControllerProfile>>(it) }.getOrDefault(emptyList())
            }.orEmpty()
            val next = (current.filterNot { it.id == id } + ControllerProfile.default())
                .distinctBy { it.id }
            preferences[profilesKey] = json.encodeToString(next)
            preferences[activeKey] = ControllerProfile.default().id
        }
    }

    suspend fun selectProfile(id: String) {
        context.profileDataStore.edit { it[activeKey] = id }
    }
}