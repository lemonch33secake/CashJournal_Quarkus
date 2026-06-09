package de.hsos.swa.Journals.boundary.dto;

import java.time.LocalDate;
import java.util.Set;

import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.Journals.entity.Journal;

/**
 * @author Zülal Bilgin
 */

public record JournalDTO(String name, LocalDate start_date, LocalDate end_date, String ownerUsername, Set<AppUser> sharedWithUsers) {
    public static JournalDTO from(Journal journal){
        return new JournalDTO(journal.getName(), journal.getStart(), journal.getEnd(), journal.getOwnerUsername(), journal.getSharedWithUsers());
    }
}
