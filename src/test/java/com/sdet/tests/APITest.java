package com.sdet.tests;

import com.sdet.framework.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * APITest - REST API test examples using RestAssured.
 *
 * Demonstrates:
 * - GET, POST request validation
 * - Response body / status code assertions
 * - JSON path extraction
 * - Schema validation pattern
 * - BDD-style (given/when/then) with RestAssured
 */
public class APITest {

    private static final Logger log = LogManager.getLogger(APITest.class);

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = ConfigReader.getProperty("api.base.url");
        log.info("API Base URI set to: {}", RestAssured.baseURI);
    }

    // ─── GET Tests ────────────────────────────────────────────────────────────

    @Test(description = "GET /users - should return 200 with user list",
          groups = {"api", "smoke"})
    public void testGetUsers() {
        given()
            .contentType(ContentType.JSON)
            .header("Accept", "application/json")
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", not(empty()))
            .body("[0].id", notNullValue());

        log.info("GET /users test passed");
    }

    @Test(description = "GET /users/{id} - should return correct user",
          groups = {"api", "regression"})
    public void testGetUserById() {
        int userId = 1;

        Response response = given()
            .pathParam("id", userId)
        .when()
            .get("/users/{id}")
        .then()
            .statusCode(200)
            .extract().response();

        int returnedId = response.jsonPath().getInt("id");
        String name = response.jsonPath().getString("name");

        Assert.assertEquals(returnedId, userId, "User ID mismatch");
        Assert.assertNotNull(name, "Name should not be null");

        log.info("GET /users/{} returned: {}", userId, name);
    }

    // ─── POST Tests ───────────────────────────────────────────────────────────

    @Test(description = "POST /users - should create new user and return 201",
          groups = {"api", "regression"})
    public void testCreateUser() {
        String requestBody = """
            {
              "name": "Anshit Jain",
              "email": "anshitjain25@gmail.com",
              "role": "SDET"
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/users")
        .then()
            .statusCode(201)
            .body("name", equalTo("Anshit Jain"))
            .body("id", notNullValue());

        log.info("POST /users - user creation test passed");
    }

    // ─── Auth Test ────────────────────────────────────────────────────────────

    @Test(description = "Unauthorized request should return 401",
          groups = {"api", "security"})
    public void testUnauthorizedAccess() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/secure/endpoint")
        .then()
            .statusCode(401);

        log.info("Unauthorized access returns 401 - test passed");
    }
}
