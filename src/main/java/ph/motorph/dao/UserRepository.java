/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.dao;

import java.util.Optional;
import ph.motorph.model.auth.User;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    void save(User user);
}
