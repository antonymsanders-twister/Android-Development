package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.repository.RoomRepository
import javax.inject.Inject

class AddRoomUseCase @Inject constructor(
    private val repository: RoomRepository
) {
    suspend operator fun invoke(room: Room): Long = repository.insertRoom(room)
}
