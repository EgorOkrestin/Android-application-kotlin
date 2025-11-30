package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PaletteDao {
    @Insert
    suspend fun insert(palette: PaletteEntity)

    @Query("SELECT * FROM palettes")
    suspend fun getAll(): List<PaletteEntity>
}
