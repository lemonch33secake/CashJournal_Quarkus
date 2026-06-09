package de.hsos.swa.Receipts.boundary.web;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.stream.Collectors;

import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

import de.hsos.swa.Journals.controller.JournalIdentifier;
import de.hsos.swa.Receipts.boundary.web.adapter.ReceiptForm;
import de.hsos.swa.Receipts.boundary.dto.ReceiptIdDTO;
import de.hsos.swa.Receipts.controller.ReceiptManager;
import de.hsos.swa.Journals.entity.Journal;
import de.hsos.swa.Receipts.entity.Receipt;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * @author Zülal Bilgin
 * @author Jona Kipke
 */

@Path("journals/{journalId}/receipts")
@RequestScoped
@Transactional
@Produces({ MediaType.TEXT_HTML})
@Consumes({ MediaType.TEXT_HTML, MediaType.APPLICATION_FORM_URLENCODED})
public class ReceiptWebResource {

    @Inject
    ReceiptManager receiptManager;

    @Inject
    JournalIdentifier jId;

    @Inject @Location("receipts/receipts") Template receipts;
    @Inject @Location("receipts/updateReceipt") Template updateReceipt;

    @Inject @Location("journals/journalById") Template journalById;

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
        public TemplateInstance getAll() {
            Collection<ReceiptIdDTO> receiptDTOs = receiptManager.getAll()
                    .stream()
                    .map(ReceiptIdDTO::from)
                    .collect(Collectors.toList());

            return receipts.data("receipts", receiptDTOs);
        }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/{id}/get")
    public TemplateInstance getById(@PathParam("id") Long id){
        Receipt receipt = receiptManager.getById(id);
        if(receipt == null){
            throw new NotFoundException("Receipt nicht gefunden");
        }

        Journal journal = receipt.getJournal();
        if (journal == null) {
            throw new NotFoundException("Receipt hat kein Journal");
        }
        return updateReceipt.data("receipt", receipt).data("journal", journal);
    }

    @Timeout(2000)
    @POST
    @Path("/post")
    public jakarta.ws.rs.core.Response create(@PathParam("journalId") Long journalId, @BeanParam ReceiptForm newReceipt){

        Journal journal = jId.getById(journalId);
        if(journal == null){
            throw new NotFoundException("Journal nicht gefunden");
        }
            if(newReceipt == null
                || newReceipt.name == null
                || newReceipt.date == null
                || newReceipt.amount == null
            ){
                throw new BadRequestException();
            }

            Receipt receipt = new Receipt();
            receipt.setName(newReceipt.name);
            receipt.setDate(newReceipt.date);
            receipt.setAmount(newReceipt.amount);
            receipt.setPhotoPath(newReceipt.photoPath);
            receipt.setJournal(journal);

            receiptManager.createByInput(receipt);

            return jakarta.ws.rs.core.Response.seeOther(java.net.URI.create("/journals/" + journalId + "/get")).build();
                
    }

    @Timeout(2000)
    @POST
    @Path("/{id}/update")
    public TemplateInstance update(@PathParam("journalId") Long journalId, @PathParam("id") Long receiptId, @BeanParam ReceiptForm newReceipt){
    
        Journal journal = jId.getById(journalId);
        if(journal == null){
            throw new NotFoundException("Journal nicht gefunden");
        }
        
        Receipt receipt = journal.getReceipt().stream()
            .filter(r -> r.getId().equals(receiptId))
            .findFirst()
            .orElseThrow(() -> new NotFoundException("Receipt nicht gefunden"));

        if(newReceipt == null
            || newReceipt.name == null
            || newReceipt.date == null
            || newReceipt.amount == null
        ){
            throw new BadRequestException();
            }

            receipt.setName(newReceipt.name);
            receipt.setDate(newReceipt.date);
            receipt.setAmount(newReceipt.amount);
            receipt.setPhotoPath(newReceipt.photoPath);

            receiptManager.createByInput(receipt);

            BigDecimal totalAmount = jId.getTotalAmountForJournal(journalId);
            
            return journalById.data("journal", journal).data("receipt", receipt).data("totalAmount", totalAmount);
                
    }

    @Timeout(2000)
    @POST
    @Path("/{id}/delete")
    public jakarta.ws.rs.core.Response delete(@PathParam("journalId") Long journalId, @PathParam("id") Long id) {

            Journal journal = jId.getById(journalId);
            if(journal == null){
                throw new NotFoundException("Journal nicht gefunden!");
            }

            Receipt receipt = receiptManager.getById(id);
            if(receipt == null){
                throw new NotFoundException("Receipt nicht gefunden!");
            }

            if (receipt.getJournal() == null || !receipt.getJournal().getId().equals(journalId)) {
                throw new NotFoundException("Receipt gehört nicht zu diesem Journal");
            }
        
            journal.removeReceipt(receipt);
            receiptManager.remove(receipt);
            return jakarta.ws.rs.core.Response.seeOther(java.net.URI.create("/journals/" + journalId + "/get")).build();

    }

}
