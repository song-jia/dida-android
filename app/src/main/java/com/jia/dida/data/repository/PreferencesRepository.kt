package com.jia.dida.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jia.dida.data.model.BpmConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore 单例扩展
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "metronome_settings")

/**
 * 用户偏好设置存储
 * 负责保存和读取用户的 BPM 设置
 */
class PreferencesRepository(private val context: Context) {
    
    companion object {
        private val BPM_KEY = intPreferencesKey("user_bpm")
    }
    
    /**
     * 读取用户保存的 BPM 设置
     * 如果没有保存过，返回默认值 180
     */
    val userBpm: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[BPM_KEY] ?: BpmConstants.DEFAULT_BPM
    }
    
    /**
     * 保存用户的 BPM 设置
     * @param bpm 要保存的步频值
     */
    suspend fun saveBpm(bpm: Int) {
        context.dataStore.edit { preferences ->
            preferences[BPM_KEY] = bpm
        }
    }
}
