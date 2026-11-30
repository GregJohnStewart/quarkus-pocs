package org.acme.extInterfaces.grpc;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.grpc.GrpcService;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.acme.extInterfaces.grpc.protoService.TestGrpc;
import org.acme.extInterfaces.grpc.protoService.TestReply;
import org.acme.extInterfaces.grpc.protoService.TestRequest;
import org.acme.service.RequestCountService;

@Slf4j
@GrpcService
public class TestGrpcService implements TestGrpc {

    @Inject
    RequestCountService countService;

    @WithSpan
    @Override
    public Uni<TestReply> testGrpc(TestRequest request) {
        return Uni.createFrom()
                .item(() -> {
                            long count = countService.get().longValue();
                            log.info("Handling GRPC Request. Count: {}", count);
                            return TestReply.newBuilder()
                                    .setCount(count)
                                    .build();
                        }
                );
    }

}
