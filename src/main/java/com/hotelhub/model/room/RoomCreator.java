package com.hotelhub.model.room;

/** Factory Method: the Creator. Each concrete creator decides which Room subclass to instantiate. */
public abstract class RoomCreator {

    public abstract Room createRoom(String roomNumber, RoomStatus status);
}
