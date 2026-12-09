package com.parking.exception;

/*
 * DuplicateVehicleException - Wahi gaadi pehle se andar parked hai, dubara check-in nahi ho sakta.
 * Kaun throw karta hai: ParkingService.checkIn me duplicate check par.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class DuplicateVehicleException extends ParkingException {

    public DuplicateVehicleException(String message) {
        super(message);
    }
}
