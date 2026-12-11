package com.hotelhub.service;

import com.hotelhub.model.room.Room;
import com.hotelhub.repository.RoomRepository;

import java.util.List;
import java.util.Objects;

/**
 * Gives the menus the list of rooms, so the UI never touches a repository.
 */
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository, "room repository is required");
    }

    public List<Room> listRooms() {
        return roomRepository.findAll();
    }
}
