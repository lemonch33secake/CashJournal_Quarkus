package de.hsos.swa.Journals.controller;

import java.math.BigDecimal;
import java.util.List;

import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.Journals.entity.Journal;

/**
 * @author Zülal Bilgin
 */

public interface JournalManager {

    public List<Journal> getAll();

    public Journal getById(Long id);

    public Journal create(Journal journal);

    public Journal update(Journal journal);

    //public void remove(Journal journal);

    public void removeById(Long id);

    public void shareJournalWithUser(Journal journal, AppUser user, String currentUsername);

    public boolean hasAccess(Journal journal, String username);

    public void removeSelfFromJournal(Long journalId);

    public BigDecimal getTotalAmountForJournal(Long journalId);
}
