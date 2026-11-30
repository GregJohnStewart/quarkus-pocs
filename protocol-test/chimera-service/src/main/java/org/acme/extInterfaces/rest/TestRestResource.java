package org.acme.extInterfaces.rest;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;
import org.acme.model.TestReply;
import org.acme.service.RequestCountService;

import java.math.BigInteger;

@Slf4j
@RequestScoped
@Path("/api/test")
public class TestRestResource {

    @Inject
    RequestCountService countService;

    @WithSpan
    @Path("json")
    @POST
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Uni<TestReply> testJson(@HeaderParam("content-type") String contentType) {
        return Uni.createFrom()
                .item(() -> {
                            BigInteger count = countService.get();
                            log.info("Handling REST/{} Request. Count: {}", contentType, count);
                            return TestReply.builder()
                                    .count(count)
                                    .build();
                        }
                );
    }
    @Path("xml")
    @POST
    @Consumes({MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON})
    public Uni<TestReply> testXml(@HeaderParam("content-type") String contentType) {
        return Uni.createFrom()
                .item(() -> {
                            BigInteger count = countService.get();
                            log.info("Handling REST/{} Request. Count: {}", contentType, count);
                            return TestReply.builder()
                                    .count(count)
                                    .build();
                        }
                );
    }
}
