package com.shariabase.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SignupPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private String introUrl = "https://shariabase.ai/intro";

    // Locators are kept simple and readable for a junior-level project.
    private By nameInput = By.xpath("//input[@placeholder='Enter your full name']");
    private By phoneInput = By.xpath("//input[@placeholder='Enter your phone number']");
    private By emailInput = By.xpath("//input[@placeholder='Enter your email']");
    private By jobTitleInput = By.xpath("//input[@placeholder='Enter your job title']");
    private By passwordInput = By.xpath("//label[normalize-space()='Password']/following::input[1]");
    private By confirmPasswordInput = By.xpath("//label[normalize-space()='Confirm Password']/following::input[1]");
    private By accountTypeDropdown = By.xpath("//label[normalize-space()='Account Type']/following::*[self::select or @role='combobox' or @aria-haspopup='listbox'][1]");
    private By createAccountButton = By.xpath("//button[contains(normalize-space(),'Create Account')]");

    public SignupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openSignupPage() {
        // Open the website intro page.
        driver.get(introUrl);

        // The signup form is opened from the Sign In popup.
        if (driver.findElements(nameInput).isEmpty()) {
            By signInButton = By.xpath("//button[normalize-space()='Sign In']");
            wait.until(ExpectedConditions.elementToBeClickable(signInButton)).click();
        }

        // Click the Sign up link inside the popup.
        if (driver.findElements(nameInput).isEmpty()) {
            By signUpButton = By.xpath("//button[normalize-space()='Sign up']");
            wait.until(ExpectedConditions.elementToBeClickable(signUpButton)).click();
        }

        // Wait only for the first required field to make sure the form is ready.
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
    }

    public void enterName(String name) {
        type(nameInput, name);
    }

    public void enterPhoneNumber(String phoneNumber) {
        type(phoneInput, phoneNumber);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterJobTitle(String jobTitle) {
        type(jobTitleInput, jobTitle);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        type(confirmPasswordInput, confirmPassword);
    }

    public void selectIndividualAccountType() {
        // The screenshot shows "Individual" selected by default.
        // This method is included so the test steps are clear.
        if (!driver.findElements(accountTypeDropdown).isEmpty()) {
            driver.findElement(accountTypeDropdown).click();
            By individualOption = By.xpath("//*[normalize-space()='Individual']");
            wait.until(ExpectedConditions.elementToBeClickable(individualOption)).click();
        }
    }

    public void fillSignupForm(String name, String phoneNumber, String email, String jobTitle, String password, String confirmPassword) {
        enterName(name);
        enterPhoneNumber(phoneNumber);
        enterEmail(email);
        enterJobTitle(jobTitle);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        selectIndividualAccountType();
    }

    public void clickCreateAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(createAccountButton)).click();
    }

    public void switchPageToRtlMode() {
        // This is a simple RTL check for test examples.
        // It changes the page direction without adding any extra test framework code.
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.documentElement.setAttribute('dir', 'rtl');");
    }

    public boolean isSignupFormDisplayed() {
        return driver.findElement(nameInput).isDisplayed()
                && driver.findElement(emailInput).isDisplayed()
                && driver.findElement(phoneInput).isDisplayed()
                && driver.findElement(createAccountButton).isDisplayed();
    }

    public String getPageDirection() {
        return driver.findElement(By.tagName("html")).getAttribute("dir");
    }

    public boolean areFieldsAlignedInRtlMode() {
        WebElement nameField = driver.findElement(nameInput);
        WebElement emailField = driver.findElement(emailInput);

        // Basic check: fields should stay inside the page and keep similar left alignment.
        return nameField.getLocation().getX() >= 0
                && emailField.getLocation().getX() >= 0
                && Math.abs(nameField.getLocation().getX() - emailField.getLocation().getX()) <= 5;
    }

    public boolean isEmailValidationDisplayed() {
        return wait.until(driver -> !getValidationMessage(emailInput).isEmpty()
                || pageContains("invalid email")
                || pageContains("valid email"));
    }

    public boolean isPasswordMismatchValidationDisplayed() {
        return wait.until(driver -> pageContains("match")
                || pageContains("same password")
                || pageContains("passwords do not"));
    }

    public boolean isPhoneValidationDisplayed() {
        try {
            return wait.until(driver -> !getValidationMessage(phoneInput).isEmpty()
                    || pageContains("invalid phone")
                    || pageContains("valid phone")
                    || pageContains("phone number is invalid"));
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public boolean isAnyValidationMessageDisplayed() {
        return wait.until(driver -> !getValidationMessage(nameInput).isEmpty()
                || !getValidationMessage(emailInput).isEmpty()
                || !getValidationMessage(passwordInput).isEmpty()
                || !getValidationMessage(confirmPasswordInput).isEmpty()
                || !getValidationMessage(phoneInput).isEmpty()
                || !getValidationMessage(jobTitleInput).isEmpty()
                || pageContains("required"));
    }

    public boolean isSignupSuccessful() {
        // Keep success validation simple by checking text shown after registration.
        By successMessage = By.xpath("//*[contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'success')"
                + " or contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'registered')"
                + " or contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'account created')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).isDisplayed();
    }

    private void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    private String getValidationMessage(By locator) {
        try {
            String message = driver.findElement(locator).getAttribute("validationMessage");
            return message == null ? "" : message;
        } catch (NoSuchElementException exception) {
            return "";
        }
    }

    private boolean pageContains(String text) {
        return driver.findElement(By.tagName("body")).getText().toLowerCase().contains(text.toLowerCase());
    }
}
