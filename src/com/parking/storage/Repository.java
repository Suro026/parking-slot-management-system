package com.parking.storage;

import java.io.IOException;
import java.util.List;

/** Generic persistence contract (interface + generics). */
public interface Repository<T> {
    List<T> loadAll() throws IOException;
    void saveAll(List<T> items) throws IOException;
}
