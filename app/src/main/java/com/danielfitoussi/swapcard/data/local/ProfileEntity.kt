package com.danielfitoussi.swapcard.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.danielfitoussi.swapcard.domain.Profile

// The table in SPEC.md, "Room table profiles": the signed-in user and the sellers of saved listings.
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pictureUrl: String?
)

fun ProfileEntity.toProfile() = Profile(name = name)
