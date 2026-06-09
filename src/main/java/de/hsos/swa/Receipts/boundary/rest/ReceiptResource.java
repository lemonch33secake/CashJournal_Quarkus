package de.hsos.swa.Receipts.boundary.rest;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.stream.Collectors;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.common.util.RestMediaType;

import de.hsos.swa.Receipts.boundary.dto.ReceiptDTO;
import de.hsos.swa.Receipts.boundary.dto.ReceiptIdDTO;
import de.hsos.swa.Journals.controller.JournalManager;
import de.hsos.swa.Receipts.controller.ReceiptManager;
import de.hsos.swa.Journals.entity.Journal;
import de.hsos.swa.Receipts.entity.Receipt;
import io.quarkus.resteasy.reactive.links.InjectRestLinks;
import io.quarkus.resteasy.reactive.links.RestLink;
import io.quarkus.resteasy.reactive.links.RestLinkType;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;

/**
 * @author Zülal Bilgin
 */

@Path("api/journals/{journalId}/receipts")
@RequestScoped
@Transactional
@Produces({RestMediaType.APPLICATION_HAL_JSON })
@Consumes({RestMediaType.APPLICATION_HAL_JSON })
public class ReceiptResource {

    @Inject
    ReceiptManager manager;

    @Inject
    JournalManager journalManager;

    @GET
    @Produces(RestMediaType.APPLICATION_HAL_JSON)
    @RestLink(rel = "list_Receipt")
    @InjectRestLinks(RestLinkType.TYPE)
    public RestResponse<Collection<ReceiptIdDTO>> getAll(){

            Collection<Receipt> receipts = manager.getAll();
            return RestResponse.ok(receipts.stream().map(ReceiptIdDTO::from).collect(Collectors.toList()));
            
    
    }

    @GET
    @Path("/{id}")
    @RestLink(rel = "self_Receipt")
    @InjectRestLinks(RestLinkType.INSTANCE)
    public RestResponse<ReceiptIdDTO> getById(@PathParam("id") Long id){

            Receipt receipt = manager.getById(id);
            if(receipt == null){
                throw new NotFoundException("Receipt nicht gefunden");
            }
            return RestResponse.ok(ReceiptIdDTO.from(receipt));
        
    }

    @POST
    @RestLink(rel = "create_Receipt")
    @InjectRestLinks(RestLinkType.TYPE)
    @Produces(RestMediaType.APPLICATION_HAL_JSON)
    @Consumes(RestMediaType.APPLICATION_HAL_JSON)
    public RestResponse<ReceiptIdDTO> create(@PathParam("journalId") Long journalId, ReceiptDTO newReceipt){

        Journal journal = journalManager.getById(journalId);
        if(journal == null){
            throw new NotFoundException("Journal nicht gefunden");
        }

            if(newReceipt == null
                || newReceipt.name() == null
                || newReceipt.date() == null
                || newReceipt.amount().compareTo(BigDecimal.ZERO) <= 0
            ){
                throw new BadRequestException();
            }

            Receipt receipt = new Receipt();
            receipt.setName(newReceipt.name());
            receipt.setDate(newReceipt.date());
            receipt.setAmount(newReceipt.amount());
            receipt.setJournal(journal);

            manager.createByInput(receipt);

            return RestResponse.ResponseBuilder.create(RestResponse.Status.CREATED, ReceiptIdDTO.from(receipt)).build();
    
    }
    
    @PUT
    @Path("/{id}")
    @RestLink(rel = "update_Receipt")
    @InjectRestLinks(RestLinkType.INSTANCE)
    public RestResponse<ReceiptIdDTO> update(@PathParam("id") Long id, ReceiptDTO dto){

        if(dto == null
            || dto.name() == null
            || dto.date() == null
            || (dto.amount() == null || dto.amount().compareTo(BigDecimal.ZERO) == 0)){
                throw new BadRequestException();
            }

            Receipt receipt = manager.getById(id);
            if(receipt == null){
                throw new NotFoundException("Receipt nicht gefunden!");
            }

            receipt.setName(dto.name());
            receipt.setDate(dto.date());
            receipt.setAmount(dto.amount());
            receipt.setTimestamp(dto.timestamp());

            if(dto.photoPath() != null){
            receipt.setPhotoPath(dto.photoPath());
            }
            manager.update(receipt);
            return RestResponse.ok(ReceiptIdDTO.from(receipt));
    }

    @DELETE
    @Produces(RestMediaType.APPLICATION_HAL_JSON)
    @Consumes(RestMediaType.APPLICATION_HAL_JSON)
    @Path("/{id}")
    public RestResponse<Void> delete(@PathParam("id") Long id) {
    

            Receipt receipt = manager.getById(id);

            if(receipt == null){
                throw new NotFoundException("Receipt nicht gefunden!");
            }

            manager.remove(receipt);
            return RestResponse.noContent();


    }
}