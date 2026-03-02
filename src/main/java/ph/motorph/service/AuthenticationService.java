/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.service;

import java.util.Optional;
import ph.motorph.dao.UserRepository;
import ph.motorph.model.auth.User;

public class AuthenticationService {
    
    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Checks if the provided credentials are valid.
     */
    public boolean login(String username, String password) {
        // 1. Ask the DAO to find the user
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        // 2. If the user exists, verify the password and ensure the account isn't locked
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            return user.getPasswordHash().equals(password) && !user.isLocked();
        }
        
        // User not found
        return false;
    }
}
