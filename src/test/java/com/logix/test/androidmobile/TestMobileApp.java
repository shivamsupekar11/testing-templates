/*
 *   Copyright (c) 2025 Logituit. All rights reserved.
 *
 *   This source code and its contents are the confidential property of
 *   Logituit. Unauthorized copying, modification, distribution,
 *   or use of this file, via any medium, is strictly prohibited.
 *
 *  This software is provided solely for the use of Logituit
 *  and its authorized clients, in accordance with the applicable license
 *  or agreement under which it was distributed.
 *
 */

package com.logix.test.androidmobile;

import com.logix.framework.api.LogixBaseTestDriver;
import com.logix.framework.api.LogixException;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

public class TestMobileApp extends LogixBaseTestDriver {

    @Test
    public void installApp() {
        System.out.println("Installing app");
        logixTestInterface.installApp();
    }

    @Test
    public void verifyAppIsRunning() {
        try {
            logixTestInterface.connect();
        } catch (LogixException e) {
            Assert.fail("Failed to get current package from driver", e);
        }
    }

    @Override
    public void onConnect() {
        Assert.assertNotNull(logixTestInterface, "Driver should be initialized by lifecycle");
        if (logixTestInterface.getSessionId() == null) {
            Assert.fail("Session not established - sessionId is null");
        }
        if (logixTestInterface.isDriverInitialized()) {
            String currentPackage = logixTestInterface.getCurrentPackage();
            System.out.println("Current package: " + currentPackage);
            Assert.assertTrue(currentPackage != null && !currentPackage.isEmpty(), "App should be in foreground");
        } else {
            Assert.fail("Driver is not AndroidDriver - it's: " + logixTestInterface.getClass().getName());
        }

        try {
            //wait for some time to load splash
            Thread.sleep(8000);
            logixTestInterface.takeScreenshot("onConnect");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onError(int errorCode, String message) {
        System.out.println("Error code: " + errorCode + " - " + message);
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

    @Test
    public void doMenuNavigation() {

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
