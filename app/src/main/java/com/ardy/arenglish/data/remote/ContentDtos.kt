package com.ardy.arenglish.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SeedBundleDto(
    val packId: String,
    val version: Int,
    val words: List<WordDto> = emptyList(),
    val stories: List<StoryDto> = emptyList(),
    val grammarLessons: List<GrammarLessonDto> = emptyList(),
    val idioms: List<IdiomDto> = emptyList()
)

@Serializable
data class WordDto(
    val id: String,
    val english: String,
    val indonesian: String,
    val ipa: String,
    val pos: String,
    val definitionEn: String,
    val exampleEn: String,
    val exampleId: String,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@Serializable
data class StoryDto(
    val id: String,
    val title: String,
    val level: String,
    val wordCount: Int,
    val estimatedMinutes: Int,
    val packId: String,
    val content: String,
    val indonesianSummary: String,
    val audioStoryId: String? = null
)

@Serializable
data class GrammarLessonDto(
    val id: String,
    val title: String,
    val level: String,
    val summary: String,
    val explanation: String,
    val examples: List<String>,
    val exercisePrompt: String,
    val exerciseOptions: List<String>,
    val correctOptionIndex: Int
)

@Serializable
data class IdiomDto(
    val id: String,
    val phrase: String,
    val meaningId: String,
    val meaningEn: String,
    val exampleEn: String
)

@Serializable
data class ManifestResponseDto(
    val updatedAt: String,
    val packs: List<ManifestPackDto>
)

@Serializable
data class ManifestPackDto(
    val id: String,
    val title: String,
    val description: String,
    val type: String,
    val version: Int,
    val sizeBytes: Long,
    val downloadUrl: String,
    val itemCount: Int
)
