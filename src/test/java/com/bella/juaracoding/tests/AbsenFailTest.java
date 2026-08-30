package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Set;

public class AbsenFailTest extends BaseTest {

    // ==== WEB locators untuk verifikasi error (sesuaikan dengan UI kamu) ====
    // 1) Popup "Akses kamera harus diizinkan"
    private final By kameraHarusDiizinkanTitle =
            By.xpath("//*[contains(normalize-space(),'Akses kamera harus diizinkan')]");
    // 2) Popup NotAllowedError (kadang tampil sebagai overlay text)
    private final By notAllowedErrorText =
            By.xpath("//*[contains(.,'NotAllowedError') or contains(.,'request is not allowed')]");

    // Kamera capture button (kalau permission ditolak, harusnya tidak bisa lanjut / tidak kebuka)
    private final By btnCameraCapture =
            By.xpath("//*[name()='svg' and contains(@class,'feather-camera')]/ancestor::button");

    @Test
    public void testAbsenMasuk_DenyCameraPermission_ShouldShowErrorAndNotProceedToCapture() {
        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");

        // 1. Klik Absen Masuk
        absenPage.clickAbsenMasuk();

        // 2-3. Saat permission kamera muncul -> klik Never allow / Deny
        denyPermissionsIfAny();

        // 4. Verifikasi: tampil error dan tidak lanjut ke proses capture
        //    (minimal salah satu pesan muncul)
        boolean errorShown = isAnyVisible(Duration.ofSeconds(10),
                kameraHarusDiizinkanTitle,
                notAllowedErrorText
        );

        Assert.assertTrue(
                errorShown,
                "Expected: muncul pesan error permission kamera (Akses kamera harus diizinkan / NotAllowedError)."
        );

        // Optional hard assertion: memastikan tidak lanjut ke capture
        // (kalau ternyata tombol capture masih tampil, setidaknya modal absen tidak muncul)
        // Di sini kita cek: kalau tombol capture ada, klik lalu harus tetap error (bukan masuk capture)
        if (isPresent(btnCameraCapture, Duration.ofSeconds(3))) {
            driver.findElement(btnCameraCapture).click();
            denyPermissionsIfAny(); // jaga-jaga ada prompt lagi
            Assert.assertTrue(
                    isAnyVisible(Duration.ofSeconds(5), kameraHarusDiizinkanTitle, notAllowedErrorText),
                    "Expected: setelah click capture, tetap error karena permission ditolak (tidak boleh lanjut)."
            );
        }
    }

    /**
     * Klik tombol Deny / Never allow pada dialog permission (Chrome/Android),
     * lalu balik ke WebView/Chromium context.
     */
    private void denyPermissionsIfAny() {
        String webContext = detectWebContextLocal();

        // pindah ke native untuk handle permission popup
        try { driver.context("NATIVE_APP"); } catch (Exception ignored) {}

        for (int i = 0; i < 10; i++) {
            // Chrome prompt (variasi text)
            if (clickByTextClickableAncestor("Never allow")) continue;
            if (clickByTextClickableAncestor("Don't allow")) continue;
            if (clickByTextClickableAncestor("Deny")) continue;

            // Android system prompt (variasi text)
            if (clickByTextClickableAncestor("Don’t allow")) continue; // kadang pakai apostrophe beda
            if (clickByTextClickableAncestor("Never ask again")) continue;

            // fallback resource-id yang sering ada (tergantung versi chrome/android)
            if (clickIfExistsById("com.android.permissioncontroller:id/permission_deny_button")) continue;
            if (clickIfExistsById("com.android.permissioncontroller:id/permission_deny_and_dont_ask_again_button")) continue;
            if (clickIfExistsById("com.android.chrome:id/negative_button")) continue;

            // regex fallback
            if (clickByRegexClickableAncestor("(?i)(deny|don\\'?t allow|never allow)")) continue;

            break;
        }

        // balik ke web context
        if (webContext != null) {
            try { driver.context(webContext); } catch (Exception ignored) {}
        }
    }

    // ===== helpers (mirip BaseTest, tapi lokal biar test ini self-contained) =====

    private String detectWebContextLocal() {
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
        // 1) direct click
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().text(\"" + exactText + "\")"
            )).click();
            return true;
        } catch (Exception ignored) {}

        // 2) ancestor clickable
        try {
            WebElement el = driver.findElement(AppiumBy.xpath(
                    "//*[@text=\"" + exactText + "\"]/ancestor::*[@clickable='true'][1]"
            ));
            el.click();
            return true;
        } catch (Exception ignored) {}

        return false;
    }

    private boolean clickByRegexClickableAncestor(String regex) {
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().textMatches(\"" + regex + "\")"
            )).click();
            return true;
        } catch (Exception ignored) {}

        // xpath fallback (case-insensitive contains)
        try {
            WebElement el = driver.findElement(AppiumBy.xpath(
                    "//*[contains(translate(@text,'DENYDON’TALLOWNEVER','denydon’tallownever'),'deny') " +
                            "or contains(translate(@text,'DENYDON’TALLOWNEVER','denydon’tallownever'),'allow') " +
                            "or contains(translate(@text,'DENYDON’TALLOWNEVER','denydon’tallownever'),'never')]" +
                            "/ancestor::*[@clickable='true'][1]"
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

    private boolean isPresent(By locator, Duration timeout) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, timeout)
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean isAnyVisible(Duration timeout, By... locators) {
        long end = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < end) {
            for (By by : locators) {
                try {
                    WebElement el = driver.findElement(by);
                    if (el != null && el.isDisplayed()) return true;
                } catch (Exception ignored) {}
            }
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        }
        return false;
    }
}