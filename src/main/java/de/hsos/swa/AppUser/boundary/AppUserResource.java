package de.hsos.swa.AppUser.boundary;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.hsos.swa.AppUser.controller.AppUserManager;
import de.hsos.swa.AppUser.entity.AppUser;
import io.quarkus.oidc.AccessTokenCredential;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Jona Kipke
 */

@Path("/users")
@Produces(MediaType.TEXT_HTML)
public class AppUserResource {

    @Inject
    @Location("user/profile")
    Template profile;

    @Inject
    SecurityIdentity identity;

    @Inject
    AppUserManager users;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String KEYCLOAK_USERINFO = 
        "http://localhost:8081/realms/CashJournal/protocol/openid-connect/userinfo";
    private final String KEYCLOAK_ACCOUNT = 
        "http://localhost:8081/realms/CashJournal/account";

    @Timeout(2000)
    @Retry(maxRetries = 2, delay = 200)
    @Fallback(fallbackMethod = "profileFallback")
    @GET
    @Path("/profile")
    public TemplateInstance getProfile() throws Exception {

        AccessTokenCredential tokenCredential = identity.getCredential(AccessTokenCredential.class);
        if (tokenCredential == null) throw new NotAuthorizedException("Kein Access Token gefunden");
        String accessToken = tokenCredential.getToken();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(KEYCLOAK_USERINFO))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new WebApplicationException("Fehler beim Laden des Profils: " + response.body(),
                    response.statusCode());
        }

        Map<String, Object> userData = objectMapper.readValue(response.body(), Map.class);

        String username = (String) userData.get("preferred_username");
        String email = (String) userData.get("email");
        String firstName = (String) userData.get("given_name");
        String lastName = (String) userData.get("family_name");

        String redirectUri = "http://localhost:8082/profile";
        String accountUrl = KEYCLOAK_ACCOUNT + "?referrer=CashJournal&referrer_uri=" + redirectUri;

        return profile.data(
                "username", username,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "accountUrl", accountUrl
        );
    }

    public TemplateInstance profileFallback() {
        return profile.data(
                "username", "nicht gefunden",
                "email", "nicht gefunden",
                "firstName", "nicht gefunden",
                "lastName", "nicht gefunden",
                "accountUrl", "nicht gefunden"
        );
    }

    @Timeout(2000)
    @POST
    @Path("/profile")
    public Response redirectToKeycloak() {
        String redirectUri = "http://localhost:8082/profile";
        String accountUrl = KEYCLOAK_ACCOUNT + "?referrer=CashJournal&referrer_uri=" + redirectUri;
        return Response.seeOther(URI.create(accountUrl)).build();
    }


    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/search")
    @Produces(MediaType.APPLICATION_JSON)
    public List<String> searchUsers(@QueryParam("q") String q) {
        if (q == null || q.trim().length() < 2) {
            return List.of();
        }
        return users.searchByUsername(q.trim())
                   .stream()
                   .map(AppUser::getUsername)
                   .toList();
    }

    @Timeout(1500)
    @Retry(maxRetries = 1, delay = 150)
    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public List<String> getAllOtherUsers() {
        return users.getAllOtherUsers(identity.getPrincipal().getName())
                   .stream()
                   .map(AppUser::getUsername)
                   .sorted()
                   .limit(200)
                   .toList();
    }
}
