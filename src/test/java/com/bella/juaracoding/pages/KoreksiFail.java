package com.bella.juaracoding.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class KoreksiFail {

    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private String webContextCached;

    // menu & modal
    private final By koreksiMenu = By.xpath("//*[normalize-space()='Koreksi Absen']");
    private final By halamanTitle = By.xpath("//*[contains(text(),'Halaman Koreksi') or contains(text(),'List Koreksi')]");
    private final By ajukanKoreksiBtn = By.xpath("//button[contains(.,'Ajukan Koreksi')]");
    private final By modalTitle = By.xpath("//*[contains(.,'Ajukan Koreksi Absen')]");
    private final By ajukanBtn = By.xpath("//button[normalize-space()='Ajukan']");
    private final By validationMsg = By.xpath(
            "//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'salah satu harus diisi')]" +
                    " | //*[@role='alert' and contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'harus diisi')]" +
                    " | //div[contains(@class,'MuiSnackbar') or contains(@class,'MuiAlert')]//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'harus diisi')]"
    );

    public KoreksiFail(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void openMenu() {
        ensureWebContext();
        wait.until(ExpectedConditions.elementToBeClickable(koreksiMenu)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(halamanTitle));
    }

    public void openModalAjukanKoreksi() {
        ensureWebContext();
        wait.until(ExpectedConditions.elementToBeClickable(ajukanKoreksiBtn)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));
        closeDialogIfOpenSoft();
    }

    public void clickAjukanWithoutFilling() {
        ensureWebContext();
        closeDialogIfOpenSoft();

        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(ajukanBtn));
        jsScrollIntoView(btn);
        safeClick(btn);
    }

    public String waitAndGetValidationMessage() {
        ensureWebContext();
        WebElement el = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(validationMsg));
        return el.getText();
    }

    public boolean isModalStillOpen() {
        ensureWebContext();
        return !driver.findElements(modalTitle).isEmpty();
    }

    public boolean isStillOnCorrectionPage() {
        ensureWebContext();
        return driver.getCurrentUrl() != null && driver.getCurrentUrl().contains("/correction");
    }

    // helpers
    private void ensureWebContext() {
        try {
            if (webContextCached == null) {
                for (String c : driver.getContextHandles()) {
                    String lc = c.toLowerCase();
                    if (lc.contains("chromium") || lc.contains("webview")) {
                        webContextCached = c;
                        break;
                    }
                }
            }
            if (webContextCached != null && !driver.getContext().equals(webContextCached)) {
                driver.context(webContextCached);
            }
        } catch (Exception ignored) {}
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void jsScrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    private void closeDialogIfOpenSoft() {
        try {
            if (!driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty()) {
                var oks = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='OK' or normalize-space()='Ok' or normalize-space()='Set' or normalize-space()='Done']"));
                if (!oks.isEmpty()) safeClick(oks.get(0));
                Thread.sleep(200);
                if (!driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty()) {
                    driver.navigate().back();
                }
            }
        } catch (Exception ignored) {}
    }
}