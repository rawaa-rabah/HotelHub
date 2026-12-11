package com.hotelhub.model.room;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Maps a type name from rooms.txt (SINGLE, DOUBLE, SUITE, ...) to its creator.
 * A new room type = a new Room subclass + a new creator + one register(...) line in Main.
 */
public class RoomCreatorRegistry {

    private final Map<String, RoomCreator> creators = new HashMap<>();

    public void register(String type, RoomCreator creator) {
        creators.put(normalize(type), Objects.requireNonNull(creator, "creator"));
    }

    public Room create(String type, String roomNumber, RoomStatus status) {
        RoomCreator creator = creators.get(normalize(type));
        if (creator == null) {
            throw new IllegalArgumentException("Unknown room type: \"" + type + "\"");
        }
        return creator.createRoom(roomNumber, status);
    }

    private static String normalize(String type) {
        return type.trim().toUpperCase(Locale.ROOT);
    }
}
