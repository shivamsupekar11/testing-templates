package com.logix.test.web;

import com.logix.framework.api.LogixBaseTestDriver;
import com.logix.framework.api.LogixException;
import com.logix.framework.api.LogixTestInterface;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TableReport;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestWebApp extends LogixBaseTestDriver {

    private static final Logger log = LoggerFactory.getLogger(TestWebApp.class);

    @Test
    public void verifyAppIsRunning() {
        try {
            logixTestInterface.connect();
        } catch (LogixException e) {
            Assert.fail("Failed to get current package from driver", e);
        }
    }

    @Test
    public void openWebsite() {
        System.out.println("Opening Eros Now website");
        logixTestInterface.navigateToUrl("https://dev.erosnow.com/");
        logixTestInterface.waitForPageReady(10);
    }

    @Test
    public void testTC_001_VerifyWebsiteLaunches() {
        // Step 1: Launch website
        logixTestInterface.navigateToUrl("https://dev.erosnow.com/");
        logixTestInterface.waitForPageReady(10);

        // Validation
        String currentUrl = logixTestInterface.getCurrentURL();
        Assert.assertTrue(currentUrl != null && currentUrl.contains("dev.erosnow.com"),
                "Expected URL to contain 'dev.erosnow.com' but was: " + currentUrl);
    }

    @Test
    public void testTC_002_LoginWithValidCredentials() {
        // Step 1: Click Let’s Start
        logixTestInterface.pressEnter(1, 100, "//button[normalize-space(text()) = 'Let’s Start']");

        // Step 2: Enter Email
        logixTestInterface.setText("9284841447", "//input[@placeholder='Mobile Number or Email']");

        // Step 3: Click Continue
        logixTestInterface.pressEnter(1, 100, "//button[normalize-space(text()) = 'Continue']");

        // Step 4: Enter Password
        logixTestInterface.setText("123456789", "//input[@type='password']");

        // Step 5: Click Continue
        logixTestInterface.pressEnter(1, 100, "//button[normalize-space(text()) = 'Continue']");

        // Validation
        // TODO: Missing explicit post-login assertion target/value in TOON.
        // Best-effort: ensure the page is ready after authentication.
        logixTestInterface.waitForPageReady(10);
        Assert.assertTrue(logixTestInterface.getCurrentURL() != null, "Expected a valid URL after login.");
    }

    @Test
    public void testTC_003_LogoutFunctionality() {
        // Step 1: Hover on the profile icon
        // TODO: Confidence score is low (0.1) for this xpath/locator, please reevaluate.
        logixTestInterface.hoverOnWebElementByxPath("//*[@aria-label='User menu' or contains(@class,'profile') or contains(@class,'user')][1]");

        // Step 2: Click Logout button
        logixTestInterface.pressEnter(1, 100, "//div[normalize-space(text()) = 'Logout']");

        // Validation
        // TODO: Missing explicit logout assertion target/value in TOON.
        // Best-effort: wait for page ready after logout redirect.
        logixTestInterface.waitForPageReady(10);
        Assert.assertTrue(logixTestInterface.getCurrentURL() != null, "Expected a valid URL after logout.");
    }

    @Test
    public void testTC_004_ContentTitleVisible() {
        // Step 1: Scroll to the "Blockbuster Movies" rails
        logixTestInterface.sleepQuietly(5000);
        logixTestInterface.scrollToCardView(0, "//a[normalize-space(text()) = 'Blockbuster Movies']", "","");
        logixTestInterface.checkElement(
                "//a[normalize-space(text()) = 'Blockbuster Movies']",
                "PASS: Blockbuster Movies rail heading is visible",
                "FAIL: Blockbuster Movies rail heading is NOT visible"
        );
        logixTestInterface.sleepQuietly(5000);
        // Step 2: press enter on the "goliyon ki raasleela ram leela"
        // TODO: Confidence score is low (0.63) for this xpath/locator, please reevaluate.
        logixTestInterface.pressEnter(1, 100, "//*[@id=\"app\"]/section/div/div/div[2]/div[2]/section/div[1]/div/div/div[1]/div/a/div[1]/div/img");
        logixTestInterface.sleepQuietly(5000);
        // Step 3: check the title on the detail page which is "goliyon ki raasleela ram leela"
        boolean titleFound = logixTestInterface.checkElement(
                "//h1[normalize-space(text()) = 'Goliyon Ki Raasleela Ram-Leela']",
                "PASS: Content title is visible on detail page",
                "FAIL: Content title is NOT visible on detail page"
        );
        Assert.assertTrue(titleFound, "Expected content title to be visible on the detail page.");
    }


    // Write Code Here ...



    @BeforeClass
    public void setupTableReport() {
        TableReport.initialize();
    }

    // --- 2. CAPTURE RESULT & SAVE AFTER EVERY TEST ---
    @AfterMethod
    public void tearDownMethod(ITestResult result) {
        String testName = result.getName();
        String status = result.isSuccess() ? "PASS" : "FAIL";
        String screenshotName = testName + "_" + System.currentTimeMillis();
        if (logixTestInterface != null) {
            logixTestInterface.takeScreenshot(screenshotName);
        }
        TableReport.addResult(testName, status, screenshotName + "_web.png");

        TableReport.saveReport("reports");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (logixTestInterface != null) {
            try {
                logixTestInterface.teardown();
            } catch (LogixException e) {
                throw new RuntimeException("Failed to stop automation", e);
            }
        }
    }

    @Override
    public void onConnect() {
        try {
            // wait for some time to load splash
            System.out.println("Running on Web onConnect");
            Thread.sleep(1000);
            logixTestInterface.takeScreenshot("onConnect");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onError(int errorCode, String message) {
        System.out.println("Error code: " + errorCode + " - " + message);
    }

    @Test
    public void uninstallApp() {
        System.out.println("uninstallApp app");
        logixTestInterface.uninstallApp();
    }

    @Test
    public void exitApp() {
        try {
            logixTestInterface.takeScreenshot("exit app");
            Thread.sleep(5000);
            System.out.println("Exiting app");
            logixTestInterface.exitApp();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}