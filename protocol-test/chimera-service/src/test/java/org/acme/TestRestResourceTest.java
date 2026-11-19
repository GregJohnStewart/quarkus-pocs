package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import org.acme.model.TestRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;

import static io.restassured.RestAssured.given;

@QuarkusTest
class TestRestResourceTest {

    @Test
    void testTestEndpointXml() {
        given()
                .when()
                .body(
                        TestRequest.builder()
                                .label("foo")
                                .longText("barbarbarbarbarbarbarbarbarbarann")
                                .extra(List.of("what"))
                                .sub(List.of(TestRequest.builder().build()))
                                .build()
                )
                .contentType("application/xml")
                .accept("application/json")
                .post("/api/test/xml")

                .then()
                .statusCode(200)
        ;
    }
    @Test
    void testTestEndpointJson() {
        given()
                .when()
                .body(
                        TestRequest.builder()
                                .label("foo")
                                .longText("barbarbarbarbarbarbarbarbarbarann")
                                .extra(List.of("what"))
                                .sub(List.of(TestRequest.builder().build()))
                                .build()
                )
                .contentType("application/json")
                .accept("application/json")
                .post("/api/test/json")

                .then()
                .statusCode(200)
        ;
    }

}