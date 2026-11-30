package org.acme.model;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import lombok.ToString;

import java.time.Duration;

@ToString
public class TestRunOptions {

    @QueryParam("duration")
    @DefaultValue("PT10S")
    public Duration testDuration;

    @QueryParam("interface")
    public ClientInterface clientInterface;

    @QueryParam("sizeFactor")
    @DefaultValue("0")
    public long sizeFactor;
}
