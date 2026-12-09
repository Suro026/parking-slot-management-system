package com.parking.exception;

/*
 * SlotUnavailableException - Bay par ye kaam nahi ho sakta (jaise bhare hue bay ko delete karna).
 * Kaun throw karta hai: ParkingService.deleteSlot me.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class SlotUnavailableException extends ParkingException {

    public SlotUnavailableException(String message) {
        super(message);
    }
}
