package com.parking.exception;

/*
 * ParkingFullException - Us type ke liye ek bhi khaali bay nahi bacha.
 * Kaun throw karta hai: ParkingService.checkIn me bay dhundhte waqt.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class ParkingFullException extends ParkingException {

    public ParkingFullException(String message) {
        super(message);
    }
}
