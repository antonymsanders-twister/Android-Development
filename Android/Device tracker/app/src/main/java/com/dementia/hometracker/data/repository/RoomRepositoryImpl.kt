package com.dementia.hometracker.data.repository

import com.dementia.hometracker.data.local.dao.RoomDao
import com.dementia.hometracker.data.local.entity.RoomEntity
import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.repository.RoomRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class RoomRepositoryImpl @Inject constructor(
    private val dao: RoomDao
) : RoomRepository {

    override fun getAllRooms(): Flow<List<Room>> =
        dao.getAllRooms().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getRoomById(id: Long): Room? =
        dao.getRoomById(id)?.toDomain()

    override suspend fun insertRoom(room: Room): Long =
        dao.insertRoom(room.toEntity())

    override suspend fun updateRoom(room: Room) =
        dao.updateRoom(room.toEntity())

    override suspend fun deleteRoom(room: Room) =
        dao.deleteRoom(room.toEntity())
}

private fun RoomEntity.toDomain() = Room(
    id = id,
    name = name,
    anchorMacAddresses = runCatching {
        Json.decodeFromString<List<String>>(anchorMacs)
    }.getOrDefault(emptyList())
)

private fun Room.toEntity() = RoomEntity(
    id = id,
    name = name,
    anchorMacs = Json.encodeToString(anchorMacAddresses)
)
