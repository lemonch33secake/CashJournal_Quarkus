package de.hsos.swa.Receipts.boundary.web.adapter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.jboss.resteasy.reactive.RestForm;

/**
 * @author Zülal Bilgin
 */

public class ReceiptForm {

    @RestForm("date")
    public LocalDate date;

    @RestForm("name")
    public String name;

    @RestForm("amount")
    public BigDecimal amount;

    @RestForm("timestamp")
    public LocalDateTime timestamp;

    @RestForm("photoPath")
    public String photoPath;

    @RestForm("journalId")
    public Long journalId;

}
