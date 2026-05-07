package com.rahand.legalExpertMicroservice;

import java.util.ArrayList;
import java.util.List;

public class WifiService {

    public static List<String> getWifiProfiles() throws Exception {
        List<String> profiles = new ArrayList<>();

        switch (OsCommandExecutor.detectOS()) {
            case WINDOWS:
                String winRes = OsCommandExecutor.runCommand("netsh wlan show profiles");

                for (String line : winRes.split("\n")) {
                    line = line.trim();
                    if (line.startsWith("All User Profile")) {
                        String name = line.split(":")[1].trim();
                        profiles.add(name);
                    }
                }
                break;

            case LINUX:
                String linuxRes = OsCommandExecutor.runCommand("nmcli connection show");
                for (String line : linuxRes.split("\n")) {
                    if (!line.trim().isEmpty() && !line.startsWith("NAME")) {
                        String name = line.split("\\s+")[0];
                        profiles.add(name);
                    }
                }
                break;

            case MAC:
                String macRes = OsCommandExecutor.runCommand(
                        "networksetup -listpreferredwirelessnetworks en0"
                );
                for (String line : macRes.split("\n")) {
                    if (line.startsWith("    ") || line.startsWith("\t")) {
                        profiles.add(line.trim());
                    }
                }
                break;


            default:
                throw new RuntimeException("Unsupported OS");
        }

        return profiles;
    }

    public static String getWifiPassword(String ssid) throws Exception {
        switch (OsCommandExecutor.detectOS()) {
            case WINDOWS:
                String out = OsCommandExecutor.runCommand(
                        "netsh wlan show profile name=\"" + ssid + "\" key=clear"
                );

                for (String line : out.split("\n")) {
                    if (line.trim().startsWith("Key Content")) {
                        return line.split(":")[1].trim();
                    }
                }
                return "(پسورد یافت نشد یا نیاز به دسترسی Administrator دارید)";

            case LINUX:
                return OsCommandExecutor.runCommand("sudo nmcli connection show \"" + ssid + "\"");

            case MAC:
                String cmd =
                        "security find-generic-password -ga \"" + ssid + "\" 2>&1 | " +
                                "grep \"password:\" | sed 's/.*: \\\"//' | sed 's/\\\"$//'";
                return OsCommandExecutor.runCommand(cmd);

            default:
                return "Unsupported OS";
        }
    }
}
