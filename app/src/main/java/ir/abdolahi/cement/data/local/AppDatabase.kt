package ir.abdolahi.cement.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import ir.abdolahi.cement.domain.model.GeneratedPost
import ir.abdolahi.cement.domain.model.GeneratedPostStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "generated_posts")
data class GeneratedPostEntity(
    @PrimaryKey val id: Long,
    val competitorPostId: Long?,
    val originalText: String,
    val generatedText: String,
    val finalText: String,
    val imagePrompt: String,
    val generatedImageUrl: String?,
    val selectedImageUrl: String?,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

@Dao
interface GeneratedPostDao {
    @Query("SELECT * FROM generated_posts ORDER BY id DESC")
    fun observeAll(): Flow<List<GeneratedPostEntity>>

    @Query("SELECT * FROM generated_posts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): GeneratedPostEntity?

    @Upsert
    suspend fun upsert(post: GeneratedPostEntity)

    @Query("DELETE FROM generated_posts")
    suspend fun clear()
}

@Database(entities = [GeneratedPostEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun generatedPostDao(): GeneratedPostDao

    companion object {
        fun create(context: Context): AppDatabase = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "abdolahicement.db"
        ).build()
    }
}

fun GeneratedPost.toEntity(): GeneratedPostEntity = GeneratedPostEntity(
    id = id,
    competitorPostId = competitorPostId,
    originalText = originalText,
    generatedText = generatedText,
    finalText = finalText,
    imagePrompt = imagePrompt,
    generatedImageUrl = generatedImageUrl,
    selectedImageUrl = selectedImageUrl,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun GeneratedPostEntity.toDomain(): GeneratedPost = GeneratedPost(
    id = id,
    competitorPostId = competitorPostId,
    originalText = originalText,
    generatedText = generatedText,
    finalText = finalText,
    imagePrompt = imagePrompt,
    generatedImageUrl = generatedImageUrl,
    selectedImageUrl = selectedImageUrl,
    status = GeneratedPostStatus.valueOf(status),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Flow<List<GeneratedPostEntity>>.asDomainFlow(): Flow<List<GeneratedPost>> = map { list -> list.map { it.toDomain() } }
