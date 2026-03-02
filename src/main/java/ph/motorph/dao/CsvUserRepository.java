/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.dao;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import ph.motorph.model.auth.User;

public class CsvUserRepository implements UserRepository {
    
    private final String filePath;
    private final Map<String, User> userMap = new HashMap<>();

    public CsvUserRepository(String filePath) {
        this.filePath = filePath;
        loadFromCsv();
    }

    private void loadFromCsv() {
        userMap.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip the header line
            
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                
                // Ensure to have at least a username and password
                if (fields.length < 2) continue; 

                String username = fields[0].trim();
                String password = fields[1].trim();
                
                User user = new User(username, password);
                
                // If there's a 3rd column for the "locked" status
                if (fields.length >= 3) {
                    user.setLocked(Boolean.parseBoolean(fields[2].trim()));
                }
                
                userMap.put(username, user);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read users CSV at " + filePath + ". " + e.getMessage());
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(userMap.get(username));
    }

    @Override
    public void save(User user) {
        userMap.put(user.getUsername(), user);
        
    }
}
