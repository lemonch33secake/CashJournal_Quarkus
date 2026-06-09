package de.hsos.swa.Journals.boundary.web;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Collection;
import java.util.stream.Collectors;

import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

import de.hsos.swa.Journals.boundary.web.adapter.JournalForm;
import de.hsos.swa.Journals.boundary.dto.JournalIdDTO;
import de.hsos.swa.AppUser.controller.AppUserManager;
import de.hsos.swa.Journals.controller.JournalManager;
import de.hsos.swa.AppUser.entity.AppUser;
import de.hsos.swa.Journals.entity.Journal;
import de.hsos.swa.Receipts.entity.Receipt;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Zülal Bilgin
 * @author Jona Kipke
 */

@Path("/journals")
@RequestScoped
public class JournalWebResource {

    @Inject
    JournalManager journalManager;


    @Inject
    AppUserManager appUserManager;

    @Inject
    SecurityIdentity identity;

    @Inject @Location("journals/journals") Template journals;
    @Inject @Location("journals/journalById") Template journalById;
    @Inject @Location("journals/createJournal") Template createJournal;
    @Inject @Location("journals/shareJournal") Template shareJournal;

    @Inject @Location("receipts/createReceipt") Template createReceipt;
    @Inject @Location("receipts/createReceiptById") Template createReceiptById;

    @Timeout(2000)
    @GET
    @Path("/getJournal")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getJournal(){
        return createJournal.instance();
    }

    @Timeout(2000)
    @POST
    @Path("/createJournal")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance create(@BeanParam JournalForm newJournal){
            String currentUsername = identity.getPrincipal().getName();

            if(newJournal == null
                || newJournal.name == null
                || newJournal.start_date == null
                || newJournal.end_date == null
            ){
                throw new BadRequestException();
            }
            Journal journal = new Journal();
            journal.setName(newJournal.name);
            journal.setStart(newJournal.start_date);
            journal.setEnd(newJournal.end_date);
            journal.setOwnerUsername(identity.getPrincipal().getName());

            journalManager.create(journal);

            BigDecimal totalAmount = journalManager.getTotalAmountForJournal(journal.getId());

            Collection<JournalIdDTO> journalDTOs = journalManager.getAll()
                .stream()
                .map(JournalIdDTO::from)
                .collect(Collectors.toList());

            return journals.data("journal", journal).data("journals",journalDTOs).data("currentUsername", currentUsername).data("totalAmount", totalAmount);
    }

    @Timeout(15000)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/getall")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getAll() {
        String currentUsername = identity.getPrincipal().getName();

        Collection<JournalIdDTO> journalDTOs = journalManager.getAll()
                .stream()
                .map(JournalIdDTO::from)
                .collect(Collectors.toList());

        return journals.data("journals", journalDTOs)
                        .data("currentUsername", currentUsername);
    }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/getAdd")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getAdd() {

        Collection<JournalIdDTO> journalDTOs = journalManager.getAll()
                .stream()
                .map(JournalIdDTO::from)
                .collect(Collectors.toList());

        return createReceipt.data("journals",journalDTOs);
    }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Produces(MediaType.TEXT_HTML)
    @Path("/{id}/get")
    public TemplateInstance getById(@PathParam("id") Long id){
            Journal journal = journalManager.getById(id);
            if(journal == null){
               throw new NotFoundException("Journal nicht gefunden");
            }
            BigDecimal totalAmount = journalManager.getTotalAmountForJournal(journal.getId());
            return journalById.data("journal",journal).data("totalAmount", totalAmount);
    }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Produces(MediaType.TEXT_HTML)
    @Path("/{id}/getAddById")
    public TemplateInstance getAddById(@PathParam("id") Long journalId){
        Journal journal = journalManager.getById(journalId);
        if(journal == null){
            throw new NotFoundException("Journal nicht gefunden");
        }
        Receipt receipt = new Receipt();
        return createReceiptById.data("journal",journal).data("receipt", receipt);
    }

    @Timeout(2000)
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Path("/{id}/delete")
    //Mit templateinstance bleibt es bei dem path der gelöschten id, fehler beim laden der seite
    //PRG-Pattern: https://en.wikipedia.org/wiki/Post/Redirect/Get
    //seeOther Response - Redirect: https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/303
    public jakarta.ws.rs.core.Response delete(@PathParam("id") Long id){
            Journal journal = journalManager.getById(id);
            if(journal == null){
                throw new NotFoundException("Journal nicht gefunden");
            }

            journalManager.removeById(id);
            
            return jakarta.ws.rs.core.Response.seeOther(java.net.URI.create("/journals/getall")).build();
    }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/{id}/share")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance shareJournal(@PathParam("id") Long journalId) {
        Journal journal = journalManager.getById(journalId);
        if (journal == null) {
            throw new NotFoundException("Journal nicht gefunden");
        }
        return shareJournal.data("journal", journal);
    }

    @Timeout(2000)
    @POST
    @Path("/{id}/share")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance shareJournal(
            @PathParam("id") Long journalId,
            @FormParam("username") String usernameToShare) {

        Journal journal = journalManager.getById(journalId);
        if (journal == null) {
            throw new NotFoundException("Journal nicht gefunden");
        }

        if (usernameToShare == null || usernameToShare.trim().isBlank()) {
            return journalById
                    .data("journal", journal)
                    .data("shareError", "Bitte einen Benutzernamen eingeben");
        }

        String trimmedUsername = usernameToShare.trim();
        String currentUsername = identity.getPrincipal().getName();

        try {
            AppUser targetUser = appUserManager.findByUsername(trimmedUsername);
            if (targetUser == null) {
                return journalById
                        .data("journal", journal)
                        .data("shareError", "Benutzer '" + trimmedUsername + "' existiert nicht");
            }

            journalManager.shareJournalWithUser(journal, targetUser, currentUsername);

            return journalById
                    .data("journal", journal)
                    .data("shareSuccess", "Journal erfolgreich mit " + trimmedUsername + " geteilt");

        } catch (IllegalStateException e) {
            return journalById
                    .data("journal", journal)
                    .data("shareError", e.getMessage());

        } catch (Exception e) {
            return journalById
                    .data("journal", journal)
                    .data("shareError", "Beim Teilen ist ein Fehler aufgetreten");
        }
    }

    @Timeout(2000)
    @POST
    @Path("/{id}/remove-self")
    public Response removeSelf(@PathParam("id") Long journalId) {
        journalManager.removeSelfFromJournal(journalId);
        return Response.seeOther(URI.create("/journals/getall")).build();
    }
}

