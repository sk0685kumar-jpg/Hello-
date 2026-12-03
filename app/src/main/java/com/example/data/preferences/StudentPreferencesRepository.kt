package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.EducationBoard
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "iaio_student_preferences"
)

class StudentPreferencesRepository(private val context: Context) {

    private object Keys {
        val CLASS_LEVEL = intPreferencesKey("class_level")
        val BOARD_CODE = stringPreferencesKey("board_code")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val USER_GEMINI_API_KEY = stringPreferencesKey("user_gemini_api_key")
    }

    val studentProfile: Flow<StudentProfile> = context.studentPrefsDataStore.data.map { prefs ->
        val classLevel = (prefs[Keys.CLASS_LEVEL] ?: 10).coerceIn(1, 12)
        val board = EducationBoard.fromCode(prefs[Keys.BOARD_CODE] ?: EducationBoard.UP_BOARD.code)
        val language = StudyLanguage.fromCode(prefs[Keys.LANGUAGE_CODE] ?: StudyLanguage.BILINGUAL.code)
        StudentProfile(
            classLevel = classLevel,
            board = board,
            language = language
        )
    }

    val customApiKey: Flow<String> = context.studentPrefsDataStore.data.map { prefs ->
        prefs[Keys.USER_GEMINI_API_KEY]?.trim().orEmpty()
    }

    suspend fun updateProfile(profile: StudentProfile) {
        context.studentPrefsDataStore.edit { prefs ->
            prefs[Keys.CLASS_LEVEL] = profile.classLevel.coerceIn(1, 12)
            prefs[Keys.BOARD_CODE] = profile.board.code
            prefs[Keys.LANGUAGE_CODE] = profile.language.code
        }
    }

    suspend fun saveCustomApiKey(apiKey: String) {
        val trimmed = apiKey.trim()
        context.studentPrefsDataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(Keys.USER_GEMINI_API_KEY)
            } else {
                prefs[Keys.USER_GEMINI_API_KEY] = trimmed
            }
        }
    }

    suspend fun clearCustomApiKey() {
        context.studentPrefsDataStore.edit { prefs ->
            prefs.remove(Keys.USER_GEMINI_API_KEY)
        }
    }
}
