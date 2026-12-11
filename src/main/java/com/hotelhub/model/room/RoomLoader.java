package com.hotelhub.model.room;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Reads rooms.txt (format TYPE;NUMBER[;STATUS], STATUS defaults to AVAILABLE; blank lines and
 * lines starting with # are ignored). It never mentions a concrete room type: the registry does.
 */
public class RoomLoader {

    private final RoomCreatorRegistry registry;

    public RoomLoader(RoomCreatorRegistry registry) {
        this.registry = registry;
    }

    public List<Room> load(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read rooms file: " + file, e);
        }
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            rooms.add(parse(line, i + 1));
        }
        return Collections.unmodifiableList(rooms);
    }

    private Room parse(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length < 2 || parts.length > 3) {
            throw new IllegalArgumentException(
                    "rooms.txt line " + lineNumber + ": expected TYPE;NUMBER[;STATUS] but was \"" + line + "\"");
        }
        RoomStatus status = RoomStatus.AVAILABLE;
        if (parts.length == 3) {
            try {
                status = RoomStatus.valueOf(parts[2].trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "rooms.txt line " + lineNumber + ": unknown room status \"" + parts[2].trim() + "\"", e);
            }
        }
        return registry.create(parts[0], parts[1].trim(), status);
    }
}
