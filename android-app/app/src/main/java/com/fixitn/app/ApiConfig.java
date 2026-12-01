package com.fixitn.app;

import android.os.Build;

public class ApiConfig {

    // true  = téléphone branché en USB (après: adb reverse tcp:80 tcp:80)
    // false = téléphone en Wi-Fi (même réseau que le PC)
    private static final boolean USE_USB = true;

    // IPv4 du PC (ipconfig), utilisée seulement si USE_USB = false
    private static final String PC_IP = "192.168.1.21";

    // Émulateur Android Studio : 10.0.2.2 = le PC
    private static final String EMULATOR_URL = "http://10.0.2.2/FixiTN/backend/";

    private static final String USB_URL = "http://localhost/FixiTN/backend/";
    private static final String WIFI_URL = "http://" + PC_IP + "/FixiTN/backend/";

    public static String baseUrl() {
        if (isEmulator()) return EMULATOR_URL;
        return USE_USB ? USB_URL : WIFI_URL;
    }

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.contains("emulator")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for")
                || Build.PRODUCT.contains("sdk");
    }
}