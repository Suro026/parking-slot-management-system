package com.parking.exception;

/*
 * InvalidInputException - User ne galat data dala (galat plate, phone, naam, password etc.).
 * Kaun throw karta hai: Validator ya service jab input galat paye to throw karta hai.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class InvalidInputException extends ParkingException {

    public InvalidInputException(String message) {
        super(message);
    }
}
