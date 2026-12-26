package com.starboyzind.hazripro.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records WHERE dateEpochDay BETWEEN :startEpoch AND :endEpoch ORDER BY dateEpochDay ASC")
    fun observeRange(startEpoch: Long, endEpoch: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateEpochDay BETWEEN :startEpoch AND :endEpoch ORDER BY dateEpochDay ASC")
    suspend fun getRange(startEpoch: Long, endEpoch: Long): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records ORDER BY dateEpochDay ASC")
    suspend fun getAll(): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records WHERE dateEpochDay = :epochDay LIMIT 1")
    suspend fun getByDate(epochDay: Long): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<AttendanceEntity>)

    @Query("DELETE FROM attendance_records WHERE dateEpochDay = :epochDay")
    suspend fun deleteByDate(epochDay: Long)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()
}

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances WHERE dateEpochDay BETWEEN :startEpoch AND :endEpoch ORDER BY dateEpochDay DESC, id DESC")
    fun observeRange(startEpoch: Long, endEpoch: Long): Flow<List<AdvanceEntity>>

    @Query("SELECT * FROM advances WHERE dateEpochDay BETWEEN :startEpoch AND :endEpoch ORDER BY dateEpochDay ASC")
    suspend fun getRange(startEpoch: Long, endEpoch: Long): List<AdvanceEntity>

    @Query("SELECT * FROM advances ORDER BY dateEpochDay ASC")
    suspend fun getAll(): List<AdvanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(advance: AdvanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(advances: List<AdvanceEntity>)

    @Query("DELETE FROM advances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM advances")
    suspend fun clearAll()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: UserSettingsEntity)
}
