package com.example.studyplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(module: Module)

    @Update
    suspend fun update(module: Module)

    @Delete
    suspend fun delete(module: Module)

    @Query("SELECT * from modules WHERE id = :id")
    fun getModule(id: Int): Flow<Module?>

    @Query("SELECT * from modules ORDER BY code ASC")
    fun getAllModules(): Flow<List<Module>>
}