package com.rahand.legalExpertMicroservice;

public class OsCommandExecutor {

    public enum OS {
        WINDOWS, LINUX, MAC, UNKNOWN
    }

    // تشخیص سیستم‌عامل
    public static OS detectOS() {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) return OS.WINDOWS;
        if (os.contains("mac")) return OS.MAC;
        if (os.contains("nix") || os.contains("nux") || os.contains("aix")) return OS.LINUX;

        return OS.UNKNOWN;
    }

    // اجرای دستور
    public static String runCommand(String command) throws Exception {
        ProcessBuilder builder;

        OS os = detectOS();

        switch (os) {
            case WINDOWS:
                builder = new ProcessBuilder("cmd.exe", "/c", command);
                break;

            case LINUX:
            case MAC:
                builder = new ProcessBuilder("bash", "-c", command);
                break;

            default:
                throw new RuntimeException("Unsupported OS");
        }

        builder.redirectErrorStream(true);
        Process p = builder.start();

        try (java.io.BufferedReader reader =
                     new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {

            StringBuilder out = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                out.append(line).append("\n");
            }

            p.waitFor();
            return out.toString();
        }
    }

    // اجرای دستور مخصوص گرفتن پسورد WiFi بر اساس نوع سیستم‌عامل
    public static String getWifiPasswordCommand(String wifiName) {
        OS os = detectOS();

        switch (os) {
            case WINDOWS:
                // دستور قانونی و ایمن ویندوز
                return "netsh wlan show profile name=\"" + wifiName + "\" key=clear";

            case LINUX:
                // فقط اگر NetworkManager نصب باشد و کاربر sudo داشته باشد
                return "sudo nmcli connection show \"" + wifiName + "\"";

            case MAC:
                // فقط با اجازه کاربر و keychain
                return "security find-generic-password -ga \"" + wifiName + "\"";

            default:
                return "echo Unsupported OS";
        }
    }
}
