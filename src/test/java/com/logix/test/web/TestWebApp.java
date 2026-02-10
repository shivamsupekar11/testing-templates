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