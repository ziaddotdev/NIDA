package com.ziadev.nida.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerLocation
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "schedule_days")
data class ScheduleEntity(
    @PrimaryKey val dateIso: String,
    val zoneId: String,
    val fajrExactMs: Long,
    val sunriseExactMs: Long,
    val dhuhrExactMs: Long,
    val asrExactMs: Long,
    val maghribExactMs: Long,
    val ishaExactMs: Long,
    val fajrDisplayMs: Long,
    val sunriseDisplayMs: Long,
    val dhuhrDisplayMs: Long,
    val asrDisplayMs: Long,
    val maghribDisplayMs: Long,
    val ishaDisplayMs: Long,
    val elevationDipMinutes: Double,
    val usedFallback: Boolean,
    val computedAtMs: Long
) {
    fun toPrayerDay(): PrayerDay = PrayerDay(
        date = LocalDate.parse(dateIso),
        zoneId = runCatching { ZoneId.of(zoneId) }.getOrDefault(ZoneId.systemDefault()),
        fajrExact = Instant.ofEpochMilli(fajrExactMs),
        sunriseExact = Instant.ofEpochMilli(sunriseExactMs),
        dhuhrExact = Instant.ofEpochMilli(dhuhrExactMs),
        asrExact = Instant.ofEpochMilli(asrExactMs),
        maghribExact = Instant.ofEpochMilli(maghribExactMs),
        ishaExact = Instant.ofEpochMilli(ishaExactMs),
        fajrDisplay = Instant.ofEpochMilli(fajrDisplayMs),
        sunriseDisplay = Instant.ofEpochMilli(sunriseDisplayMs),
        dhuhrDisplay = Instant.ofEpochMilli(dhuhrDisplayMs),
        asrDisplay = Instant.ofEpochMilli(asrDisplayMs),
        maghribDisplay = Instant.ofEpochMilli(maghribDisplayMs),
        ishaDisplay = Instant.ofEpochMilli(ishaDisplayMs),
        elevationDipMinutes = elevationDipMinutes,
        usedFallback = usedFallback
    )

    companion object {
        fun fromPrayerDay(day: PrayerDay, computedAtMs: Long = System.currentTimeMillis()): ScheduleEntity =
            ScheduleEntity(
                dateIso = day.date.toString(),
                zoneId = day.zoneId.id,
                fajrExactMs = day.fajrExact.toEpochMilli(),
                sunriseExactMs = day.sunriseExact.toEpochMilli(),
                dhuhrExactMs = day.dhuhrExact.toEpochMilli(),
                asrExactMs = day.asrExact.toEpochMilli(),
                maghribExactMs = day.maghribExact.toEpochMilli(),
                ishaExactMs = day.ishaExact.toEpochMilli(),
                fajrDisplayMs = day.fajrDisplay.toEpochMilli(),
                sunriseDisplayMs = day.sunriseDisplay.toEpochMilli(),
                dhuhrDisplayMs = day.dhuhrDisplay.toEpochMilli(),
                asrDisplayMs = day.asrDisplay.toEpochMilli(),
                maghribDisplayMs = day.maghribDisplay.toEpochMilli(),
                ishaDisplayMs = day.ishaDisplay.toEpochMilli(),
                elevationDipMinutes = day.elevationDipMinutes,
                usedFallback = day.usedFallback,
                computedAtMs = computedAtMs
            )
    }
}

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Int,
    val timeZoneId: String
) {
    fun toLocation(): PrayerLocation = PrayerLocation(
        id = id,
        nameAr = nameAr,
        countryAr = countryAr,
        latitude = latitude,
        longitude = longitude,
        elevationMeters = elevationMeters,
        timeZoneId = timeZoneId
    )

    companion object {
        fun fromLocation(loc: PrayerLocation): CityEntity = CityEntity(
            id = loc.id,
            nameAr = loc.nameAr,
            countryAr = loc.countryAr,
            latitude = loc.latitude,
            longitude = loc.longitude,
            elevationMeters = loc.elevationMeters,
            timeZoneId = loc.timeZoneId
        )
    }
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_days ORDER BY dateIso ASC")
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedule_days WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): ScheduleEntity?

    @Query("SELECT * FROM schedule_days ORDER BY dateIso ASC")
    suspend fun getAll(): List<ScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(days: List<ScheduleEntity>)

    @Query("DELETE FROM schedule_days")
    suspend fun clearAll()
}

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY nameAr ASC")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT COUNT(*) FROM cities")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cities: List<CityEntity>)
}

@Database(
    entities = [ScheduleEntity::class, CityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NidaDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun cityDao(): CityDao

    companion object {
        const val DB_NAME = "nida.db" // Frozen per spec §2

        @Volatile
        private var instance: NidaDatabase? = null

        fun getInstance(context: Context): NidaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NidaDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
    }
}

class ScheduleRepository(
    private val scheduleDao: ScheduleDao,
    private val cityDao: CityDao
) {
    val cachedSchedule: Flow<List<ScheduleEntity>> = scheduleDao.observeAll()
    val cities: Flow<List<CityEntity>> = cityDao.observeCities()

    suspend fun ensureCitiesSeeded() {
        if (cityDao.count() == 0) {
            cityDao.upsertAll(CityTable.CITIES.map { CityEntity.fromLocation(it) })
        }
    }

    suspend fun replaceSchedule(days: List<PrayerDay>, computedAtMs: Long = System.currentTimeMillis()) {
        scheduleDao.clearAll()
        scheduleDao.upsertAll(days.map { ScheduleEntity.fromPrayerDay(it, computedAtMs) })
    }

    suspend fun getCachedDays(): List<PrayerDay> = scheduleDao.getAll().map { it.toPrayerDay() }
}
