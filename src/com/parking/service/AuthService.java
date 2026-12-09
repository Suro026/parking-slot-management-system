package com.parking.service;

import com.parking.exception.AuthenticationException;
import com.parking.exception.InvalidInputException;
import com.parking.exception.ParkingException;
import com.parking.exception.RecordNotFoundException;
import com.parking.model.Admin;
import com.parking.model.Attendant;
import com.parking.model.User;
import com.parking.storage.UserRepository;
import com.parking.util.PasswordHasher;
import com.parking.util.Validator;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * AuthService - login aur staff accounts ka kaam.
 * Login, naya user banana, user delete karna (admin ke liye). Users users.csv me save hote hain.
 */
public class AuthService {

    private final UserRepository repo;
    private final List<User> users;

    public AuthService(Path dataFolder) throws IOException {
        this.repo = new UserRepository(dataFolder);
        boolean firstRun = !repo.exists();
        this.users = repo.loadAll();

        if (firstRun) {
            // Pehli baar: do default account bana do (password hash karke)
            users.add(new Admin("admin", PasswordHasher.hash("admin123"), "Surajit Sadhukhan"));
            users.add(new Attendant("attendant", PasswordHasher.hash("attend123"), "Samprikta Sadhukhan"));
            repo.saveAll(users);
        }
    }

    // LOGIN: username dhundo, password ka hash match karo. Sahi ho to User object wapas.
    public User login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Enter both username and password.");
        }
        for (User u : users) {
            if (u.getUsername().equals(username.trim())
                    && PasswordHasher.matches(password, u.getPasswordHash())) {
                return u;
            }
        }
        // Dhyan: ye nahi bataya ki username galat tha ya password (security ke liye)
        throw new AuthenticationException("Incorrect username or password.");
    }

    // Naya staff account (admin ke liye)
    public void addUser(String username, String fullName, String password, boolean admin)
            throws ParkingException {
        String uname = Validator.username(username);
        String name = Validator.name(fullName);
        String pass = Validator.password(password);

        for (User u : users) {
            if (u.getUsername().equals(uname)) {
                throw new InvalidInputException("Username '" + uname + "' already exists.");
            }
        }
        String hash = PasswordHasher.hash(pass);
        if (admin) {
            users.add(new Admin(uname, hash, name));
        } else {
            users.add(new Attendant(uname, hash, name));
        }
        save();
    }

    /*
     * User delete karo. Do rules (FR-34):
     *   1) jis account se abhi login hain use delete nahi kar sakte
     *   2) aakhri admin ko delete nahi kar sakte (warna koi admin bachega hi nahi)
     */
    public void deleteUser(String username, String currentUsername) throws ParkingException {
        if (username.equals(currentUsername)) {
            throw new InvalidInputException("You cannot delete the account you are signed in with.");
        }
        User target = null;
        int adminCount = 0;
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                target = u;
            }
            if (u.canAdminister()) {
                adminCount++;
            }
        }
        if (target == null) {
            throw new RecordNotFoundException("User not found.");
        }
        if (target.canAdminister() && adminCount == 1) {
            throw new InvalidInputException("The last administrator cannot be deleted.");
        }
        users.remove(target);
        save();
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    private void save() throws ParkingException {
        try {
            repo.saveAll(users);
        } catch (IOException e) {
            throw new ParkingException("Could not save users: " + e.getMessage());
        }
    }
}
