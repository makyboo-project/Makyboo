package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "person_table",
    indices = [Index(value = ["name"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo("id") val id : Long = 0,
    @ColumnInfo("name") val name : String,
    @ColumnInfo("birth_year") val birthYear : Int?,
    @ColumnInfo("death_year") val deathYear : Int?
)
