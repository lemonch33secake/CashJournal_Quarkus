package de.hsos.swa.Journals.boundary.rest;

import java.util.Collection;
import java.util.stream.Collectors;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.common.util.RestMediaType;

import de.hsos.swa.Journals.boundary.dto.JournalDTO;
import de.hsos.swa.Journals.boundary.dto.JournalIdDTO;
import de.hsos.swa.Journals.controller.JournalManager;
import de.hsos.swa.Journals.entity.Journal;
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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;

/**
 * @author Zülal Bilgin
 */

@Path("api/journals")
@RequestScoped
@Transactional
@Produces({RestMediaType.APPLICATION_HAL_JSON })
@Consumes({RestMediaType.APPLICATION_HAL_JSON })
public class JournalResource {

    @Inject
    JournalManager manager;

    @GET
    @RestLink(rel = "list_Journal")
    @InjectRestLinks(RestLinkType.TYPE)
    public RestResponse<Collection<JournalIdDTO>> getAll(){

         Collection<Journal> journals = manager.getAll();
         
         return RestResponse.ok(journals.stream().map(JournalIdDTO::from).collect(Collectors.toList()));
       
    }

    @GET
    @Path("/{id}")
    @RestLink(rel = "self_Journal")
    @InjectRestLinks(RestLinkType.INSTANCE)
    public RestResponse<JournalIdDTO> getById(@PathParam("id") Long id){
            Journal journal = manager.getById(id);
            if(journal == null){
               throw new NotFoundException("Journal nicht gefunden");
            }
            return RestResponse.ok(JournalIdDTO.from(journal));
    }
    
    @POST
    @RestLink(rel = "create_Journal")
    @InjectRestLinks(RestLinkType.TYPE)
    public RestResponse<JournalIdDTO> create(JournalDTO newJournal){
            if(newJournal == null
                || newJournal.name() == null
                || newJournal.start_date() == null
                || newJournal.end_date() == null
            ){
                throw new BadRequestException();
            }
            Journal journal = new Journal();
            journal.setName(newJournal.name());
            journal.setStart(newJournal.start_date());
            journal.setEnd(newJournal.end_date());

            manager.create(journal);

            return RestResponse.ResponseBuilder.create(RestResponse.Status.CREATED, JournalIdDTO.from(journal)).build();
    }

    @DELETE
    @Path("/{id}")
    public RestResponse<Void> delete(@PathParam("id") Long id){
            Journal journal = manager.getById(id);
            if(journal == null){
                throw new NotFoundException("Journal nicht gefunden");
            }

            manager.removeById(id);
            return RestResponse.noContent();
    }
}
