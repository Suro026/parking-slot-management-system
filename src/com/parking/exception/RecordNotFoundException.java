package com.parking.exception;

/*
 * RecordNotFoundException - Jo ticket / bay / user dhundha wo mila hi nahi.
 * Kaun throw karta hai: ParkingService aur AuthService me.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class RecordNotFoundException extends ParkingException {

    public RecordNotFoundException(String message) {
        super(message);
    }
}
