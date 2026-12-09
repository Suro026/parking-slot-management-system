package com.parking.storage;

import com.parking.model.Admin;
import com.parking.model.Attendant;
import com.parking.model.User;
import java.nio.file.Path;

/*
 * UserRepository - users.csv file ka kaam.
 * Columns: username,passwordHash,fullName,role
 * role column se pata chalta hai ki Admin object banana hai ya Attendant.
 */
public class UserRepository extends CsvRepository<User> {

    public UserRepository(Path dataFolder) {
        super(dataFolder.resolve("users.csv"), "username,passwordHash,fullName,role");
    }

    @Override
    protected String[] toFields(User u) {
        return new String[]{u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getRole()};
    }

    @Override
    protected User fromFields(String[] f) {
        // POLYMORPHISM: dono Admin aur Attendant "User" type me hi return hote hain
        if (f[3].equals("ADMIN")) {
            return new Admin(f[0], f[1], f[2]);
        }
        return new Attendant(f[0], f[1], f[2]);
    }
}
