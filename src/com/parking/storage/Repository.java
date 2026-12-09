package com.parking.storage;

import java.io.IOException;
import java.util.List;

/*
 * Repository<T> - data save/load karne ka contract (INTERFACE + GENERICS).
 * <T> ka matlab: koi bhi type (ParkingSlot, Ticket, User). Ek hi interface teeno ke liye chalega.
 * Service class sirf is interface ko jaanti hai, ye nahi ki data CSV file me hai.
 * Kal ko database lagana ho to nayi class likho, service ka code wahi rahega.
 */
public interface Repository<T> {

    // Poori file padh kar objects ki list wapas do
    List<T> loadAll() throws IOException;

    // Poori list file me likh do
    void saveAll(List<T> items) throws IOException;
}
