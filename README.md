package com.devtask.service;

import com.devtask.exception.ValidationException;
import com.devtask.model.User;
import com.devtask.repository.UserRepository;
import com.devtask.util.AppLogger;
import com.devtask.util.PasswordUtil;
import com.devtask.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for user registration, login, and profile retrieval.
 * All business rules (duplicate checks, empty-value checks, password
 * verification) live here - the repository layer never makes decisions,
 * it only persists/reads what it's told to.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    // Constructor for dependency injection (useful for unit testing with mocks)
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String email, String password, String fullName) {
        AppLogger.info(UserService.class, "Registering new user: " + username);

        // ---- Validation: empty values blocked ----
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireValidEmail(email);
        ValidationUtil.requireMinLength(password, 6, "Password");
        ValidationUtil.requireNonBlank(fullName, "Full name");

        // ---- Validation: duplicate users blocked ----
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ValidationException("Username already taken: " + username);
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ValidationException("Email already registered: " + email);
        }

        String hashedPassword = PasswordUtil.hash(password);
        User user = new User(username.trim(), email.trim(), hashedPassword, fullName.trim());
        User saved = userRepository.save(user);

        AppLogger.info(UserService.class, "User registered successfully: id=" + saved.getId());
        return saved.withoutSensitiveData();
    }

    public User login(String username, String password) {
        AppLogger.info(UserService.class, "Login attempt for username: " + username);

        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            AppLogger.warn(UserService.class, "Login failed - unknown username: " + username);
            throw new ValidationException("Invalid username or password");
        }

        User user = userOpt.get();
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            AppLogger.warn(UserService.class, "Login failed - wrong password for username: " + username);
            throw new ValidationException("Invalid username or password");
        }

        AppLogger.info(UserService.class, "Login successful for username: " + username);
        return user.withoutSensitiveData();
    }

    public User getProfile(Long userId) {
        ValidationUtil.requireNonNull(userId, "User ID");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.devtask.exception.ResourceNotFoundException(
                        "No user found with id " + userId));
        return user.withoutSensitiveData();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll().stream()
                .map(User::withoutSensitiveData)
                .toList();
    }
}
