package com.sdet.tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import io.restassured.config.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class APITest {

    private static final Logger log = LogManager.getLogger(APITest.class);

    @BeforeClass
    public void setUp() {
    RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    RestAssured.useRelaxedHTTPSValidation();
    RestAssured.config = io.restassured.config.RestAssuredConfig.config()
        .httpClient(io.restassured.config.HttpClientConfig.httpClientConfig()
            .setParam("http.connection.timeout", 10000)
            .setParam("http.socket.timeout", 10000));
}

    @Test(description = "GET /posts returns 200", groups = {"api", "smoke"})
    public void testGetPosts() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("$", not(empty()));
    }

    @Test(description = "GET /posts/1 returns correct post", groups = {"api", "regression"})
    public void testGetPostById() {
        Response response = given()
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .extract().response();
        Assert.assertEquals(response.jsonPath().getInt("id"), 1);
    }

    @Test(description = "POST /posts creates resource", groups = {"api", "regression"})
    public void testCreatePost() {
        String body = "{\"title\": \"SDET Test\", \"body\": \"Framework test\", \"userId\": 1}";
        given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("title", equalTo("SDET Test"));
    }

    @Test(description = "GET /posts/9999 returns 404", groups = {"api", "regression"})
    public void testNotFound() {
        given()
        .when()
            .get("/posts/9999")
        .then()
            .statusCode(404);
    }
}
