package com.ardy.arenglish.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ardy.arenglish.data.local.dao.ContentPackDao
import com.ardy.arenglish.data.local.dao.GrammarDao
import com.ardy.arenglish.data.local.dao.IdiomDao
import com.ardy.arenglish.data.local.dao.StoryDao
import com.ardy.arenglish.data.local.dao.StudyLogDao
import com.ardy.arenglish.data.local.dao.WordDao
import com.ardy.arenglish.data.local.entity.ContentPackEntity
import com.ardy.arenglish.data.local.entity.GrammarLessonEntity
import com.ardy.arenglish.data.local.entity.IdiomEntity
import com.ardy.arenglish.data.local.entity.StoryEntity
import com.ardy.arenglish.data.local.entity.StudyLogEntity
import com.ardy.arenglish.data.local.entity.WordEntity

@Database(
    entities = [
        WordEntity::class,
        StoryEntity::class,
        GrammarLessonEntity::class,
        IdiomEntity::class,
        StudyLogEntity::class,
        ContentPackEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ArEnglishDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun storyDao(): StoryDao
    abstract fun grammarDao(): GrammarDao
    abstract fun idiomDao(): IdiomDao
    abstract fun studyLogDao(): StudyLogDao
    abstract fun contentPackDao(): ContentPackDao
}
