package com.shariabase.tests;

import com.shariabase.pages.SignupPage;
import com.shariabase.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SignupRtlTest {

    private WebDriver driver;
    private SignupPage signupPage;

    @BeforeMethod
    public void setUp() {
        // Start Chrome and open the signup form before each RTL test.
        driver = DriverFactory.createChromeDriver();
        signupPage = new SignupPage(driver);
        signupPage.openSignupPage();

        // Switch the page direction to RTL for these simple layout checks.
        signupPage.switchPageToRtlMode();
    }

    @AfterMethod
    public void tearDown() {
        // Close the browser after each test.
        DriverFactory.quitDriver(driver);
    }

    @Test
    public void verifyPageElementsRemainVisibleInRtlLayout() {
        // Purpose: make sure main signup elements are still visible in RTL layout.
        Assert.assertEquals(signupPage.getPageDirection(), "rtl", "Page direction should be RTL.");
        Assert.assertTrue(signupPage.isSignupFormDisplayed(), "Signup form elements should remain visible.");
    }

    @Test
    public void verifyFieldAlignmentInRtlMode() {
        // Purpose: make sure fields do not move outside the screen in RTL layout.
        Assert.assertTrue(signupPage.areFieldsAlignedInRtlMode(), "Signup fields should stay aligned in RTL mode.");
    }

    @Test
    public void verifyValidationMessagesDisplayCorrectlyInRtlLayout() {
        // Purpose: submit empty form in RTL layout and verify validation is still displayed.
        signupPage.clickCreateAccount();

        Assert.assertTrue(signupPage.isAnyValidationMessageDisplayed(),
                "Validation messages should be displayed in RTL layout.");
    }
}
