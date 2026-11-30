package org.acme.extInterface.ui;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@RequestScoped
@Path("/")
public class UiEndpoint {

    @Inject
    Template index;

    @GET
    public TemplateInstance getIndex(){
        return index.instance();
    }

}
