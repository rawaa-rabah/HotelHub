package com.hotelhub.repository;

import com.hotelhub.model.room.Room;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps rooms in a map in memory, with the room number as the key.
 */
public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    @Override
    public Optional<Room> findByNumber(String roomNumber) {
        return Optional.ofNullable(rooms.get(roomNumber));
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}
