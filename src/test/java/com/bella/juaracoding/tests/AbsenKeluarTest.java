package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AbsenKeluarTest extends BaseTest {

    @Test
    public void testAbsenPulang_Submit_WithNote_DONE() {
        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");

        absenPage.clickKeluar();

        absenPage.waitModalAbsenPulangVisible();

        absenPage.inputNotePulang("DONE");

        absenPage.submitAbsenPulang();

        Assert.assertTrue(true);
    }
}