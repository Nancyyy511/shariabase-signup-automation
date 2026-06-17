package com.shariabase.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SignupApiTest {

    private String signupEndpoint = "/auth/signup";

    @BeforeClass
    public void setUpApi() {
        // Base URI for SHARIABASE database API.
        RestAssured.baseURI = "https://shariabase.ai:9120/api_db";
    }

    @Test
    public void tcApi001SuccessfulSignup() {
        String email = "api.user" + System.currentTimeMillis() + "@example.com";
        String plainPhoneNumber = "01012345678";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, plainPhoneNumber))
                .when()
                .post(signupEndpoint);

        // Verify that the API returns the expected created status code.
        Assert.assertEquals(response.statusCode(), 201, "Status code should be 201 for successful signup.");

        // Verify that a success message is returned.
        Assert.assertNotNull(response.jsonPath().getString("message"), "Success message should exist.");

        // Verify that user_id exists in the user object.
        Assert.assertNotNull(response.jsonPath().get("user.user_id"), "User ID should exist in the response.");
    }

    @Test
    public void tcApi002DuplicateEmailValidation() {
        String email = "duplicate.user" + System.currentTimeMillis() + "@example.com";

        // First request creates the user.
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, "01012345678"))
                .when()
                .post(signupEndpoint);

        // Second request tries to create another user with the same email.
        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, "01012345678"))
                .when()
                .post(signupEndpoint);

        // Verify that duplicate email registration is rejected.
        Assert.assertTrue(response.statusCode() >= 400, "Duplicate email should return an error status code.");

        // Verify that an error message is returned to explain the issue.
        Assert.assertTrue(response.asString().toLowerCase().contains("email")
                        || response.asString().toLowerCase().contains("exist"),
                "Duplicate email error message should be returned.");
    }

    @Test
    public void tcApi003InvalidEmailFormat() {
        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody("invalid-email", "01012345678"))
                .when()
                .post(signupEndpoint);

        // Verify that invalid email format is rejected.
        Assert.assertTrue(response.statusCode() >= 400, "Invalid email should return an error status code.");

        // Verify that the validation error mentions email.
        Assert.assertTrue(response.asString().toLowerCase().contains("email"),
                "Email validation error should be returned.");
    }

    @Test
    public void tcApi004MissingRequiredField() {
        String requestBody = createSignupBodyWithoutEmail("01012345678");

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post(signupEndpoint);

        // Verify that missing required field causes validation failure.
        Assert.assertTrue(response.statusCode() >= 400, "Missing required field should return an error status code.");

        // Verify that a clear error message is returned.
        Assert.assertTrue(response.asString().toLowerCase().contains("email")
                        || response.asString().toLowerCase().contains("required"),
                "Missing field validation message should be returned.");
    }

    @Test
    public void tcApi005VerifyPhoneNumberIsEncrypted() {
        String email = "encrypted.phone" + System.currentTimeMillis() + "@example.com";
        String plainPhoneNumber = "01098765432";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, plainPhoneNumber))
                .when()
                .post(signupEndpoint);

        String returnedPhoneNumber = response.jsonPath().getString("user.phone");

        // Verify that the phone value exists in the response.
        Assert.assertNotNull(returnedPhoneNumber, "Phone value should be returned.");

        // Verify that the returned phone is not the same plain phone number sent in the request.
        Assert.assertNotEquals(returnedPhoneNumber, plainPhoneNumber, "Phone number should not be returned in plain text.");

        // Encrypted phone values should usually be longer than the original phone number.
        Assert.assertTrue(returnedPhoneNumber.length() > plainPhoneNumber.length(),
                "Encrypted phone value should be longer than the plain phone number.");
    }

    @Test
    public void tcApi006PhoneNumberRejectsAlphabeticCharacters() {
        String email = "phone.letters" + System.currentTimeMillis() + "@example.com";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, "abcde"))
                .when()
                .post(signupEndpoint);

        // This test documents the phone validation bug found during manual testing.
        // It is expected to fail if the API still accepts alphabetic phone values.
        Assert.assertTrue(response.statusCode() >= 400,
                "API should reject phone numbers that contain alphabetic characters.");

        // Verify that the API returns a validation message for the phone number.
        Assert.assertTrue(response.asString().toLowerCase().contains("phone")
                        || response.asString().toLowerCase().contains("validation"),
                "Phone number validation error should be returned.");
    }

    @Test
    public void tcApi007PhoneNumberRejectsSpecialCharacters() {
        String email = "phone.special" + System.currentTimeMillis() + "@example.com";

        Response response = RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(createValidSignupBody(email, "@@##!!"))
                .when()
                .post(signupEndpoint);

        // This test documents the phone validation bug found during manual testing.
        // It is expected to fail if the API still accepts special characters in phone values.
        Assert.assertTrue(response.statusCode() >= 400,
                "API should reject phone numbers that contain special characters.");

        // Verify that the API returns a validation message for the phone number.
        Assert.assertTrue(response.asString().toLowerCase().contains("phone")
                        || response.asString().toLowerCase().contains("validation"),
                "Phone number validation error should be returned.");
    }

    private String createValidSignupBody(String email, String phoneNumber) {
        return "{"
                + "\"name\":\"API Test User\","
                + "\"email\":\"" + email + "\","
                + "\"phone\":\"" + phoneNumber + "\","
                + "\"job_title\":\"QA Automation Engineer\","
                + "\"typeOfUser\":\"person\","
                + "\"password\":\"Test@12345\","
                + "\"confirmPassword\":\"Test@12345\""
                + "}";
    }

    private String createSignupBodyWithoutEmail(String phoneNumber) {
        return "{"
                + "\"name\":\"API Test User\","
                + "\"phone\":\"" + phoneNumber + "\","
                + "\"job_title\":\"QA Automation Engineer\","
                + "\"typeOfUser\":\"person\","
                + "\"password\":\"Test@12345\","
                + "\"confirmPassword\":\"Test@12345\""
                + "}";
    }
}
