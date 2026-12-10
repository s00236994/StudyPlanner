package com.example.studyplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Data Access Object for the assignments table
// room generates the code for these functions at build time
@Dao
interface AssignmentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(assignment: Assignment)

    @Update
    suspend fun update(assignment: Assignment)

    @Delete
    suspend fun delete(assignment: Assignment)

    // returns one assignment as a flow so the screen updates automatically
    // nullable because the row may have been deleted
    @Query("SELECT * from assignments WHERE id = :id")
    fun getAssignment(id: Int): Flow<Assignment?>

    // returns every assignment, soonest due date first
    @Query("SELECT * from assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<Assignment>>
}