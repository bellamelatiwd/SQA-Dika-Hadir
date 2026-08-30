package com.bella.juaracoding.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class HistoryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HistoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private final By absensiMenu = By.xpath("//p[normalize-space()='Absensi']/ancestor::a[1]");
    private final By historyHeader = By.xpath("//p[starts-with(normalize-space(),'History')]");
    private final By historyCards = By.xpath("//*[contains(text(),'Masuk pukul')]");
    private final By backButton = By.xpath("//button[.//*[name()='svg']]");

    public void openHistoryPage() {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(absensiMenu));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", menu);
        menu.click();
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        wait.until(ExpectedConditions.urlContains("/activity"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(historyHeader));
    }

     public int getHistoryCount() {
        List<WebElement> items =
                wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(historyCards));
        return items.size();
    }

    public void clickBackToAbsensi() {
        List<WebElement> backButtons = driver.findElements(backButton);
        if (!backButtons.isEmpty()) {
            WebElement back = wait.until(
                    ExpectedConditions.elementToBeClickable(backButton)
            );
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block:'center'});", back);
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", back);
        } else {
            driver.navigate().back();
        }
         try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        wait.until(ExpectedConditions.urlMatches(".*/apps/absent$"));
    }
}