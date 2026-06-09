package de.hsos.swa.Receipts.boundary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import de.hsos.swa.Receipts.entity.Receipt;

/**
 * @author Zülal Bilgin
 */

public record ReceiptDTO(String name, LocalDate date, BigDecimal amount, LocalDateTime timestamp, String photoPath, Long journalId) {

    public static ReceiptDTO from(Receipt receipt){
        return new ReceiptDTO(receipt.getName(), receipt.getDate(),receipt.getAmount(),receipt.getTimestamp(), receipt.getPhotoPath(), receipt.getJournal().getId());
    }
}
