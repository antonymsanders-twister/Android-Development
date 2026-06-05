package com.dementia.hometracker.data.ble

import com.dementia.hometracker.domain.repository.RoomRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class RssiRoomMapper @Inject constructor(
    private val roomRepository: RoomRepository
) {
    private val rssiWindowMillis = 10_000L
    private val minReadingsForCommit = 3
    private val pathLossExponent = 2.5

    /**
     * Returns the most probable room ID based on anchor RSSI readings, or null if inconclusive.
     * anchorReadings: map of anchorMac -> list of (timestampMillis, rssi) pairs
     */
    suspend fun inferRoom(
        anchorReadings: Map<String, List<Pair<Long, Int>>>
    ): Long? {
        val rooms = roomRepository.getAllRooms().first()
        if (rooms.isEmpty()) return null

        val now = System.currentTimeMillis()
        val cutoff = now - rssiWindowMillis

        var bestRoomId: Long? = null
        var bestDistance = Double.MAX_VALUE

        for (room in rooms) {
            if (room.anchorMacAddresses.isEmpty()) continue

            val roomReadings = room.anchorMacAddresses.flatMap { mac ->
                anchorReadings[mac]?.filter { it.first >= cutoff } ?: emptyList()
            }

            if (roomReadings.size < minReadingsForCommit) continue

            val avgRssi = roomReadings.map { it.second }.average()
            val estimatedDistance = rssiToDistance(avgRssi)

            if (estimatedDistance < bestDistance) {
                bestDistance = estimatedDistance
                bestRoomId = room.id
            }
        }

        return bestRoomId
    }

    private fun rssiToDistance(rssi: Double): Double {
        val txPower = -59.0
        return 10.0.pow((txPower - rssi) / (10.0 * pathLossExponent))
    }
}
