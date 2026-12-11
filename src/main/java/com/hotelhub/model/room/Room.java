package com.hotelhub.model.room;

import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.model.value.Money;

import java.util.Objects;

/**
 * A hotel room. Each room type decides its own price (polymorphism): there is no switch on the type.
 * Template method: {@link #calculateRoomCharge(long)} = nightly charge x nights + one-time charge.
 */
public abstract class Room {

    private final String roomNumber;
    private RoomStatus status;

    protected Room(String roomNumber, RoomStatus status) {
        this.roomNumber = Objects.requireNonNull(roomNumber, "roomNumber");
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public RoomStatus getStatus() {
        return status;
    }

    /** Room price only (no extras, no adjustments, no VAT). Full precision, not rounded. */
    public final Money calculateRoomCharge(long nights) {
        return nightlyCharge().times(nights).plus(oneTimeCharge());
    }

    protected abstract Money nightlyCharge();

    /** Charge paid once per booking. Most rooms have none. */
    protected Money oneTimeCharge() {
        return Money.zero();
    }

    /** Rooms under maintenance cannot be booked. */
    public void assertBookable() {
        if (!status.isBookable()) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " cannot be booked: its status is " + status);
        }
    }

    /** A dirty (or occupied, or under maintenance) room cannot be checked into. */
    public void assertCheckInAllowed() {
        if (!status.isCheckInAllowed()) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " cannot be checked into: its status is " + status
                            + " (" + status.getCheckInHint() + ")");
        }
    }

    public void markOccupied() {
        status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        status = RoomStatus.DIRTY;
    }

    public void markAvailable() {
        status = RoomStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " " + roomNumber + " [" + status + "]";
    }
}
