package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val notebook: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val deadline: String,
    val priority: String, // "High", "Medium", "Low"
    val category: String, // "Study", "Coding", "Personal", etc.
    val isCompleted: Boolean = false,
    val workspaceMode: String // "Study", "Coding", "Placement", "Cybersecurity", "Freelancing", "General"
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val completedDatesStr: String = "", // Comma-separated list of formatted dates, e.g. "2026-07-08,2026-07-09"
    val streak: Int = 0
)

@Entity(tableName = "favorite_resources")
data class FavoriteResourceEntity(
    @PrimaryKey val url: String,
    val title: String,
    val category: String
)

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val deadline: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val attended: Int = 0,
    val total: Int = 0
)

@Entity(tableName = "internship_applications")
data class InternshipApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val company: String,
    val role: String,
    val status: String, // "Applied", "Interviewing", "Offer", "Rejected"
    val notes: String = "",
    val appliedDate: String = ""
)

// --- DAO Interface ---

@Dao
interface NexusDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Int)

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority ASC, deadline ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    // Habits
    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Int)

    // Favorite Resources
    @Query("SELECT * FROM favorite_resources")
    fun getFavoriteResources(): Flow<List<FavoriteResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteResource(resource: FavoriteResourceEntity)

    @Query("DELETE FROM favorite_resources WHERE url = :url")
    suspend fun deleteFavoriteResource(url: String)

    // Assignments
    @Query("SELECT * FROM assignments ORDER BY isCompleted ASC, deadline ASC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignmentById(id: Int)

    // Attendance
    @Query("SELECT * FROM attendance")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteAttendanceById(id: Int)

    // Internship Applications
    @Query("SELECT * FROM internship_applications ORDER BY appliedDate DESC")
    fun getAllInternshipApplications(): Flow<List<InternshipApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInternshipApplication(app: InternshipApplicationEntity)

    @Update
    suspend fun updateInternshipApplication(app: InternshipApplicationEntity)

    @Query("DELETE FROM internship_applications WHERE id = :id")
    suspend fun deleteInternshipApplicationById(id: Int)
}

// --- Database Class ---

@Database(
    entities = [
        NoteEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        FavoriteResourceEntity::class,
        AssignmentEntity::class,
        AttendanceEntity::class,
        InternshipApplicationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun nexusDao(): NexusDao

    companion object {
        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun getDatabase(context: Context): NexusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NexusDatabase::class.java,
                    "nexus_hub_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository Class ---

class NexusRepository(private val dao: NexusDao) {
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()
    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    val allHabits: Flow<List<HabitEntity>> = dao.getAllHabits()
    val favoriteResources: Flow<List<FavoriteResourceEntity>> = dao.getFavoriteResources()
    val allAssignments: Flow<List<AssignmentEntity>> = dao.getAllAssignments()
    val allAttendance: Flow<List<AttendanceEntity>> = dao.getAllAttendance()
    val allInternshipApplications: Flow<List<InternshipApplicationEntity>> = dao.getAllInternshipApplications()

    suspend fun insertNote(note: NoteEntity) = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNoteById(id: Int) = dao.deleteNoteById(id)

    suspend fun insertTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTaskById(id: Int) = dao.deleteTaskById(id)

    suspend fun insertHabit(habit: HabitEntity) = dao.insertHabit(habit)
    suspend fun updateHabit(habit: HabitEntity) = dao.updateHabit(habit)
    suspend fun deleteHabitById(id: Int) = dao.deleteHabitById(id)

    suspend fun insertFavoriteResource(resource: FavoriteResourceEntity) = dao.insertFavoriteResource(resource)
    suspend fun deleteFavoriteResource(url: String) = dao.deleteFavoriteResource(url)

    suspend fun insertAssignment(assignment: AssignmentEntity) = dao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: AssignmentEntity) = dao.updateAssignment(assignment)
    suspend fun deleteAssignmentById(id: Int) = dao.deleteAssignmentById(id)

    suspend fun insertAttendance(attendance: AttendanceEntity) = dao.insertAttendance(attendance)
    suspend fun updateAttendance(attendance: AttendanceEntity) = dao.updateAttendance(attendance)
    suspend fun deleteAttendanceById(id: Int) = dao.deleteAttendanceById(id)

    suspend fun insertInternshipApplication(app: InternshipApplicationEntity) = dao.insertInternshipApplication(app)
    suspend fun updateInternshipApplication(app: InternshipApplicationEntity) = dao.updateInternshipApplication(app)
    suspend fun deleteInternshipApplicationById(id: Int) = dao.deleteInternshipApplicationById(id)
}
