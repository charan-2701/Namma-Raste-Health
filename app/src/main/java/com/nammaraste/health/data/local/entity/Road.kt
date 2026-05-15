package com.nammaraste.health.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roads")
data class Road(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val roadCode: String,        // e.g. "KA-PMGSY-001" — entered by officer
    val name: String,            // "Malur–Kolar Road"
    val lengthKm: Double,        // 18.4
    val district: String,        // "Kolar"
    val taluka: String,          // "Malur"
    val hobli: String,           // ← NEW
    val pincode: String,
    val scheme: String,          // "PMGSY-I / II / III"
    val constructionYear: Int,
    val warrantyEnd: String,     // "2029-04"
    val contractorName: String,
    val contractorLicense: String,
    val contractorPhone: String,
    val baseHealthScore: Int = 100,
    val isActive: Boolean = true
)