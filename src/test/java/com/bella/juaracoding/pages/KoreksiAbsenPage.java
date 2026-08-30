package com.bella.juaracoding.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class KoreksiAbsenPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private String webContextCached;

    private final By koreksiMenu = By.xpath("//*[normalize-space()='Koreksi Absen']");
    private final By halamanTitle = By.xpath("//*[contains(text(),'Halaman Koreksi') or contains(text(),'List Koreksi')]");
    private final By ajukanKoreksiBtn = By.xpath("//button[contains(.,'Ajukan Koreksi')]");
    private final By modalTitle = By.xpath("//*[contains(.,'Ajukan Koreksi Absen')]");

    // scope ke modal Ajukan Koreksi Absen
    private final By modalContainer = By.xpath("//*[contains(normalize-space(),'Ajukan Koreksi Absen')]" + "/ancestor::*[contains(@class,'MuiDialog-root') or contains(@class,'MuiModal-root') or @role='presentation'][1]");
    private final By jamMasukInput = By.xpath("//*[contains(normalize-space(),'Ajukan Koreksi Absen')]" + "/ancestor::*[contains(@class,'MuiDialog-root') or contains(@class,'MuiModal-root') or @role='presentation'][1]" + "//*[contains(normalize-space(),'Jam') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'masuk')]" + "/following::input[1]");

    private final By jamKeluarInput = By.xpath("//*[contains(normalize-space(),'Ajukan Koreksi Absen')]" + "/ancestor::*[contains(@class,'MuiDialog-root') or contains(@class,'MuiModal-root') or @role='presentation'][1]" + "//*[contains(normalize-space(),'Jam') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'keluar')]" + "/following::input[1]");

    private final By pickerDialog = By.xpath("//div[@role='dialog']");

    private final By dateHeaderLabel = By.xpath("//div[@role='dialog']//*[contains(@class,'MuiPickersCalendarHeader-label') or contains(@class,'MuiPickersToolbarText')][1]");
    private final By nextMonthBtn = By.xpath("//div[@role='dialog']//button[contains(@aria-label,'Next month') or contains(@title,'Next month')][1]");
    private final By prevMonthBtn = By.xpath("//div[@role='dialog']//button[contains(@aria-label,'Previous month') or contains(@title,'Previous month')][1]");
    private final By switchToYearViewBtn = By.xpath("//div[@role='dialog']//button[contains(@aria-label,'year') or contains(@aria-label,'Year')][1]");

    private By yearOption(int year) {
        return By.xpath("//div[@role='dialog']//*[self::button or @role='radio' or @role='option'][normalize-space()='" + year + "']");
    }

    private By dayButton(int day) {
        return By.xpath("//div[@role='dialog']//button[not(@disabled) and normalize-space()='" + day + "']");
    }

    private By hourOption(int hour) {
        String h = String.format("%02d", hour);
        return By.xpath("//div[@role='dialog']//button[normalize-space()='" + h + "' or normalize-space()='" + hour + "']");
    }

    private By minuteOption(int minute) {
        String m = String.format("%02d", minute);
        return By.xpath("//div[@role='dialog']//button[normalize-space()='" + m + "' or normalize-space()='" + minute + "']");
    }

    private final By resetBtn = By.xpath("//button[normalize-space()='Reset']");
    private final By okBtn = By.xpath("//div[@role='dialog']//button[normalize-space()='OK' or normalize-space()='Ok' or normalize-space()='Set' or normalize-space()='Done' or normalize-space()='Simpan' or normalize-space()='Pilih']");
    private final By cancelBtn = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or normalize-space()='Batal']");

    private final By tipeAbsenCombobox = By.xpath("//div[@role='combobox' and @aria-haspopup='listbox']");
    private final By listbox = By.xpath("//ul[@role='listbox']");
    private final By listboxOptions = By.xpath("//ul[@role='listbox']//li[@role='option']");

    private final By ajukanBtn = By.xpath("//button[normalize-space()='Ajukan']");
    private final By kembaliBtn = By.xpath("//button[.//p[normalize-space()='Kembali'] or normalize-space()='Kembali']");
    private final DateTimeFormatter inputDtf = DateTimeFormatter.ofPattern("dd MM yyyy, HH:mm");

    public KoreksiAbsenPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    // FLOW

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

        wait.until(ExpectedConditions.presenceOfElementLocated(modalContainer));
        wait.until(ExpectedConditions.presenceOfElementLocated(jamMasukInput));

        sleepSilently(300);
    }
    public void setJamMasuk(String value) {
        setDateTimeFieldByPicker(jamMasukInput, value);
    }

    public void setJamKeluar(String value) {
        setDateTimeFieldByPicker(jamKeluarInput, value);
    }

    private void setDateTimeFieldByPicker(By inputLocator, String value) {

        ensureWebContext();

        LocalDateTime dt = LocalDateTime.parse(value, inputDtf);

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(inputLocator));

        jsScrollIntoView(input);

        safeClick(input);

        wait.until(ExpectedConditions.visibilityOfElementLocated(pickerDialog));

        pickDate(dt.toLocalDate());
        pickTime(dt.toLocalTime());
        clickOkIfAny();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(pickerDialog));

        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));
    }

    private void pickDate(LocalDate target) {
        try {
            List<WebElement> yearSwitch = driver.findElements(switchToYearViewBtn);
            if (!yearSwitch.isEmpty() && yearSwitch.get(0).isDisplayed()) {
                safeClick(yearSwitch.get(0));
                WebElement yearEl = wait.until(ExpectedConditions.elementToBeClickable(yearOption(target.getYear())));
                safeClick(yearEl);
            }
        } catch (Exception ignored) {}

        alignCalendarToMonthYear(target);

        WebElement dayEl = wait.until(ExpectedConditions.elementToBeClickable(dayButton(target.getDayOfMonth())));
        safeClick(dayEl);
    }

    private void pickTime(LocalTime time) {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        int hour = time.getHour();
        int minute = time.getMinute();

        int h12 = hour % 12;
        if (h12 == 0) h12 = 12;

        By hourLocator = By.xpath("//div[@role='dialog']//span[normalize-space()='" + h12 + "']");

        WebElement hourEl = wait.until(ExpectedConditions.presenceOfElementLocated(hourLocator));

        js.executeScript("arguments[0].click();", hourEl);

        sleepSilently(300);

        String minuteText = String.format("%02d", minute);

        By minuteLocator = By.xpath("//div[@role='dialog']//span[normalize-space()='" + minuteText + "']");

        WebElement minuteEl = wait.until(ExpectedConditions.presenceOfElementLocated(minuteLocator));

        js.executeScript("arguments[0].click();", minuteEl);
    }

    private void alignCalendarToMonthYear(LocalDate target) {
        try {
            WebElement labelEl = wait.until(ExpectedConditions.visibilityOfElementLocated(dateHeaderLabel));
            String label = normalizeSpaces(labelEl.getText());

            int guard = 24;
            while (guard-- > 0) {
                YearMonth cur = parseMonthYearLabel(label);
                if (cur == null) break;

                YearMonth tgt = YearMonth.of(target.getYear(), target.getMonthValue());
                int cmp = cur.compareTo(tgt);
                if (cmp == 0) return;

                if (cmp < 0) {
                    List<WebElement> next = driver.findElements(nextMonthBtn);
                    if (next.isEmpty()) break;
                    safeClick(next.get(0));
                } else {
                    List<WebElement> prev = driver.findElements(prevMonthBtn);
                    if (prev.isEmpty()) break;
                    safeClick(prev.get(0));
                }

                labelEl = wait.until(ExpectedConditions.visibilityOfElementLocated(dateHeaderLabel));
                label = normalizeSpaces(labelEl.getText());
            }
        } catch (Exception ignored) {}
    }

    private void clickOkIfAny() {
        List<WebElement> oks = driver.findElements(okBtn);
        if (!oks.isEmpty()) {
            try { safeClick(oks.get(0)); } catch (Exception ignored) {}
        }
    }

    private void closeDialogIfOpenSoft() {
        ensureWebContext();
        if (driver.findElements(pickerDialog).isEmpty()) return;

        try {
            List<WebElement> c = driver.findElements(cancelBtn);
            if (!c.isEmpty() && c.get(0).isDisplayed()) {
                safeClick(c.get(0));
                return;
            }
        } catch (Exception ignored) {}

        try { clickOkIfAny(); } catch (Exception ignored) {}

        try { driver.navigate().back(); } catch (Exception ignored) {}
    }

    public void waitTipeAbsenAppears() {
        ensureWebContext();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(tipeAbsenCombobox));
    }

    public void pilihTipeByIndexStable(int index1Based, String expectedTextContains) {
        ensureWebContext();

        WebElement dd = wait.until(ExpectedConditions.elementToBeClickable(tipeAbsenCombobox));
        jsScrollIntoView(dd);
        safeClick(dd);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(listbox));

        List<WebElement> options = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.numberOfElementsToBeMoreThan(listboxOptions, 0));

        int idx = Math.max(1, Math.min(index1Based, options.size())) - 1;
        WebElement opt = options.get(idx);

        jsScrollIntoView(opt);
        safeClick(opt);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(listbox));

        wait.until(d -> {
            String t = d.findElement(tipeAbsenCombobox).getText();
            return t != null && t.toLowerCase().contains(expectedTextContains.toLowerCase());
        });

        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));
    }

    public void clickResetAndVerifyCleared() {
        ensureWebContext();
        closeDialogIfOpenSoft();

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(resetBtn));
        jsScrollIntoView(btn);
        safeClick(btn);

        wait.until(d -> {
            String masuk = d.findElement(jamMasukInput).getAttribute("value");
            return masuk == null || masuk.trim().isEmpty();
        });

        wait.until(d -> {
            String keluar = d.findElement(jamKeluarInput).getAttribute("value");
            return keluar == null || keluar.trim().isEmpty();
        });
    }

    public void clickAjukan() {
        ensureWebContext();
        closeDialogIfOpenSoft();

        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(ajukanBtn));
        jsScrollIntoView(btn);
        safeClick(btn);

        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        } catch (TimeoutException ignored) {}
    }

    public void clickKembaliToAbsensi() {
        ensureWebContext();
        wait.until(ExpectedConditions.urlContains("/correction"));

        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(kembaliBtn));
        jsScrollIntoView(btn);
        safeClick(btn);

        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/correction")));
    }

    public boolean isModalClosed() {
        ensureWebContext();
        return driver.findElements(modalTitle).isEmpty();
    }

    public String acceptAlertIfPresent() {
        try {
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            return text;
        } catch (TimeoutException e) {
            return null;
        }
    }

    // CONTEXT + HELPERS

    private void sleepSilently(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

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

    private String normalizeSpaces(String s) {
        if (s == null) return null;
        return s.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
    }

    private YearMonth parseMonthYearLabel(String label) {
        try {
            // contoh: "March 2026"
            String[] parts = label.split(" ");
            if (parts.length < 2) return null;

            String monthName = parts[0].trim().toLowerCase(Locale.ROOT);
            int year = Integer.parseInt(parts[1].trim());
            int month = switch (monthName) {
                case "january" -> 1;
                case "february" -> 2;
                case "march" -> 3;
                case "april" -> 4;
                case "may" -> 5;
                case "june" -> 6;
                case "july" -> 7;
                case "august" -> 8;
                case "september" -> 9;
                case "october" -> 10;
                case "november" -> 11;
                case "december" -> 12;
                default -> -1;
            };
            if (month < 1) return null;
            return YearMonth.of(year, month);
        } catch (Exception e) {
            return null;
        }
    }
}