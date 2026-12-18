package com.ardy.arenglish.data.local

import androidx.room.TypeConverter
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.domain.model.PackType
import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.StoryLevel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(list: List<String>): String = json.encodeToString(list)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromPartOfSpeech(value: PartOfSpeech): String = value.name

    @TypeConverter
    fun toPartOfSpeech(value: String): PartOfSpeech = PartOfSpeech.valueOf(value)

    @TypeConverter
    fun fromStoryLevel(value: StoryLevel): String = value.name

    @TypeConverter
    fun toStoryLevel(value: String): StoryLevel = StoryLevel.valueOf(value)

    @TypeConverter
    fun fromPackType(value: PackType): String = value.name

    @TypeConverter
    fun toPackType(value: String): PackType = PackType.valueOf(value)

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus): String = value.name

    @TypeConverter
    fun toDownloadStatus(value: String): DownloadStatus = DownloadStatus.valueOf(value)
}
