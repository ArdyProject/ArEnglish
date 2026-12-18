package com.ardy.arenglish.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ardy.arenglish.data.local.entity.ContentPackEntity
import com.ardy.arenglish.data.local.entity.GrammarLessonEntity
import com.ardy.arenglish.data.local.entity.IdiomEntity
import com.ardy.arenglish.data.local.entity.StoryEntity
import com.ardy.arenglish.data.local.entity.StudyLogEntity
import com.ardy.arenglish.data.local.entity.WordEntity
import com.ardy.arenglish.domain.model.DownloadStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY english ASC")
    fun observeAll(): Flow<List<WordEntity>>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun count(): Int

    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WordEntity?

    @Query(
        """
        SELECT * FROM words 
        WHERE english LIKE '%' || :query || '%' 
           OR indonesian LIKE '%' || :query || '%' 
           OR definitionEn LIKE '%' || :query || '%'
        ORDER BY english ASC
        """
    )
    fun search(query: String): Flow<List<WordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<WordEntity>)

    @Update
    suspend fun update(word: WordEntity)

    @Query("DELETE FROM words WHERE packId = :packId")
    suspend fun deleteByPackId(packId: String)
}

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories ORDER BY level ASC, title ASC")
    fun observeAll(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<StoryEntity>)

    @Query("UPDATE stories SET isRead = 1 WHERE id = :storyId")
    suspend fun markAsRead(storyId: String)

    @Query("UPDATE stories SET localAudioPath = :audioPath WHERE id = :storyId")
    suspend fun attachAudioPath(storyId: String, audioPath: String?)

    @Query("DELETE FROM stories WHERE packId = :packId")
    suspend fun deleteByPackId(packId: String)
}

@Dao
interface GrammarDao {
    @Query("SELECT * FROM grammar_lessons ORDER BY title ASC")
    fun observeAll(): Flow<List<GrammarLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lessons: List<GrammarLessonEntity>)

    @Query("UPDATE grammar_lessons SET completed = 1 WHERE id = :lessonId")
    suspend fun markCompleted(lessonId: String)
}

@Dao
interface IdiomDao {
    @Query("SELECT * FROM idioms ORDER BY phrase ASC")
    fun observeAll(): Flow<List<IdiomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(idioms: List<IdiomEntity>)

    @Query("DELETE FROM idioms WHERE packId = :packId")
    suspend fun deleteByPackId(packId: String)
}

@Dao
interface StudyLogDao {
    @Query("SELECT * FROM study_logs ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<StudyLogEntity>>

    @Query("SELECT * FROM study_logs WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getByDay(epochDay: Long): StudyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: StudyLogEntity)
}

@Dao
interface ContentPackDao {
    @Query("SELECT * FROM content_packs ORDER BY type ASC, title ASC")
    fun observeAll(): Flow<List<ContentPackEntity>>

    @Query("SELECT * FROM content_packs WHERE id = :packId LIMIT 1")
    suspend fun getById(packId: String): ContentPackEntity?

    @Query("SELECT COUNT(*) FROM content_packs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(packs: List<ContentPackEntity>)

    @Query("UPDATE content_packs SET status = :status, progressPercent = :progress, localPath = :localPath WHERE id = :packId")
    suspend fun updateDownloadState(
        packId: String,
        status: DownloadStatus,
        progress: Int,
        localPath: String?
    )
}
