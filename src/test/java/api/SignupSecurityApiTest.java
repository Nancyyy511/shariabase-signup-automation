package com.shariabase.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SignupSecurityApiTest {

    private String signupEndpoint = "/auth/signup";

    @BeforeClass
    public void setUpApi() {
        // Base URI for SHARIABASE database API.
        RestAssured.baseURI = "https://shariabase.ai:9120/api_db";
    }

    @Test
    public void verifyXssPayloadIsRejectedInNameField() {
        String email = "xss.user" + System.currentTimeMillis() + "@example.com";
        String xssName = "<script>alert(1)</script>";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createSignupBody(xssName, email))
                .when()
                .post(signupEndpoint);

        // Purpose: API should reject script input instead of accepting it as a normal name.
        Assert.assertTrue(response.statusCode() >= 400,
                "API should reject XSS payload in the name field.");
    }

    @Test
    public void verifySqlInjectionPayloadIsRejectedInEmailField() {
        String sqlInjectionEmail = "' OR '1'='1@example.com";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createSignupBody("API Security User", sqlInjectionEmail))
                .when()
                .post(signupEndpoint);

        // Purpose: API should reject SQL injection style input in the email field.
        Assert.assertTrue(response.statusCode() >= 400,
                "API should reject SQL injection payload in the email field.");
    }

    @Test
    public void verifyExtremelyLargeInputIsHandledSafely() {
        String email = "large.input" + System.currentTimeMillis() + "@example.com";
        String veryLongName = "A".repeat(5000);

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createSignupBody(veryLongName, email))
                .when()
                .post(signupEndpoint);

        // Purpose: API should handle large input safely and should not return a server error.
        Assert.assertTrue(response.statusCode() < 500,
                "API should not return a server error for extremely large input.");
    }

    private String createSignupBody(String name, String email) {
        return "{"
                + "\"name\":\"" + name + "\","
                + "\"email\":\"" + email + "\","
                + "\"phone\":\"01012345678\","
                + "\"job_title\":\"QA Automation Engineer\","
                + "\"typeOfUser\":\"person\","
                + "\"password\":\"Test@12345\","
                + "\"confirmPassword\":\"Test@12345\""
                + "}";
    }
}
