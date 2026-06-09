package de.hsos.swa.AppUser.controller;

import de.hsos.swa.AppUser.entity.AppUser;

import java.util.List;

/**
 * @author Jona Kipke
 */

public interface AppUserManager {

    AppUser findByUsername(String username);

    boolean exists(String username);

    AppUser addNewUser(String username);

    List<AppUser> searchByUsername(String query);

    public List<AppUser> getAllUsers();

    public List<AppUser> getAllOtherUsers(String currentUsername);
}