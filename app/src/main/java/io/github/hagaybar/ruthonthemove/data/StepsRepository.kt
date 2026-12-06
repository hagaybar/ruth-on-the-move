package io.github.hagaybar.ruthonthemove.data

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByDurationRequest
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import io.github.hagaybar.ruthonthemove.domain.DaySteps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

/** Where the app stands with Health Connect. */
enum class Access {
    /** This phone cannot run Health Connect at all. */
    NOT_SUPPORTED,

    /** Health Connect needs installing or updating (Android 9–13: it is a Play Store app). */
    NEEDS_INSTALL,

    /** Installed, but the app may not read steps yet. */
    NEEDS_PERMISSION,
    READY,
}

/**
 * Steps out of Android's shared health store. Read-only.
 *
 * **Totals always come from the aggregation API, never from summing raw records.** Health Connect
 * de-duplicates steps across apps (by the user's app-priority list) only when aggregating: a phone
 * and a fitness band both recording the same walk would otherwise count it twice. Aggregation also
 * avoids readRecords' paging (one page is ~1000 records, a few days of walking). Both lessons come
 * from the owner's MetaSelf app.
 *
 * Nothing here throws: an absent, outdated or unpermitted Health Connect is an ordinary state and
 * reads come back empty.
 */
class StepsRepository(private val context: Context) {

    private val client: HealthConnectClient?
        get() = runCatching {
            if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
                HealthConnectClient.getOrCreate(context)
            } else {
                null
            }
        }.getOrNull()

    fun sdkAccess(): Access = when (runCatching { HealthConnectClient.getSdkStatus(context) }.getOrNull()) {
        HealthConnectClient.SDK_AVAILABLE -> Access.NEEDS_PERMISSION
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> Access.NEEDS_INSTALL
        else -> Access.NOT_SUPPORTED
    }

    suspend fun access(): Access = withContext(Dispatchers.IO) {
        val sdk = sdkAccess()
        if (sdk != Access.NEEDS_PERMISSION) return@withContext sdk
        val granted = runCatching { client?.permissionController?.getGrantedPermissions() }.getOrNull()
            ?: return@withContext Access.NOT_SUPPORTED
        if (READ_STEPS in granted) Access.READY else Access.NEEDS_PERMISSION
    }

    /**
     * What to ask for. History (steps from before the app was first allowed in — Health Connect
     * otherwise hides anything older than 30 days before that) only where this phone's Health
     * Connect can grant it: asking for what can never be granted puts a pointless refusal in front
     * of her.
     */
    suspend fun permissionsToRequest(): Set<String> = withContext(Dispatchers.IO) {
        val historyAvailable = runCatching {
            client?.features?.getFeatureStatus(HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_HISTORY) ==
                HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        }.getOrDefault(false)
        if (historyAvailable) setOf(READ_STEPS, READ_HISTORY) else setOf(READ_STEPS)
    }

    /** Daily totals from [from] to [to] inclusive, local time. Days with no data are absent. */
    suspend fun daily(from: LocalDate, to: LocalDate): List<DaySteps> = withContext(Dispatchers.IO) {
        val connect = client ?: return@withContext emptyList()
        runCatching {
            connect.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(from.atStartOfDay(), to.plusDays(1).atStartOfDay()),
                    timeRangeSlicer = Period.ofDays(1),
                ),
            ).mapNotNull { bucket ->
                bucket.result[StepsRecord.COUNT_TOTAL]?.let { DaySteps(bucket.startTime.toLocalDate(), it) }
            }
        }.onFailure { Log.w(TAG, "daily read failed", it) }.getOrDefault(emptyList())
    }

    /** Steps in each hour of [day], index 0 = midnight–1am. Always 24 entries. */
    suspend fun hourly(day: LocalDate): List<Long> = withContext(Dispatchers.IO) {
        val hours = LongArray(24)
        val connect = client ?: return@withContext hours.toList()
        val zone = ZoneId.systemDefault()
        runCatching {
            connect.aggregateGroupByDuration(
                AggregateGroupByDurationRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(
                        day.atStartOfDay(zone).toInstant(),
                        day.plusDays(1).atStartOfDay(zone).toInstant(),
                    ),
                    timeRangeSlicer = Duration.ofHours(1),
                ),
            ).forEach { bucket ->
                val steps = bucket.result[StepsRecord.COUNT_TOTAL] ?: return@forEach
                // On a daylight-saving day an hour repeats or vanishes; folding by local hour keeps
                // 24 bars and loses no steps.
                val hour = bucket.startTime.atZone(zone).hour
                hours[hour] += steps
            }
        }.onFailure { Log.w(TAG, "hourly read failed", it) }
        hours.toList()
    }

    companion object {
        private const val TAG = "StepsRepository"
        val READ_STEPS: String = HealthPermission.getReadPermission(StepsRecord::class)
        const val READ_HISTORY: String = HealthPermission.PERMISSION_READ_HEALTH_DATA_HISTORY
        const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"
    }
}
