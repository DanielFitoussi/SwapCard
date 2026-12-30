package com.danielfitoussi.swapcard.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles WHERE id = :id")
    fun profile(id: String): Flow<ProfileEntity?>

    @Insert
    suspend fun insert(profile: ProfileEntity)

    @Query("UPDATE profiles SET name = :name WHERE id = :id")
    suspend fun rename(id: String, name: String)
}
