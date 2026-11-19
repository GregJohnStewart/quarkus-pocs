package org.acme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import io.quarkus.grpc.GrpcClient;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.extInterfaces.grpc.protoService.TestGrpc;
import org.acme.extInterfaces.grpc.protoService.TestReply;
import org.acme.extInterfaces.grpc.protoService.TestRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@QuarkusTest
class TestGrpcServiceTest {

    @GrpcClient
    TestGrpc helloGrpc;

    @Test
    void testHello() {
        TestReply reply = helloGrpc
                .testGrpc(
                        TestRequest.newBuilder()
                                .setLabel("foo")
                                .setLongText("barbarbarbarbarbarbarbarbarbarann")
                                .addExtra("okay fine")
                                .addSub(TestRequest.newBuilder().build())
                                .build()
                ).await().atMost(Duration.ofSeconds(5));
        assertTrue(reply.getCount() > 0);
    }

}
