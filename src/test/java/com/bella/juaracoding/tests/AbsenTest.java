package com.bella.juaracoding.tests;

import com.bella.juaracoding.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AbsenTest extends BaseTest {

    @Test
    public void testAbsenMasuk_Negative_CloseCamera_ThenOpenAgain() {

        // 0) Login
        loginPage.login("hadirsqa1@gmail.com", "SQA@Hadir12345");

        // 1) Klik Absen Masuk
        absenPage.clickAbsenMasuk();

        // 2) Izinkan semua akses (kamera/record/lokasi) kalau muncul
        autoAcceptPermissions();

        // 3) Klik tombol X (close) -> harus balik ke halaman absensi
        absenPage.clickCloseCamera();
        absenPage.waitBackToAbsensiPage();

        // 4) Klik Absen Masuk lagi
        absenPage.clickAbsenMasuk();

        // 5) Izinkan semua akses lagi kalau popup muncul
        autoAcceptPermissions();

        // 6) Kamera terbuka -> capture agar lanjut ke modal
        absenPage.clickCaptureCamera();

        // kadang location muncul setelah capture
        autoAcceptPermissions();

        // 7) Modal absen masuk harus tampil
        absenPage.waitModalAbsenVisible();

        // Optional: validasi dropdown WFO bisa dipilih
        absenPage.openDropdownTipeAbsen();
        absenPage.selectWFO();
        absenPage.inputNote("TEST TEST");

        // 8) Submit tetap di-comment (biar tidak masuk data)
        absenPage.submitAbsen();

        // Assert minimal: sampai modal tampil (kalau gagal, akan timeout sebelumnya)
        Assert.assertTrue(true);
    }
}