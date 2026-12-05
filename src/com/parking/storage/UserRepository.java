package com.parking.storage;

import com.parking.model.Admin;
import com.parking.model.Attendant;
import com.parking.model.Role;
import com.parking.model.User;
import java.nio.file.Path;

public class UserRepository extends CsvRepository<User> {

    public UserRepository(Path dir) {
        super(dir.resolve("users.csv"), "username,passwordHash,fullName,role");
    }

    @Override
    protected String[] toFields(User u) {
        return new String[]{u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getRole().name()};
    }

    @Override
    protected User fromFields(String[] f) {
        return Role.valueOf(f[3]) == Role.ADMIN
                ? new Admin(f[0], f[1], f[2])
                : new Attendant(f[0], f[1], f[2]);
    }
}
