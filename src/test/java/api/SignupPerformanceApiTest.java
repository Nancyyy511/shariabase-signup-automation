package com.shariabase.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SignupPerformanceApiTest {

    private String signupEndpoint = "/auth/signup";

    @BeforeClass
    public void setUpApi() {
        // Base URI for SHARIABASE database API.
        RestAssured.baseURI = "https://shariabase.ai:9120/api_db";
    }

    @Test
    public void verifySignupApiResponseTimeIsBelowFiveSeconds() {
        String email = "performance.user" + System.currentTimeMillis() + "@example.com";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email))
                .when()
                .post(signupEndpoint);

        // Purpose: basic performance check for a single signup API request.
        Assert.assertTrue(response.time() < 5000, "Signup API response time should be below 5 seconds.");

        // Simple status check to make sure the request itself worked.
        Assert.assertEquals(response.statusCode(), 201, "Signup API should return status code 201.");
    }

    private String createValidSignupBody(String email) {
        return "{"
                + "\"name\":\"Performance Test User\","
                + "\"email\":\"" + email + "\","
                + "\"phone\":\"01012345678\","
                + "\"job_title\":\"QA Automation Engineer\","
                + "\"typeOfUser\":\"person\","
                + "\"password\":\"Test@12345\","
                + "\"confirmPassword\":\"Test@12345\""
                + "}";
    }
}
