package com.ardy.arenglish.di

import android.content.Context
import androidx.room.Room
import com.ardy.arenglish.data.local.ArEnglishDatabase
import com.ardy.arenglish.data.local.dao.ContentPackDao
import com.ardy.arenglish.data.local.dao.GrammarDao
import com.ardy.arenglish.data.local.dao.IdiomDao
import com.ardy.arenglish.data.local.dao.StoryDao
import com.ardy.arenglish.data.local.dao.StudyLogDao
import com.ardy.arenglish.data.local.dao.WordDao
import com.ardy.arenglish.data.remote.ContentManifestService
import com.ardy.arenglish.data.repository.ContentManagerRepositoryImpl
import com.ardy.arenglish.data.repository.DictionaryRepositoryImpl
import com.ardy.arenglish.data.repository.LearningRepositoryImpl
import com.ardy.arenglish.data.repository.SettingsRepositoryImpl
import com.ardy.arenglish.domain.repository.ContentManagerRepository
import com.ardy.arenglish.domain.repository.DictionaryRepository
import com.ardy.arenglish.domain.repository.LearningRepository
import com.ardy.arenglish.domain.repository.SettingsRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ArEnglishDatabase =
        Room.databaseBuilder(
            context,
            ArEnglishDatabase::class.java,
            "arenglish_offline.db"
        ).fallbackToDestructiveMigration().build()

    @Provides fun provideWordDao(db: ArEnglishDatabase): WordDao = db.wordDao()
    @Provides fun provideStoryDao(db: ArEnglishDatabase): StoryDao = db.storyDao()
    @Provides fun provideGrammarDao(db: ArEnglishDatabase): GrammarDao = db.grammarDao()
    @Provides fun provideIdiomDao(db: ArEnglishDatabase): IdiomDao = db.idiomDao()
    @Provides fun provideStudyLogDao(db: ArEnglishDatabase): StudyLogDao = db.studyLogDao()
    @Provides fun provideContentPackDao(db: ArEnglishDatabase): ContentPackDao = db.contentPackDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val MANIFEST_BASE_URL =
        "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideManifestService(
        okHttpClient: OkHttpClient,
        json: Json
    ): ContentManifestService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(MANIFEST_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(ContentManifestService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLearningRepository(impl: LearningRepositoryImpl): LearningRepository

    @Binds
    @Singleton
    abstract fun bindDictionaryRepository(impl: DictionaryRepositoryImpl): DictionaryRepository

    @Binds
    @Singleton
    abstract fun bindContentManagerRepository(impl: ContentManagerRepositoryImpl): ContentManagerRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
