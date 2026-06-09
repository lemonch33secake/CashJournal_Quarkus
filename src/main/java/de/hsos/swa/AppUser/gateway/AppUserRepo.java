package de.hsos.swa.AppUser.gateway;

import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.AppUser.controller.AppUserManager;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * @author Jona Kipke
 */

@ApplicationScoped
public class AppUserRepo implements AppUserManager {

    @Inject
    EntityManager em;

    public AppUser findByUsername(String username) {
        return em.find(AppUser.class, username);
    }

    public boolean exists(String username) {
        return findByUsername(username) != null;
    }

    @Transactional
    public AppUser addNewUser(String username) {
        AppUser user = findByUsername(username);
        if (user == null) {
            user = new AppUser(username);
            em.persist(user);
        }
        return user;
    }

    public List<AppUser> searchByUsername(String query) {
        return em.createQuery(
                "SELECT u FROM AppUser u WHERE LOWER(u.username) LIKE :query",
                AppUser.class)
            .setParameter("query", "%" + query.toLowerCase() + "%")
            .getResultList();
    }

    public List<AppUser> getAllUsers() {
        return em.createQuery("SELECT u FROM AppUser u", AppUser.class)
                 .getResultList();
    }

    public List<AppUser> getAllOtherUsers(String currentUsername) {
    if (currentUsername == null || currentUsername.isBlank()) {
        return List.of();
    }

    return em.createQuery(
            "SELECT u FROM AppUser u " +
            "WHERE u.username != :current " +
            "ORDER BY u.username ASC",
            AppUser.class)
        .setParameter("current", currentUsername)
        .getResultList();
    }
}
