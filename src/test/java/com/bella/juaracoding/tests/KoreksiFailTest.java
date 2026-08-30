package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import com.bella.juaracoding.pages.KoreksiFail;
import org.testng.Assert;
import org.testng.annotations.Test;

public class KoreksiFailTest extends BaseTest {

    @Test
    public void shouldRejectSubmitWhenAllFieldsEmpty() {
        loginPage.openMobileLogin();
        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");

        KoreksiFail koreksiFail = new KoreksiFail((io.appium.java_client.android.AndroidDriver) driver);

        koreksiFail.openMenu();
        koreksiFail.openModalAjukanKoreksi();
        koreksiFail.clickAjukanWithoutFilling();

        String msg = koreksiFail.waitAndGetValidationMessage();
        System.out.println("VALIDATION MSG: " + msg);

        Assert.assertTrue(msg != null && msg.toLowerCase().contains("harus diisi"), "Validasi tidak sesuai. Actual: " + msg);
        Assert.assertTrue(koreksiFail.isModalStillOpen(), "Modal harus tetap terbuka ketika validasi gagal");
        Assert.assertTrue(koreksiFail.isStillOnCorrectionPage(), "Seharusnya masih di halaman koreksi. URL: " + driver.getCurrentUrl());
    }
}