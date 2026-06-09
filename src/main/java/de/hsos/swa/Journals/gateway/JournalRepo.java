package de.hsos.swa.Journals.gateway;

import java.math.BigDecimal;
import java.util.List;

import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.Journals.controller.JournalIdentifier;
import de.hsos.swa.Journals.entity.Journal;
import de.hsos.swa.Journals.controller.JournalManager;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

/**
 * @author Zülal Bilgin
 * @author Jona Kipke
 */

@ApplicationScoped
public class JournalRepo implements JournalManager, JournalIdentifier {

    @Inject
    EntityManager em;

    @Inject
    SecurityIdentity identity;

    //alle journals
    @Transactional
    public List<Journal> getAll() {
        String username = getCurrentUsername();
        if (username == null) {
            return List.of();
        }

        return getAllAccessibleTo(username);
    }

    @Transactional
    public List<Journal> getAllAccessibleTo(String username) {
        return em.createQuery("""
            SELECT DISTINCT j 
            FROM Journal j 
            LEFT JOIN FETCH j.sharedWithUsers
            WHERE j.ownerUsername = :username 
            OR EXISTS (
                SELECT 1 
                FROM j.sharedWithUsers su 
                WHERE su.username = :username
            )
            """, Journal.class)
            .setParameter("username", username)
            .getResultList();
    }

    private String getCurrentUsername() {
        if (identity.isAnonymous() || identity.getPrincipal() == null) {
            return null;
        }
        return identity.getPrincipal().getName();
    }

    @Transactional
    public Journal getById(Long id) {
        return em.find(Journal.class, id);
    }

    @Transactional
    public Journal create(Journal journal) {
        em.persist(journal);
       return journal;
    }

    @Transactional
    public Journal update(Journal journal) {
        return em.merge(journal);
    }

    /*@Transactional
    public void remove(Journal journal) {
        em.remove(journal);
    }*/

    @Transactional
    public void removeById(Long id) {
        Journal managed = em.find(Journal.class, id);
        if (managed != null) {
            em.remove(managed);
        }
    }


    @Transactional
    public void shareJournalWithUser(Journal journal, AppUser user, String currentUsername) {
        
        if (!hasAccess(journal, currentUsername)) {
            throw new IllegalStateException("Nur der Owner kann dieses Journal teilen");
        }

        if (!journal.getSharedWithUsers().contains(user)) {
            journal.getSharedWithUsers().add(user);
            em.merge(journal); 
        }
    }

    @Transactional
    public boolean hasAccess(Journal journal, String username) {
        return journal.getOwnerUsername().equals(username) ||
            journal.getSharedWithUsers().stream()
                    .anyMatch(u -> u.getUsername().equals(username));
    }

    @Transactional
    public void removeSelfFromJournal(Long journalId) {
        String username = getCurrentUsername();
        if (username == null) {
            throw new SecurityException("Nicht authentifiziert");
        }

        Journal journal = em.find(Journal.class, journalId);
        if (journal == null) {
            throw new NotFoundException("Journal nicht gefunden");
        }

        AppUser self = em.find(AppUser.class, username);
        if (self == null) {
            throw new IllegalStateException("Aktueller Benutzer nicht gefunden");
        }

        if (journal.getSharedWithUsers().remove(self)) {
            em.merge(journal);
        }
    }

    @Transactional
    public BigDecimal getTotalAmountForJournal(Long journalId) {
        BigDecimal sum = em.createQuery("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM Receipt r
            WHERE r.journal.id = :journalId
            """, BigDecimal.class)
            .setParameter("journalId", journalId)
            .getSingleResult();

        return sum == null ? BigDecimal.ZERO : sum;
    }
}
