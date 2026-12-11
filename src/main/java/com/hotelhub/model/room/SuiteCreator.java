package com.hotelhub.model.room;

/** Factory Method: ConcreteCreator for Suite. */
public class SuiteCreator extends RoomCreator {

    @Override
    public Room createRoom(String roomNumber, RoomStatus status) {
        return new Suite(roomNumber, status);
    }
}
