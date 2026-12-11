package com.hotelhub.model.room;

import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.model.value.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    private final RoomCreatorRegistry registry = registryWithAllTypes();

    static RoomCreatorRegistry registryWithAllTypes() {
        RoomCreatorRegistry r = new RoomCreatorRegistry();
        r.register("SINGLE", new SingleRoomCreator());
        r.register("DOUBLE", new DoubleRoomCreator());
        r.register("SUITE", new SuiteCreator());
        return r;
    }

    private Room room(String type, RoomStatus status) {
        return registry.create(type, "X1", status);
    }

    @Test
    void singleCosts50PerNight() {
        assertEquals(Money.of("150"), room("SINGLE", RoomStatus.AVAILABLE).calculateRoomCharge(3));
    }

    @Test
    void doubleCosts80PlusBreakfast10PerNight() {
        assertEquals(Money.of("180"), room("DOUBLE", RoomStatus.AVAILABLE).calculateRoomCharge(2));
    }

    @Test
    void suiteCosts150Plus30PerNightPlusBasket25Once() {
        // 8 nights: 150x8 + 30x8 + 25 = 1465 (the P3 example in the PDF)
        assertEquals(Money.of("1465"), room("SUITE", RoomStatus.AVAILABLE).calculateRoomCharge(8));
        // the basket is charged once, not per night
        assertEquals(Money.of("205"), room("SUITE", RoomStatus.AVAILABLE).calculateRoomCharge(1));
    }

    @Test
    void l3_roomUnderMaintenanceCannotBeBooked() {
        Room r = room("SUITE", RoomStatus.MAINTENANCE);
        RoomNotAvailableException e = assertThrows(RoomNotAvailableException.class, r::assertBookable);
        assertTrue(e.getMessage().contains("MAINTENANCE"));
    }

    @Test
    void dirtyOrOccupiedRoomCanBeBookedForTheFutureButNotCheckedInto() {
        Room dirty = room("SINGLE", RoomStatus.DIRTY);
        assertDoesNotThrow(dirty::assertBookable);
        RoomNotAvailableException e =
                assertThrows(RoomNotAvailableException.class, dirty::assertCheckInAllowed);
        assertTrue(e.getMessage().contains("cleaned"));
        assertThrows(RoomNotAvailableException.class,
                room("SINGLE", RoomStatus.OCCUPIED)::assertCheckInAllowed);
    }

    @Test
    void availableRoomCanBeCheckedInto() {
        assertDoesNotThrow(room("DOUBLE", RoomStatus.AVAILABLE)::assertCheckInAllowed);
    }

    @Test
    void statusChanges() {
        Room r = room("SINGLE", RoomStatus.AVAILABLE);
        r.markOccupied();
        assertEquals(RoomStatus.OCCUPIED, r.getStatus());
        r.markDirty();
        assertEquals(RoomStatus.DIRTY, r.getStatus());
        r.markAvailable();
        assertEquals(RoomStatus.AVAILABLE, r.getStatus());
    }

    @Test
    void unknownRoomTypeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> registry.create("PENTHOUSE", "9", RoomStatus.AVAILABLE));
    }
}
