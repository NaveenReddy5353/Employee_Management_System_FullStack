package com.example.Employee_Management.Util;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;

public class RegistryReader {

    public static String getGoogleFormLink() {
        return Advapi32Util.registryGetStringValue(
                WinReg.HKEY_LOCAL_MACHINE,
                "SOFTWARE\\WOW6432Node\\Wondershare\\MyProject",
                "googleFormLink");
    }
}
