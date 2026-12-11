package com.hotelhub.model.room;

/**
 * Status of a room. The rules each status implies live HERE (not in if/else chains elsewhere):
 * a room under maintenance cannot be booked, and a room can only be checked into when it is AVAILABLE
 * (a DIRTY room must be cleaned first).
 */
public enum RoomStatus {

    AVAILABLE(true, true, ""),
    OCCUPIED(true, false, "a guest is still in the room"),
    DIRTY(true, false, "it must be cleaned first"),
    MAINTENANCE(false, false, "it is under maintenance");

    private final boolean bookable;
    private final boolean checkInAllowed;
    private final String checkInHint;

    RoomStatus(boolean bookable, boolean checkInAllowed, String checkInHint) {
        this.bookable = bookable;
        this.checkInAllowed = checkInAllowed;
        this.checkInHint = checkInHint;
    }

    /** Short explanation shown when a check-in is refused because of this status. */
    public String getCheckInHint() {
        return checkInHint;
    }

    public boolean isBookable() {
        return bookable;
    }

    public boolean isCheckInAllowed() {
        return checkInAllowed;
    }
}
