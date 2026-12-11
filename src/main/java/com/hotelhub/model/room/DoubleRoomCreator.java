package com.hotelhub.model.room;

/** Factory Method: ConcreteCreator for DoubleRoom. */
public class DoubleRoomCreator extends RoomCreator {

    @Override
    public Room createRoom(String roomNumber, RoomStatus status) {
        return new DoubleRoom(roomNumber, status);
    }
}
