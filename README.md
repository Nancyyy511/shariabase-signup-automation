# SHARIABASE Signup Automation Project

This is a simple junior-friendly automation project for the SHARIABASE signup flow.

The same Maven project contains:

- UI automation using Selenium WebDriver and TestNG
- API automation using REST Assured and TestNG

## Project Structure

```text
src/test/java
+-- api
|   +-- SignupApiTest.java
+-- pages
|   +-- SignupPage.java
+-- tests
|   +-- SignupTest.java
+-- utils
    +-- DriverFactory.java
```

Packages use the `com.shariabase` naming style:

- `com.shariabase.api`
- `com.shariabase.pages`
- `com.shariabase.tests`
- `com.shariabase.utils`

## Test Coverage

UI Automation:

- Successful Signup
- Invalid Email Validation
- Password Mismatch Validation
- Empty Required Fields Validation
- Phone Number Validation
- RTL Page Elements Visibility
- RTL Field Alignment
- RTL Validation Messages

API Automation:

- Successful Signup
- Duplicate Email Validation
- Invalid Email Validation
- Missing Required Field Validation
- Phone Encryption Validation
- Phone Number Rejects Letters
- Phone Number Rejects Special Characters
- XSS Payload Validation
- SQL Injection Payload Validation
- Large Input Handling
- Basic Signup API Response Time

## UI Automation Scope

The UI tests cover the SHARIABASE signup form using Selenium WebDriver.

UI suite file:

```text
testng.xml
```

## API Automation Scope

The API tests cover the signup endpoint:

```text
POST https://shariabase.ai:9120/api_db/auth/signup
```

API suite file:

```text
api-testng.xml
```

## How To Run UI Tests

Run this command from the project root:

```bash
mvn clean test
```

The default Maven suite is `testng.xml`, so this runs the UI tests.

## How To Run API Tests

Run this command from the project root:

```bash
mvn clean test -DsuiteXmlFile=api-testng.xml
```

## Tools Used

- Java 17
- Maven
- Selenium WebDriver
- REST Assured
- TestNG
- Google Chrome
- ChromeDriver through Selenium Manager

## Notes

- The code is intentionally simple and readable for a junior QA automation assessment.
- REST Assured is used directly in the API test class.
- The phone number API tests document a validation defect and may fail until the defect is fixed.
- No advanced framework patterns, custom reporting, listeners, dependency injection, builders, factories, Docker, or CI/CD setup are used.
