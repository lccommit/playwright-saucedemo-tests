package com.qa.saucedemo.tests;

import com.microsoft.playwright.*;
import com.qa.saucedemo.utils.ExcelReporter;
import org.testng.annotations.*;
import static org.testng.Assert.*;

public class SauceDemoTests {
    Playwright playwright;
    Browser browser;
    Page page;
    ExcelReporter reporter;

    @BeforeSuite
    public void setupReporter() {
        reporter = ExcelReporter.getInstance("test-report.xlsx");
    }

    @BeforeClass
    public void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @BeforeMethod
    public void createPage() {
        page = browser.newPage();
    }

    @AfterMethod
    public void closePage() {
        page.close();
    }

    @AfterClass
    public void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @AfterSuite
    public void saveReport() {
        reporter.save();
    }

    @Test(priority = 1)
    public void testValidLogin() {
        String testId = "TC_01";
        String description = "Valid login with standard_user";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "standard_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            assertEquals(page.url(), "https://www.saucedemo.com/inventory.html");
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void testInvalidLogin() {
        String testId = "TC_02";
        String description = "Invalid login with locked_out_user";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "locked_out_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            String errorText = page.textContent("[data-test='error']");
            assertTrue(errorText.contains("Epic sadface"));
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void testAddToCart() {
        String testId = "TC_03";
        String description = "Add item to cart and verify badge count";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "standard_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            page.click("[data-test='add-to-cart-sauce-labs-backpack']");
            String badge = page.textContent("[data-test='shopping-cart-badge']");
            assertEquals(badge, "1");
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4)
    public void testRemoveFromCart() {
        String testId = "TC_04";
        String description = "Remove item from cart and verify badge disappears";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "standard_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            page.click("[data-test='add-to-cart-sauce-labs-backpack']");
            page.click("[data-test='remove-sauce-labs-backpack']");
            boolean badgeExists = page.locator("[data-test='shopping-cart-badge']").count() > 0;
            assertFalse(badgeExists);
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5)
    public void testSortByPriceLowToHigh() {
        String testId = "TC_05";
        String description = "Sort products by price low to high and verify first < last";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "standard_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            page.selectOption("[data-test='product-sort-container']", "lohi");
            // Wait a moment for sort to apply
            page.waitForTimeout(500);
            String firstPrice = page.locator("div.inventory_item_price").first().textContent().replace("$", "");
            String lastPrice = page.locator("div.inventory_item_price").last().textContent().replace("$", "");
            double first = Double.parseDouble(firstPrice);
            double last = Double.parseDouble(lastPrice);
            assertTrue(first < last, "Prices not sorted low to high");
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        } catch (Exception e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test(priority = 6)
    public void testCheckoutFlow() {
        String testId = "TC_06";
        String description = "Complete checkout flow with multiple items";
        try {
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "standard_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");
            page.click("[data-test='add-to-cart-sauce-labs-backpack']");
            page.click("[data-test='add-to-cart-sauce-labs-bike-light']");
            page.click("[data-test='shopping-cart-link']");
            page.click("[data-test='checkout']");
            page.fill("#first-name", "John");
            page.fill("#last-name", "Doe");
            page.fill("#postal-code", "12345");
            page.click("#continue");
            page.click("[data-test='finish']");
            String header = page.textContent("[data-test='complete-header']");
            assertEquals(header, "Thank you for your order!");
            reporter.logResult(testId, description, "PASS", "");
        } catch (AssertionError e) {
            reporter.logResult(testId, description, "FAIL", e.getMessage());
            throw e;
        }
    }
}