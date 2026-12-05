package com.parking.exception;

/** Root of the application's checked exception hierarchy. */
public class ParkingException extends Exception {
    public ParkingException(String message) { super(message); }
    public ParkingException(String message, Throwable cause) { super(message, cause); }
}
