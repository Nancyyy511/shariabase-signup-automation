package com.shariabase.tests;

import com.shariabase.pages.SignupPage;
import com.shariabase.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SignupTest {

    private WebDriver driver;
    private SignupPage signupPage;

    @BeforeMethod
    public void setUp() {
        // Start Chrome browser before each test.
        driver = DriverFactory.createChromeDriver();

        // Create the page object and open the signup form.
        signupPage = new SignupPage(driver);
        signupPage.openSignupPage();
    }

    @AfterMethod
    public void tearDown() {
        // Close the browser after each test.
        DriverFactory.quitDriver(driver);
    }

    @Test
    public void successfulSignupUsingValidData() {
        String uniqueEmail = "qa.user" + System.currentTimeMillis() + "@example.com";

        signupPage.fillSignupForm(
                "QA Test User",
                "01012345678",
                uniqueEmail,
                "QA Automation Engineer",
                "Test@12345",
                "Test@12345"
        );

        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isSignupSuccessful(), "Signup should be successful with valid data.");
    }

    @Test
    public void invalidEmailValidationShouldBeDisplayed() {
        signupPage.fillSignupForm(
                "QA Test User",
                "01012345678",
                "invalid-email",
                "QA Automation Engineer",
                "Test@12345",
                "Test@12345"
        );

        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isEmailValidationDisplayed(), "Email validation message should be displayed.");
    }

    @Test
    public void passwordMismatchValidationShouldBeDisplayed() {
        signupPage.fillSignupForm(
                "QA Test User",
                "01012345678",
                "qa.user@example.com",
                "QA Automation Engineer",
                "Test@12345",
                "Different@12345"
        );

        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isPasswordMismatchValidationDisplayed(), "Password mismatch validation message should be displayed.");
    }

    @Test
    public void emptyRequiredFieldsValidationShouldBeDisplayed() {
        // Submit the form without filling any fields.
        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isAnyValidationMessageDisplayed(), "Required fields validation message should be displayed.");
    }

    @Test
    public void phoneNumberShouldNotAcceptLetters() {
        signupPage.fillSignupForm(
                "QA Test User",
                "abcde",
                "qa.phone@example.com",
                "QA Automation Engineer",
                "Test@12345",
                "Test@12345"
        );

        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isPhoneValidationDisplayed(), "Phone number validation message should be displayed.");
    }
}
