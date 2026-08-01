package com.example.iotandroid.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsManager(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val GROUPS_KEY = stringPreferencesKey("device_info_groups")
        private val ACTIVE_GROUP_ID_KEY = stringPreferencesKey("active_group_id")
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
        private val BATCH_IO_CONFIG_KEY = stringPreferencesKey("batch_io_config")
        
        const val DEFAULT_SERVER_URL = "http://192.168.88.5:888/"
        
        val DEFAULT_GROUPS = listOf(
            DeviceInfoGroup(
                id = "group-sensor",
                name = "Sensor",
                columnKeys = listOf("uptime", "h", "t")
            ),
            DeviceInfoGroup(
                id = "group-grid",
                name = "Grid",
                columnKeys = listOf("uptime", "v", "i")
            ),
            DeviceInfoGroup(
                id = "group-error",
                name = "Error",
                columnKeys = listOf("uptime", "error")
            )
        )
    }

    val groups: Flow<List<DeviceInfoGroup>> = context.dataStore.data.map { preferences ->
        val json = preferences[GROUPS_KEY]
        if (json == null) {
            DEFAULT_GROUPS
        } else {
            try {
                val type = object : TypeToken<List<DeviceInfoGroup>>() {}.type
                gson.fromJson<List<DeviceInfoGroup>>(json, type) ?: DEFAULT_GROUPS
            } catch (_: Exception) {
                DEFAULT_GROUPS
            }
        }
    }

    val activeGroupId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACTIVE_GROUP_ID_KEY] ?: DEFAULT_GROUPS.firstOrNull()?.id
    }

    val serverUrl: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SERVER_URL_KEY] ?: DEFAULT_SERVER_URL
    }

    val batchIoConfig: Flow<Map<Long, IoCommand>> = context.dataStore.data.map { preferences ->
        val json = preferences[BATCH_IO_CONFIG_KEY]
        if (json == null) {
            emptyMap()
        } else {
            try {
                val type = object : TypeToken<Map<Long, IoCommand>>() {}.type
                gson.fromJson<Map<Long, IoCommand>>(json, type) ?: emptyMap()
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }

    suspend fun saveGroups(groups: List<DeviceInfoGroup>) {
        context.dataStore.edit { preferences ->
            preferences[GROUPS_KEY] = gson.toJson(groups)
        }
    }

    suspend fun saveActiveGroupId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[ACTIVE_GROUP_ID_KEY] = id
        }
    }

    suspend fun saveServerUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[SERVER_URL_KEY] = url
        }
    }

    suspend fun saveBatchIoConfig(configs: Map<Long, IoCommand>) {
        context.dataStore.edit { preferences ->
            preferences[BATCH_IO_CONFIG_KEY] = gson.toJson(configs)
        }
    }
}
