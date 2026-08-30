package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import com.bella.juaracoding.pages.KoreksiAbsenPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class KoreksiAbsenTest extends BaseTest {

    @Test
    public void shouldSubmitKoreksiAbsen_WFH() {
        loginPage.openMobileLogin();
        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");

        KoreksiAbsenPage koreksi = koreksiPage;

        koreksi.openMenu();
        koreksi.openModalAjukanKoreksi();

        koreksi.setJamMasuk("24 02 2026, 07:00");
        koreksi.setJamKeluar("25 02 2026, 18:00");

        koreksi.clickResetAndVerifyCleared();

        koreksi.setJamMasuk("24 02 2026, 07:00");
        koreksi.setJamKeluar("25 02 2026, 18:00");

        koreksi.waitTipeAbsenAppears();
        koreksi.pilihTipeByIndexStable(2, "wfh");

        koreksi.clickAjukan();
        koreksi.clickKembaliToAbsensi();

        Assert.assertTrue(driver.getCurrentUrl().contains("/apps/absent"), "Tidak kembali ke halaman absensi. URL sekarang: " + driver.getCurrentUrl());

        String alertText = koreksi.acceptAlertIfPresent();
        Assert.assertNull(alertText, "Unexpected alert: " + alertText);
        Assert.assertTrue(koreksi.isModalClosed(), "Modal should close after submit");
    }
}