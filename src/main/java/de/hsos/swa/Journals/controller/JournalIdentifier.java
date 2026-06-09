package de.hsos.swa.Journals.controller;

import java.math.BigDecimal;

import de.hsos.swa.Journals.entity.Journal;

/**
 * @author Jona Kipke
 */

public interface JournalIdentifier {

    public Journal getById(Long id);

    public BigDecimal getTotalAmountForJournal(Long journalId);

}
