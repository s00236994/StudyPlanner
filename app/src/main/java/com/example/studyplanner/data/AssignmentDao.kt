package com.example.studyplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(assignment: Assignment)

    @Update
    suspend fun update(assignment: Assignment)

    @Delete
    suspend fun delete(assignment: Assignment)

    @Query("SELECT * from assignments WHERE id = :id")
    fun getAssignment(id: Int): Flow<Assignment?>

    @Query("SELECT * from assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<Assignment>>
}