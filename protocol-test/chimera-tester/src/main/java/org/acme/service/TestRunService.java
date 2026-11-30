package org.acme.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.quarkus.grpc.GrpcClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.acme.model.TestReply;
import org.acme.model.TestRequest;
import org.acme.model.TestRunOptions;
import org.acme.model.TestRunResult;
import org.acme.extInterfaces.grpc.protoService.TestGrpc;
import org.acme.service.rest.ChimeraRestClient;
import org.apache.commons.lang3.time.StopWatch;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@ApplicationScoped
public class TestRunService {

    @GrpcClient("TestGrpc")
    TestGrpc grpcClient;

    @RestClient
    ChimeraRestClient chimeraRestClient;

    @Inject
    ObjectMapper objectMapper;

    private String getLongText() {
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            output.append(UUID.randomUUID().toString());
        }

        return output.toString();
    }

    private TestRequest getTestRequest(long sizeFactor) {
        return TestRequest.builder()
                .extra(new ArrayList<>() {{
                    for (int i = 0; i < sizeFactor; i++) {
                        add(UUID.randomUUID().toString());
                    }
                }})
                .label("Test Request i=" + sizeFactor)
                .longText(getLongText())
                .sub(new ArrayList<>() {{
                    long cur = (long) Math.floor((double)sizeFactor / 2.0);
                    for (int i = 0; i < sizeFactor; i++) {
                        add(getTestRequest(cur));
                    }
                }})
                .build();
    }

    private org.acme.extInterfaces.grpc.protoService.TestRequest getGrpcTestRequest(long sizeFactor) {
        org.acme.extInterfaces.grpc.protoService.TestRequest.Builder output = org.acme.extInterfaces.grpc.protoService.TestRequest.newBuilder();

        output.setLabel("Test Request i=" + sizeFactor);

        for (int i = 0; i < sizeFactor; i++) {
            output.addExtra(UUID.randomUUID().toString());
        }

        output.setLongText(getLongText());

        long cur = (long) Math.floor((double)sizeFactor / 2.0);
        for (int i = 0; i < sizeFactor; i++) {
            output.addSub(getGrpcTestRequest(cur));
        }

        return output.build();
    }

    public synchronized TestRunResult runTest(TestRunOptions options) {
        log.info("Running throughput test with options: {}", options);
        TestRunResult.TestRunResultBuilder outputBuilder = TestRunResult.builder()
                .clientInterface(options.clientInterface)
                .duration(options.testDuration)
                .sizeFactor(options.sizeFactor);

        SpanContext spanContext = Span.current().getSpanContext();
        if (spanContext.isValid()) {
            outputBuilder.traceId(spanContext.getTraceId());
        }

        {
            try {
                outputBuilder.objJsonSerializedSize(
                        this.objectMapper.writeValueAsString(this.getTestRequest(options.sizeFactor)).length()
                );
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }

        List<Long> callDurations = new ArrayList<>();
        Instant start = Instant.now();
        Object request = switch (options.clientInterface) {
            case REST_XML, REST_JSON -> this.getTestRequest(options.sizeFactor);
            case GRPC -> this.getGrpcTestRequest(options.sizeFactor);
        };

        do {
            StopWatch currentTime = StopWatch.createStarted();

            switch (options.clientInterface) {
                case REST_XML -> {
                    TestReply reply = this.chimeraRestClient.testXml((TestRequest) request);
                }
                case REST_JSON -> {
                    TestReply reply = this.chimeraRestClient.testJson((TestRequest) request);
                }
                case GRPC -> {
                    org.acme.extInterfaces.grpc.protoService.TestReply reply = grpcClient.testGrpc((org.acme.extInterfaces.grpc.protoService.TestRequest) request)
                            .await().indefinitely();
                }
            }

            currentTime.stop();
            callDurations.add(currentTime.getNanoTime());
        } while (Duration.between(start, Instant.now()).compareTo(options.testDuration) < 0);

        log.info("DONE Running throughput test iterations. Doing math with {} results.", callDurations.size());

        outputBuilder.numRequests(callDurations.size());
        outputBuilder.averageCallTime(
                callDurations.stream()
                        .mapToLong(Long::longValue)
                        .average()
                        .stream()
                        .mapToObj(avg -> Duration.ofNanos((long) avg))
                        .findFirst()
                        .orElse(Duration.ZERO)
        );
        outputBuilder.minCallTime(
                callDurations.stream()
                        .mapToLong(Long::longValue)
                        .min()
                        .stream()
                        .mapToObj(Duration::ofNanos)
                        .findFirst()
                        .orElse(Duration.ZERO)
        );
        outputBuilder.maxCallTime(
                callDurations.stream()
                        .mapToLong(Long::longValue)
                        .max()
                        .stream()
                        .mapToObj(Duration::ofNanos)
                        .findFirst()
                        .orElse(Duration.ZERO)
        );

        TestRunResult output = outputBuilder.build();
        log.info("DONE doing math. Output: {}", output);

        return output;
    }
}
