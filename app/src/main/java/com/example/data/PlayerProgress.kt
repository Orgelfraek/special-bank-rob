package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgress(
    @PrimaryKey val id: Int = 1,
    val cash: Int = 1500, // Starts with $1500
    val unlockedVehicles: String = "bike",   // comma separated values, e.g. "bike,limo"
    val unlockedSkins: String = "classic",   // comma separated values, e.g. "classic,clown"
    val unlockedPets: String = "none",       // comma separated values, e.g. "none,dog"
    val currentVehicle: String = "bike",
    val currentSkin: String = "classic",
    val currentPet: String = "none",
    val totalHeists: Int = 0,
    val successfulHeists: Int = 0,
    val totalCasinoPlayed: Int = 0,
    val totalCasinoWinnings: Int = 0
)
