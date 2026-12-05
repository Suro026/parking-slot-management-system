package com.parking.service;

import com.parking.exception.AuthenticationException;
import com.parking.exception.InvalidInputException;
import com.parking.exception.ParkingException;
import com.parking.exception.RecordNotFoundException;
import com.parking.model.Admin;
import com.parking.model.Attendant;
import com.parking.model.Role;
import com.parking.model.User;
import com.parking.storage.UserRepository;
import com.parking.util.PasswordHasher;
import com.parking.util.Validator;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Handles sign-in and user administration. */
public class AuthService {

    private final UserRepository repo;
    private final List<User> users = new ArrayList<>();
    private User current;

    public AuthService(Path dir) {
        repo = new UserRepository(dir);
        try {
            users.addAll(repo.loadAll());
        } catch (IOException e) {
            System.err.println("Could not load users: " + e.getMessage());
        }
        if (users.isEmpty()) {
            users.add(new Admin("admin", PasswordHasher.hash("admin123"), "Surajit Sadhukhan"));
            users.add(new Attendant("attendant", PasswordHasher.hash("attend123"), "Samprikta Sadhukhan"));
            persist();
        }
    }

    public User login(String username, String password) throws AuthenticationException {
        String u = username == null ? "" : username.trim().toLowerCase();
        if (u.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Enter both username and password.");
        }
        for (User user : users) {
            if (user.getUsername().equals(u) && PasswordHasher.verify(password, user.getPasswordHash())) {
                current = user;
                return user;
            }
        }
        throw new AuthenticationException("Incorrect username or password.");
    }

    public void logout() { current = null; }

    public User getCurrentUser() { return current; }

    public List<User> getUsers() { return List.copyOf(users); }

    public void addUser(String username, String fullName, String password, Role role) throws ParkingException {
        String u = Validator.username(username);
        String n = Validator.name(fullName);
        Validator.password(password);
        if (users.stream().anyMatch(x -> x.getUsername().equals(u))) {
            throw new InvalidInputException("Username '" + u + "' already exists.");
        }
        String hash = PasswordHasher.hash(password);
        users.add(role == Role.ADMIN ? new Admin(u, hash, n) : new Attendant(u, hash, n));
        persist();
    }

    public void deleteUser(String username) throws ParkingException {
        if (current != null && current.getUsername().equals(username)) {
            throw new InvalidInputException("You cannot delete the account you are signed in with.");
        }
        User target = users.stream().filter(x -> x.getUsername().equals(username)).findFirst()
                .orElseThrow(() -> new RecordNotFoundException("User not found."));
        long admins = users.stream().filter(x -> x.getRole() == Role.ADMIN).count();
        if (target.getRole() == Role.ADMIN && admins <= 1) {
            throw new InvalidInputException("At least one administrator must remain.");
        }
        users.remove(target);
        persist();
    }

    private void persist() {
        try {
            repo.saveAll(users);
        } catch (IOException e) {
            System.err.println("Could not save users: " + e.getMessage());
        }
    }
}
