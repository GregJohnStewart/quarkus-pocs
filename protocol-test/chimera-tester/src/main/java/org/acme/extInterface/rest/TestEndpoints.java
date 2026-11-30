package org.acme.extInterface.rest;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.acme.model.TestRunOptions;
import org.acme.model.TestRunResult;
import org.acme.service.TestRunService;
import org.acme.service.rest.ChimeraRestClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("api")
@RequestScoped
public class TestEndpoints {

    @RestClient
    ChimeraRestClient chimeraRestClient;

    @Inject
    TestRunService testRunService;

    @WithSpan
    @GET
    @Path("ping")
    public String ping(){
        return chimeraRestClient.ping();
    }

    @WithSpan
    @GET
    @Path("runTest")
    public TestRunResult runTest(@BeanParam TestRunOptions options) throws InterruptedException {
        return this.testRunService.runTest(options);
    }
}
