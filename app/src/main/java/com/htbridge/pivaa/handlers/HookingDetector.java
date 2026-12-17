package com.htbridge.pivaa.handlers;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Process;

import java.io.BufferedReader;
import java.io.FileReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class HookingDetector {

    private static final List<String> HOOK_PACKAGES = Arrays.asList(
            "de.robv.android.xposed.installer",
            "com.saurik.substrate",
            "com.topjohnwu.magisk");

    private static final List<String> MAPS_MARKERS = Arrays.asList(
            "XposedBridge.jar",
            "com.saurik.substrate",
            "frida");

    private HookingDetector() {
    }

    public static boolean isMapsContaminated() {
        String mapsFile = "/proc/" + Process.myPid() + "/maps";
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(mapsFile));
            String line;
            while ((line = reader.readLine()) != null) {
                String lowerLine = line.toLowerCase(Locale.ROOT);
                for (String marker : MAPS_MARKERS) {
                    if (lowerLine.contains(marker.toLowerCase(Locale.ROOT))) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static boolean isHookingPackageInstalled(Context context) {
        PackageManager pm = context.getPackageManager();
        for (String pkg : HOOK_PACKAGES) {
            try {
                pm.getApplicationInfo(pkg, 0);
                return true;
            } catch (Exception e) {
                // not installed, check next
            }
        }
        return false;
    }

    public static boolean isFridaServerListening() {
        Socket socket = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress("127.0.0.1", 27042), 50);
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static boolean isHooked(Context context) {
        return isMapsContaminated() || isHookingPackageInstalled(context) || isFridaServerListening();
    }
}
