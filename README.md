# Playwright SauceDemo UI Automation

This project automates 6 UI test scenarios on the [SauceDemo](https://www.saucedemo.com) e-commerce website using **Java**, **Playwright**, and **TestNG**.  
After test execution, an Excel report (`test-report.xlsx`) is generated with pass/fail status.

## Test Scenarios
| TC ID | Description |
|-------|-------------|
| TC_01 | Valid Login with standard_user |
| TC_02 | Invalid Login with locked_out_user |
| TC_03 | Add item to cart and verify badge count |
| TC_04 | Remove item from cart and verify badge disappears |
| TC_05 | Sort products by price (low to high) |
| TC_06 | Complete checkout flow |

## Tech Stack
- Java 11
- Playwright 1.41.0 (Chromium)
- TestNG 7.9.0
- Apache POI 5.2.5 (Excel report)
- Maven

## How to Run
1. Install Playwright browsers:
   ```bash
   mvn exec:java -e -Dexec.mainClass="com.microsoft.playwright.CLI" -Dexec.args="install chromium"
   
2.  Execute tests:
    ```bash
    mvn clean test
3.  Find the Excel report in project root: test-report.xlsx    

Report Sample
Columns: Test Case ID, Test Description, Status (PASS/FAIL), Error Message, Timestamp.



Project Structure
src/test/java/
├── com/qa/saucedemo/tests/SauceDemoTests.java
└── com/qa/saucedemo/utils/ExcelReporter.java
testng.xml
pom.xml

Author
Lahiru Chandrasiri