package com.bella.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;

import java.time.Duration;

public class AbsenPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AbsenPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }


    private final By btnAbsenMasuk = By.xpath("//button[contains(.,'Absen Masuk')]");
    private final By btnCameraCapture = By.xpath("//*[name()='svg' and contains(@class,'feather-camera')]/ancestor::button");
    private final By btnCloseCamera = By.xpath("//*[name()='svg' and contains(@class,'feather-x')]/ancestor::button");
    private final By btnCloseFallback = By.xpath("(//button)[1]");
    private final By dropdownTipeAbsen = By.id("mui-component-select-is_wfh");
    private final By optionWFO = By.xpath("//li[contains(.,'Work From Office')]");
    private final By inputNote = By.name("notes");
    private final By btnSubmitAbsen = By.xpath("//button[@type='submit' and contains(.,'Absen Masuk')]");

    private final By btnKeluar = By.xpath("//button[contains(.,'Keluar')]");
    private final By textareaNotes = By.name("notes");
    private final By btnSubmitAbsenPulang = By.xpath("//button[@type='submit' and contains(.,'Absen Pulang')]");


    public void clickAbsenMasuk() {
        wait.until(ExpectedConditions.elementToBeClickable(btnAbsenMasuk)).click();
    }

    public void clickCaptureCamera() {
        sleep(1500);
        WebElement captureBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(btnCameraCapture));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btnCameraCapture)).click();
        } catch (Exception e) {
            new Actions(driver).moveToElement(captureBtn).click().perform();
        }
    }

    public void clickCloseCamera() {
        sleep(800);
        try {
            WebElement closeBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(btnCloseCamera));
            try {
                wait.until(ExpectedConditions.elementToBeClickable(btnCloseCamera)).click();
            } catch (Exception e) {
                new Actions(driver).moveToElement(closeBtn).click().perform();
            }
        } catch (Exception ignore) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(btnCloseFallback)).click();
            } catch (Exception ex) {
                throw new RuntimeException("Close (X) button not found on camera screen");
            }
        }
    }

    public void waitModalAbsenVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(dropdownTipeAbsen));
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsen));
    }

    public void openDropdownTipeAbsen() {
        wait.until(ExpectedConditions.elementToBeClickable(dropdownTipeAbsen)).click();
    }

    public void selectWFO() {
        wait.until(ExpectedConditions.elementToBeClickable(optionWFO)).click();
    }

    public void inputNote(String note) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(inputNote));
        element.clear();
        element.sendKeys(note);
    }

    public void submitAbsen() {
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsen)).click();
    }

    public void waitBackToAbsensiPage() {
        wait.until(ExpectedConditions.elementToBeClickable(btnAbsenMasuk));
    }

    public void clickKeluar() {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(btnKeluar));

        try {
            wait.until(ExpectedConditions.elementToBeClickable(btnKeluar)).click();
        } catch (Exception e) {
            // fallback kalau ketutup overlay
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public void waitModalAbsenPulangVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(textareaNotes));
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsenPulang));
    }

    public void inputNotePulang(String note) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(textareaNotes));
        element.clear();
        element.sendKeys(note);
    }

    public void submitAbsenPulang() {
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsenPulang)).click();
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}