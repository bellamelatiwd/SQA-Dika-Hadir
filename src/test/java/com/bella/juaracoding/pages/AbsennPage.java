package com.bella.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AbsennPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By btnKeluarDashboard = By.xpath("//button[@type='button' and .//p[normalize-space()='Keluar']]");
    private final By drawerAbsenPulang = By.cssSelector("div.MuiDrawer-paperAnchorBottom");
    private final By noteTextarea = By.cssSelector("textarea[name='notes']");
    private final By btnSubmitAbsenPulang = By.xpath("//button[@type='submit' and contains(.,'Absen Pulang')]");

    public AbsennPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void clickKeluarFromDashboard() {
        wait.until(ExpectedConditions.elementToBeClickable(btnKeluarDashboard)).click();
    }

    public void waitDrawerAbsenPulangShown() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(drawerAbsenPulang));
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsenPulang));
    }

    public void setNote(String note) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(noteTextarea));
        el.clear();
        el.sendKeys(note);
    }

    public void submitAbsenPulang() {
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitAbsenPulang)).click();
    }
}