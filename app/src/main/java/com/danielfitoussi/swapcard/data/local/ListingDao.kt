package com.danielfitoussi.swapcard.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    // Newest first (M6.2). The id only settles two listings of the same millisecond.
    @Query("SELECT * FROM listings WHERE sellerId != :userId AND sold = 0 ORDER BY createdAt DESC, id")
    fun unsoldOfOthers(userId: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE sellerId = :userId ORDER BY createdAt DESC, id")
    fun ofSeller(userId: String): Flow<List<ListingEntity>>

    @Query(
        "SELECT listings.*, profiles.name AS sellerName FROM listings " +
            "LEFT JOIN profiles ON profiles.id = listings.sellerId WHERE listings.id = :id"
    )
    fun withSeller(id: String): Flow<ListingWithSeller?>

    @Insert
    suspend fun insert(listing: ListingEntity)

    @Update(entity = ListingEntity::class)
    suspend fun update(edit: ListingEdit)

    @Query("UPDATE listings SET sold = 1 WHERE id = :id")
    suspend fun markAsSold(id: String)

    @Query("DELETE FROM listings WHERE id = :id")
    suspend fun delete(id: String)
}
