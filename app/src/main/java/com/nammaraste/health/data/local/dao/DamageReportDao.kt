package com.nammaraste.health.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammaraste.health.data.local.entity.DamageReport

@Dao
interface DamageReportDao {

    // Reports for a specific road — all (open + resolved)
    @Query("""
        SELECT * FROM damage_reports 
        WHERE roadId = :roadId 
        ORDER BY timestamp DESC
    """)
    fun getReportsForRoad(roadId: Int): LiveData<List<DamageReport>>

    // Open reports only — used for health score calculation
    @Query("""
        SELECT * FROM damage_reports 
        WHERE roadId = :roadId AND isResolved = 0
        ORDER BY timestamp DESC
    """)
    fun getOpenReportsForRoad(roadId: Int): LiveData<List<DamageReport>>

    // Count of open reports for a specific road
    @Query("""
        SELECT COUNT(*) FROM damage_reports 
        WHERE roadId = :roadId AND isResolved = 0
    """)
    suspend fun getReportCountForRoad(roadId: Int): Int

    // Recent reports — ONLY from ACTIVE roads
    // Joins with roads table to filter out deleted roads
    @Query("""
        SELECT dr.* FROM damage_reports dr
        INNER JOIN roads r ON dr.roadId = r.id
        WHERE r.isActive = 1
        ORDER BY dr.timestamp DESC
        LIMIT :limit
    """)
    fun getRecentReports(limit: Int = 10): LiveData<List<DamageReport>>

    // Total report count — ONLY from ACTIVE roads
    @Query("""
        SELECT COUNT(*) FROM damage_reports dr
        INNER JOIN roads r ON dr.roadId = r.id
        WHERE r.isActive = 1
    """)
    fun getTotalReportCount(): LiveData<Int>

    // Total OPEN report count — ONLY from ACTIVE roads
    @Query("""
        SELECT COUNT(*) FROM damage_reports dr
        INNER JOIN roads r ON dr.roadId = r.id
        WHERE r.isActive = 1 AND dr.isResolved = 0
    """)
    fun getTotalOpenReportCount(): LiveData<Int>

    // Mark a report as resolved
    @Query("UPDATE damage_reports SET isResolved = 1 WHERE id = :reportId")
    suspend fun markAsResolved(reportId: Int)

    // Insert a new report
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: DamageReport)

    // Delete a report
    @Delete
    suspend fun deleteReport(report: DamageReport)
}