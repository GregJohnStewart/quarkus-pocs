package org.acme.extInterfaces.rest;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.acme.model.TestReply;
import org.acme.service.RequestCountService;

import java.math.BigInteger;

@Slf4j
@RequestScoped
@Path("/api/ping")
public class PingResource {

    @WithSpan
    @GET
    @Produces({MediaType.APPLICATION_JSON})
    public Uni<Response> pingJson() {
        return Uni.createFrom()
                .item(() -> {
                    log.info("Handling ping (json response)");
                    return Response.ok("{'pong': true}", MediaType.APPLICATION_JSON_TYPE)
                            .build();
                });
    }

    @WithSpan
    @GET
    @Produces({MediaType.TEXT_HTML})
    public Uni<Response> pingHtml() {
        return Uni.createFrom()
                .item(() -> {
                    log.info("Handling ping (html response)");
                    return Response.ok("<html><body>pong</body></html>", MediaType.TEXT_HTML_TYPE)
                            .build();
                });
    }
}
