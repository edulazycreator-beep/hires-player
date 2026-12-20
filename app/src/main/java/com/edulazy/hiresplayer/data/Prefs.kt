package com.edulazy.hiresplayer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hires")

object PrefKeys {
    val FOLDER_URI = stringPreferencesKey("folder_uri")
    val HI_RES_FLOAT = booleanPreferencesKey("hi_res_float")
    val LAST_URI = stringPreferencesKey("last_uri")
    val LAST_POS = longPreferencesKey("last_pos")
    val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
    val EQ_PREAMP = floatPreferencesKey("eq_preamp")
    val EQ_BANDS = stringPreferencesKey("eq_bands")   // 10 angka dipisah koma
}
