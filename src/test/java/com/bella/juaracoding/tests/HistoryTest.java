package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HistoryTest extends BaseTest {

    @Test
    public void shouldOpenHistoryAbsensiPage() {

        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");
        historyPage.openHistoryPage();
        Assert.assertTrue(driver.getCurrentUrl().contains("/activity"), "Tidak masuk ke halaman activity");
        Assert.assertTrue(driver.getPageSource().contains("History"), "Header History tidak ditemukan");

        int count = historyPage.getHistoryCount();
        Assert.assertTrue(count > 0, "Tidak ada riwayat absensi yang ditampilkan");

        historyPage.clickBackToAbsensi();
        Assert.assertTrue(driver.getCurrentUrl().contains("/absen"), "Tidak kembali ke halaman absensi");
    }
}