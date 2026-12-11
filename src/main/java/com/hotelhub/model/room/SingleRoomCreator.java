package com.hotelhub.model.room;

/** Factory Method: ConcreteCreator for SingleRoom. */
public class SingleRoomCreator extends RoomCreator {

    @Override
    public Room createRoom(String roomNumber, RoomStatus status) {
        return new SingleRoom(roomNumber, status);
    }
}
