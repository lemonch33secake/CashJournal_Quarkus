package de.hsos.swa.Receipts.boundary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import io.quarkus.resteasy.reactive.links.RestLinkId;
import de.hsos.swa.Receipts.entity.Receipt;

/**
 * @author Zülal Bilgin
 */

public record ReceiptIdDTO(@RestLinkId Long id, String name, LocalDate date, BigDecimal amount, LocalDateTime timestamp, String photoString, Long journalId) {

    public static ReceiptIdDTO from(Receipt receipt){
        return new ReceiptIdDTO(receipt.getId(), receipt.getName(), receipt.getDate(), receipt.getAmount(), receipt.getTimestamp(), receipt.getPhotoPath(), receipt.getJournal().getId());
    }
}
