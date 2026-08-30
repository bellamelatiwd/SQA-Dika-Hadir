package com.bella.juaracoding;

import com.bella.juaracoding.pages.AbsenPage;
import com.bella.juaracoding.pages.HistoryPage;
import com.bella.juaracoding.pages.KoreksiAbsenPage;
import com.bella.juaracoding.pages.LoginPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.URL;
import java.time.Duration;
import java.util.Set;

public class BaseTest {

    protected AndroidDriver driver;

    protected LoginPage loginPage;
    protected AbsenPage absenPage;
    protected HistoryPage historyPage;
    protected KoreksiAbsenPage koreksiPage;

    protected WebDriverWait wait;

    @BeforeMethod
    public void setUp() throws Exception {

        String udid = "emulator-5554";

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setDeviceName("Android")
                .setUdid(udid)
                .withBrowserName("Chrome")
                .setNewCommandTimeout(Duration.ofSeconds(180))
                .amend("chromedriverAutodownload", true)
                .amend("ensureWebviewsHavePages", true);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723/"), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        driver.get("https://magang.dikahadir.com/absen/login");
        waitForPageReady();

        loginPage = new LoginPage(driver);
        absenPage = new AbsenPage(driver);
        historyPage = new HistoryPage(driver);
        koreksiPage = new KoreksiAbsenPage(driver);
    }

    protected void waitForPageReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState"))
            );
        } catch (Exception ignored) {}
    }


    protected void autoAcceptPermissions() {
        String webContext = detectWebContext();

        // ke native untuk klik dialog permission
        try { driver.context("NATIVE_APP"); } catch (Exception ignored) {}

        for (int i = 0; i < 10; i++) {

            // Chrome website prompt
            if (clickByTextClickableAncestor("Allow while visiting the site")) continue;
            if (clickByTextClickableAncestor("Allow this time")) continue;

            // Android system prompt
            if (clickByTextClickableAncestor("While using the app")) continue;
            if (clickByTextClickableAncestor("Only this time")) continue;

            // fallback resource-id Chrome yang kadang dipakai
            if (clickIfExistsById("com.android.chrome:id/positive_button")) continue;
            if (clickIfExistsById("com.android.chrome:id/primary_button")) continue;

            // generic allow
            if (clickByRegexClickableAncestor("(?i)allow")) continue;

            break;
        }

        // balik ke web context
        if (webContext != null) {
            try { driver.context(webContext); } catch (Exception ignored) {}
        }
    }

    private String detectWebContext() {
        try {
            Set<String> contexts = driver.getContextHandles();
            for (String c : contexts) {
                String lc = c.toLowerCase();
                if (lc.contains("chromium") || lc.contains("webview")) return c;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private boolean clickByTextClickableAncestor(String exactText) {
        // 1) direct (kalau clickable)
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().text(\"" + exactText + "\")"
            )).click();
            return true;
        } catch (Exception ignored) {}

        // 2) klik ancestor clickable (paling ampuh untuk dialog Chrome)
        try {
            WebElement el = driver.findElement(AppiumBy.xpath(
                    "//*[@text=\"" + exactText + "\"]/ancestor::*[@clickable='true'][1]"
            ));
            el.click();
            return true;
        } catch (Exception ignored) {}

        // 3) textContains + ancestor clickable (jaga-jaga kalau text beda sedikit)
        try {
            WebElement el = driver.findElement(AppiumBy.xpath(
                    "//*[contains(@text,'" + exactText.substring(0, Math.min(10, exactText.length())) + "')]/ancestor::*[@clickable='true'][1]"
            ));
            el.click();
            return true;
        } catch (Exception ignored) {}

        return false;
    }

    private boolean clickByRegexClickableAncestor(String regex) {
        // UiSelector regex
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().textMatches(\"" + regex + "\")"
            )).click();
            return true;
        } catch (Exception ignored) {}

        // XPath fallback (tanpa matches(), biar kompatibel)
        try {
            WebElement el = driver.findElement(AppiumBy.xpath(
                    "//*[contains(translate(@text,'ALLOW','allow'),'allow')]/ancestor::*[@clickable='true'][1]"
            ));
            el.click();
            return true;
        } catch (Exception ignored) {}

        return false;
    }

    private boolean clickIfExistsById(String id) {
        try {
            driver.findElement(AppiumBy.id(id)).click();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}