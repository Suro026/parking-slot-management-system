package com.parking.exception;

/*
 * AuthenticationException - Login fail: username ya password galat.
 * Kaun throw karta hai: AuthService.login me.
 * ParkingException ko extend karti hai (INHERITANCE), isliye ek hi catch se pakdi ja sakti hai.
 */
public class AuthenticationException extends ParkingException {

    public AuthenticationException(String message) {
        super(message);
    }
}
