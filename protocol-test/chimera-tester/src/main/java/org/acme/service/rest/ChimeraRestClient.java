package org.acme.service.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.acme.model.TestReply;
import org.acme.model.TestRequest;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/api")
@RegisterRestClient(configKey = "chimera")
public interface ChimeraRestClient {

    @GET
    @Path("ping")
    @Produces(MediaType.APPLICATION_JSON)
    String ping();

    @POST
    @Path("test/xml")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_JSON)
    TestReply testXml(TestRequest request);

    @POST
    @Path("test/json")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    TestReply testJson(TestRequest request);
}
