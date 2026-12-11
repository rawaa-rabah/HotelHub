package com.hotelhub.model.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomLoaderTest {

    @TempDir
    Path dir;

    private final RoomLoader loader = new RoomLoader(RoomTest.registryWithAllTypes());

    private Path write(String content) throws IOException {
        return Files.writeString(dir.resolve("rooms.txt"), content);
    }

    @Test
    void loadsTheStarterRoomsFile() throws IOException {
        Path file = write("# comment\n"
                + "SINGLE;101\nSINGLE;102\nSINGLE;103\n"
                + "DOUBLE;201\nDOUBLE;202\nDOUBLE;203\n"
                + "SUITE;301\nSUITE;302;MAINTENANCE\n");
        List<Room> rooms = loader.load(file);

        assertEquals(8, rooms.size());
        assertEquals(SingleRoom.class, rooms.get(0).getClass());
        assertEquals(DoubleRoom.class, rooms.get(3).getClass());
        assertEquals(Suite.class, rooms.get(6).getClass());
        assertEquals(RoomStatus.AVAILABLE, rooms.get(0).getStatus());
        assertEquals("302", rooms.get(7).getRoomNumber());
        assertEquals(RoomStatus.MAINTENANCE, rooms.get(7).getStatus());
    }

    @Test
    void ignoresBlankLinesAndIsCaseInsensitive() throws IOException {
        List<Room> rooms = loader.load(write("\n  single ; 105 ; dirty \n\n"));
        assertEquals(1, rooms.size());
        assertEquals(RoomStatus.DIRTY, rooms.get(0).getStatus());
    }

    @Test
    void returnedListIsUnmodifiable() throws IOException {
        List<Room> rooms = loader.load(write("SINGLE;101\n"));
        assertThrows(UnsupportedOperationException.class, () -> rooms.add(rooms.get(0)));
    }

    @Test
    void badLinesGiveAClearMessageWithTheLineNumber() throws IOException {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class,
                () -> loader.load(write("SINGLE;101\nSINGLE\n")));
        assertTrue(e1.getMessage().contains("line 2"));
        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class,
                () -> loader.load(write("SINGLE;101;BROKEN\n")));
        assertTrue(e2.getMessage().contains("BROKEN"));
    }

    @Test
    void aNewRoomTypeNeedsNoChangeInTheLoader() throws IOException {
        RoomCreatorRegistry registry = RoomTest.registryWithAllTypes();
        registry.register("PENTHOUSE", new SuiteCreator()); // pretend it is a new type
        List<Room> rooms = new RoomLoader(registry).load(write("PENTHOUSE;901\n"));
        assertEquals("901", rooms.get(0).getRoomNumber());
    }

    @Test
    void missingFileIsReported() {
        assertThrows(UncheckedIOException.class, () -> loader.load(dir.resolve("nope.txt")));
    }
}
