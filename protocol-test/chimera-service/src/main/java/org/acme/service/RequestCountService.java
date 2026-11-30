package org.acme.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigInteger;

@ApplicationScoped
public class RequestCountService {
    private BigInteger count = BigInteger.ZERO;

    @WithSpan
    public synchronized BigInteger get(){
        this.count = this.count.add(BigInteger.ONE);
        return this.count;
    }
}
