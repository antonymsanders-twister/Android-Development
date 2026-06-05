package com.dementia.hometracker.data.ble

import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.repository.RoomRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RssiRoomMapperTest {

    private lateinit var roomRepository: RoomRepository
    private lateinit var mapper: RssiRoomMapper

    private val livingRoomAnchor = "AA:BB:CC:DD:EE:01"
    private val kitchenAnchor = "AA:BB:CC:DD:EE:02"
    private val now = System.currentTimeMillis()

    @Before
    fun setup() {
        roomRepository = mockk()
        mapper = RssiRoomMapper(roomRepository)

        coEvery { roomRepository.getAllRooms() } returns flowOf(
            listOf(
                Room(id = 1L, name = "Living Room", anchorMacAddresses = listOf(livingRoomAnchor)),
                Room(id = 2L, name = "Kitchen", anchorMacAddresses = listOf(kitchenAnchor))
            )
        )
    }

    @Test
    fun `strong signal from living room anchor infers living room`() = runTest {
        val readings = mapOf(
            livingRoomAnchor to listOf(
                (now - 1000) to -55,
                (now - 2000) to -57,
                (now - 3000) to -58
            ),
            kitchenAnchor to listOf(
                (now - 1000) to -85,
                (now - 2000) to -87,
                (now - 3000) to -86
            )
        )

        val roomId = mapper.inferRoom(readings)

        assertThat(roomId).isEqualTo(1L)
    }

    @Test
    fun `returns null when all signals are below threshold`() = runTest {
        val readings = mapOf(
            livingRoomAnchor to listOf(
                (now - 1000) to -95,
                (now - 2000) to -97
            )
        )

        val roomId = mapper.inferRoom(readings)

        // Only 2 readings, below minReadingsForCommit=3, so null
        assertThat(roomId).isNull()
    }

    @Test
    fun `returns null when fewer than minReadings in window`() = runTest {
        val readings = mapOf(
            livingRoomAnchor to listOf(
                (now - 1000) to -60,
                (now - 2000) to -62
            )
        )

        val roomId = mapper.inferRoom(readings)

        assertThat(roomId).isNull()
    }

    @Test
    fun `returns null when no rooms configured`() = runTest {
        coEvery { roomRepository.getAllRooms() } returns flowOf(emptyList())

        val roomId = mapper.inferRoom(emptyMap())

        assertThat(roomId).isNull()
    }
}
