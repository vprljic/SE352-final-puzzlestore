package edu.prljic.puzzlestore.services;

import edu.prljic.puzzlestore.entities.User;

import java.util.Optional;

public interface UserService {
    User registerNewCustomerAccount(User user);
    Optional<User> getUserByEmail(String email);
    boolean emailExists(String email);

    /** Updates the user's first and last name. */
    User updateProfile(User user, String firstName, String lastName);

    /** Changes the user's password after verifying the current one.
     *  Throws IllegalArgumentException if currentPassword is wrong or newPassword is too short. */
    void changePassword(User user, String currentPassword, String newPassword);
}
