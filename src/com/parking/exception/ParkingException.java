package com.parking.exception;

/*
 * ParkingException - hamare project ki saari galtiyon (errors) ki PARENT class.
 * "extends Exception" matlab ye CHECKED exception hai: jahan bhi ye throw ho sakti hai,
 * wahan try-catch likhna ya throws likhna compiler ko zaroori lagta hai.
 * Fayda: screen wala code sirf "catch (ParkingException e)" likh kar saari galtiyan pakad leta hai
 *        aur e.getMessage() user ko dikha deta hai.
 */
public class ParkingException extends Exception {

    public ParkingException(String message) {
        super(message);   // message parent Exception me save ho jata hai
    }
}
