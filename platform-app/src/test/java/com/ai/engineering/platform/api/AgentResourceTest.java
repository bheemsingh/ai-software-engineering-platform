package com.ai.engineering.platform.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class AgentResourceTest {

    @Test
    void shouldRegisterAndRetrieveAgent() {
        String agentId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "agentKey": "solution-architect",
                          "name": "Solution Architect Agent",
                          "category": "ARCHITECTURE",
                          "description": "Creates solution architecture",
                          "version": "1.0.0",
                          "configuration": {
                            "temperature": 0.2,
                            "tools": ["repository-search"]
                          }
                        }
                        """)
                .when()
                .post("/api/v1/agents")
                .then()
                .statusCode(201)
                .body("agentKey", equalTo("solution-architect"))
                .body("category", equalTo("ARCHITECTURE"))
                .body("enabled", equalTo(true))
                .extract()
                .path("id");

        given()
                .when()
                .get("/api/v1/agents/{id}", agentId)
                .then()
                .statusCode(200)
                .body("id", equalTo(agentId))
                .body("agentKey", equalTo("solution-architect"));
    }

    @Test
    void shouldRejectDuplicateAgentKey() {
        String body = """
                {
                  "agentKey":"duplicate-agent",
                  "name":"Duplicate Agent",
                  "category":"GENERAL",
                  "version":"1.0.0",
                  "configuration":{}
                }
                """;
        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/v1/agents").then().statusCode(201);

        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/v1/agents").then().statusCode(409);
    }
}
