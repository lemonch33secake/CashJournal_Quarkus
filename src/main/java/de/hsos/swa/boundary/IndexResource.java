package de.hsos.swa.boundary;

import static java.util.Objects.requireNonNull;

import de.hsos.swa.AppUser.controller.AppUserManager;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * @author Jona Kipke
 */

@Path("/")
@Produces(MediaType.TEXT_HTML)
public class IndexResource {

    @Inject 
    Template index;

    @Inject
    SecurityIdentity identity;
    
    @Inject
    AppUserManager appUserManager;

    public IndexResource(Template index) {
        this.index = requireNonNull(index, "indexpage is required");
    }

    @GET
    public TemplateInstance home() {

        String username = identity.getPrincipal().getName();

        appUserManager.addNewUser(username);
        
        return index.data("user", identity.getPrincipal().getName());
    }
}