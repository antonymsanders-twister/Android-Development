package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.repository.RoomRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllRoomsUseCase @Inject constructor(
    private val repository: RoomRepository
) {
    operator fun invoke(): Flow<List<Room>> = repository.getAllRooms()
}
