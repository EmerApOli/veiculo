package Client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "dollar")
@Path("/json/last")
public interface DollarClient {

    @GET
    @Path("/USD-BRL")
    @Produces(MediaType.APPLICATION_JSON)
    String getUsdBrlRate();
}
