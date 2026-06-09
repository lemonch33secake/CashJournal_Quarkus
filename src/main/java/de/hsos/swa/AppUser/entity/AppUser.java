package de.hsos.swa.AppUser.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * @author Jona Kipke
 */

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @Column(nullable = false, unique = true)
    private String username;

    protected AppUser() {}

    public AppUser(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
