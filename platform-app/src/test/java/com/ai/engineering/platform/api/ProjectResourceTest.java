package com.ai.engineering.platform.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class ProjectResourceTest {

    @Test
    void shouldCreateAndRetrieveProject() {
        String projectId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "projectKey": "QADEMO",
                          "name": "QA Demo Project",
                          "description": "Project used by API integration tests"
                        }
                        """)
                .when()
                .post("/api/v1/projects")
                .then()
                .statusCode(201)
                .body("projectKey", equalTo("QADEMO"))
                .body("name", equalTo("QA Demo Project"))
                .extract()
                .path("id");

        given()
                .when()
                .get("/api/v1/projects/{id}", projectId)
                .then()
                .statusCode(200)
                .body("id", equalTo(projectId))
                .body("projectKey", equalTo("QADEMO"));
    }

    @Test
    void shouldRejectDuplicateProjectKey() {
        String body = """
                {"projectKey":"DUPKEY","name":"Duplicate test","description":"first"}
                """;
        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/v1/projects")
                .then().statusCode(201);

        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/v1/projects")
                .then().statusCode(409)
                .body("code", equalTo("RESOURCE_CONFLICT"));
    }

    @Test
    void shouldValidateProjectKey() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"projectKey":"1-invalid","name":"Invalid project"}
                        """)
                .when()
                .post("/api/v1/projects")
                .then()
                .statusCode(400);
    }
}
