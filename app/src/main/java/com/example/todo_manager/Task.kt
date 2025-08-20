package com.example.todo_manager

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String = "",
    var isCompleted: Boolean = false,
    val taskStartDateMillis: Long? = null,
    val taskStartHour: Int? = null,
    val taskStartMinute: Int? = null,
    val deadLineDateMillis: Long? = null,
    val deadlineHour: Int? = null,
    val deadlineMinute: Int? = null
) : Parcelable
