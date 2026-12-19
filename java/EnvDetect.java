package com.stzbmumu.helper;

import android.os.Build;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class EnvDetect {
    private static String cachedName;

    public static String emulatorName() {
        String str = cachedName;
        if (str != null) {
            return str;
        }
        String detect = detect();
        cachedName = detect;
        return detect;
    }

    public static boolean isEmulator() {
        return emulatorName().length() > 0;
    }

    private static String detect() {
        String str;
        String str2;
        String lowerCase = (nz(Build.FINGERPRINT) + "|" + nz(Build.MODEL) + "|" + nz(Build.MANUFACTURER) + "|" + nz(Build.BRAND) + "|" + nz(Build.DEVICE) + "|" + nz(Build.PRODUCT) + "|" + nz(Build.HARDWARE) + "|" + nz(Build.BOARD)).toLowerCase();
        String matchName = matchName(lowerCase);
        if (matchName != null) {
            return matchName;
        }
        if (!exists("/system/bin/mumu") && !exists("/system/bin/nemu") && !exists("/system/lib/libmumu.so") && !exists("/system/lib64/libmumu.so") && !exists("/system/lib/libnemu.so") && !exists("/system/lib64/libnemu.so") && !exists("/mnt/shared") && !exists("/mnt/mumu") && !exists("/data/mumu") && !exists("/system/mumu")) {
            if (exists("/dev/qemu_pipe") || exists("/dev/goldfish_pipe") || exists("/sys/qemu_trace") || exists("/system/lib/libc_malloc_debug_qemu.so")) {
                String matchName2 = matchName(lowerCase);
                if (matchName2 != null) {
                    return matchName2;
                }
                if (!exists("/mnt/shared") && !exists("/storage/emulated/0/Documents/MuMu共享文件夹")) {
                    return (exists("/storage/emulated/0/leidian") || exists("/sdcard/leidian0")) ? "LDPlayer" : exists("/storage/emulated/0/windows/BstSharedFolder") ? "BlueStacks" : exists("/sdcard/Nox_shared") ? "Nox" : exists("/sdcard/MEmu") ? "MEmu" : "Emulator";
                }
            } else {
                String lowerCase2 = readText("/proc/cpuinfo").toLowerCase();
                if (lowerCase2.length() > 0) {
                    if (lowerCase2.contains("mumu")) {
                        return "MuMu";
                    }
                    if (lowerCase2.contains("ldplayer") || lowerCase2.contains("leidian")) {
                        return "LDPlayer";
                    }
                    if (lowerCase2.contains("bluestacks")) {
                        return "BlueStacks";
                    }
                    if (lowerCase2.contains("nox")) {
                        return "Nox";
                    }
                    if (lowerCase2.contains("memu")) {
                        return "MEmu";
                    }
                    if (lowerCase2.contains("ranchu") || lowerCase2.contains("goldfish") || lowerCase2.contains("hypervisor") || lowerCase2.contains("qemu virtual cpu") || lowerCase2.contains("virtualbox")) {
                        return "Emulator";
                    }
                }
                try {
                    String[] strArr = Build.SUPPORTED_ABIS;
                    if (strArr == null || strArr.length <= 0 || (str2 = strArr[0]) == null) {
                        str = "";
                    } else {
                        str = str2.toLowerCase();
                    }
                    if (str.contains("x86")) {
                        if (nz(Build.getRadioVersion()).length() == 0) {
                            return "Emulator";
                        }
                    }
                } catch (Throwable unused) {
                }
                return "";
            }
        }
        return "MuMu";
    }

    private static String matchName(String str) {
        if (str.contains("mumu") || str.contains("netease") || str.contains("nemu")) {
            return "MuMu";
        }
        if (str.contains("ldplayer") || str.contains("leidian")) {
            return "LDPlayer";
        }
        if (str.contains("nox") || str.contains("bignox")) {
            return "Nox";
        }
        if (str.contains("bluestacks")) {
            return "BlueStacks";
        }
        if (str.contains("memu") || str.contains("microvirt")) {
            return "MEmu";
        }
        if (str.contains("tencent") || str.contains("gameassistant")) {
            return "TencentGamingBuddy";
        }
        if (str.contains("genymotion")) {
            return "Genymotion";
        }
        if (str.contains("windows") || str.contains("wsa") || str.contains("subsystem")) {
            return "WSA";
        }
        if (str.contains("vbox") || str.contains("virtualbox")) {
            return "VirtualBox";
        }
        if (str.contains("andy")) {
            return "Andy";
        }
        if (str.contains("droid4x")) {
            return "Droid4X";
        }
        if (str.contains("ttplayer")) {
            return "TianTian";
        }
        if (str.contains("goldfish") || str.contains("ranchu") || str.contains("emulator")) {
            return "Emulator";
        }
        return null;
    }

    private static boolean exists(String str) {
        try {
            return new File(str).exists();
        } catch (Throwable unused) {
            return false;
        }
    }

    private static String readText(String str) {
        BufferedReader bufferedReader = null;
        try {
            File file = new File(str);
            if (file.exists() && file.canRead()) {
                BufferedReader bufferedReader2 = new BufferedReader(new FileReader(file));
                try {
                    StringBuilder sb = new StringBuilder();
                    int i = 0;
                    while (true) {
                        String readLine = bufferedReader2.readLine();
                        if (readLine == null) {
                            break;
                        }
                        int i2 = i + 1;
                        if (i >= 200) {
                            break;
                        }
                        sb.append(readLine);
                        sb.append('\n');
                        i = i2;
                    }
                    String sb2 = sb.toString();
                    try {
                        bufferedReader2.close();
                    } catch (Throwable unused) {
                    }
                    return sb2;
                } catch (Throwable unused2) {
                    bufferedReader = bufferedReader2;
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable unused3) {
                        }
                    }
                    return "";
                }
            }
            return "";
        } catch (Throwable unused4) {
        }
    }

    private static String nz(String str) {
        return str == null ? "" : str;
    }

    public static String describe() {
        StringBuilder sb = new StringBuilder("MODEL=");
        sb.append(nz(Build.MODEL));
        sb.append(" MANU=");
        sb.append(nz(Build.MANUFACTURER));
        sb.append(" BRAND=");
        sb.append(nz(Build.BRAND));
        sb.append(" DEVICE=");
        sb.append(nz(Build.DEVICE));
        sb.append(" PRODUCT=");
        sb.append(nz(Build.PRODUCT));
        sb.append(" HARDWARE=");
        sb.append(nz(Build.HARDWARE));
        sb.append(" BOARD=");
        sb.append(nz(Build.BOARD));
        try {
            String[] strArr = Build.SUPPORTED_ABIS;
            sb.append(" ABI=");
            sb.append((strArr == null || strArr.length <= 0) ? "" : strArr[0]);
        } catch (Throwable unused) {
        }
        return sb.toString();
    }

    public static List<String> allSharedDirs() {
        String[] strArr = {"/storage/emulated/0/Documents/MuMu共享文件夹", "/storage/emulated/0/Documents/MuMuSharedFolder", "/storage/emulated/0/MuMu共享文件夹", "/storage/emulated/0/MuMuSharedFolder", "/storage/emulated/0/Pictures/MuMu共享文件夹", "/sdcard/Documents/MuMu共享文件夹", "/sdcard/MuMu共享文件夹", "/mnt/shared/emulated/0", "/mnt/shared", "/storage/emulated/0/leidian", "/storage/emulated/0/leidian0", "/storage/emulated/0/Documents/leidian0", "/storage/emulated/0/Documents/leidian", "/storage/emulated/0/Documents/LDPlayer", "/storage/emulated/0/LDPlayer", "/sdcard/leidian0", "/sdcard/leidian", "/sdcard/LDPlayer", "/storage/emulated/0/vms/leidian0", "/storage/emulated/0/windows/BstSharedFolder", "/sdcard/windows/BstSharedFolder", "/storage/emulated/0/BstSharedFolder", "/sdcard/BlueStacks", "/sdcard/Nox_shared", "/storage/emulated/0/Nox_shared", "/storage/emulated/0/Documents/Nox_shared", "/sdcard/MEmu", "/storage/emulated/0/MEmu", "/storage/emulated/0/Documents/MEmu", "/storage/emulated/0/Download", "/sdcard/Download"};
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < 31; i++) {
            try {
                File file = new File(strArr[i]);
                if (file.exists() && file.isDirectory() && file.canWrite()) {
                    String absolutePath = file.getAbsolutePath();
                    if (!arrayList.contains(absolutePath)) {
                        arrayList.add(absolutePath);
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return arrayList;
    }

    public static String sharedDir() {
        List<String> allSharedDirs = allSharedDirs();
        if (allSharedDirs.isEmpty()) {
            return null;
        }
        return allSharedDirs.get(0);
    }

    public static String enableHint(String str) {
        if (str == null) {
            str = "";
        }
        if (str.equals("MuMu")) {
            return "请在 MuMu 设置 → 基本设置 里打开「共享文件夹」，开启后共享目录为 文档/MuMu共享文件夹";
        }
        if (str.equals("LDPlayer")) {
            return "请在雷电设置 → 基本设置 里打开「共享文件」，开启后共享目录为 安装目录/vms/leidian0/data/media/0/leidian";
        }
        if (str.equals("BlueStacks")) {
            return "请在蓝叠设置 → 偏好设置 里打开「共享文件夹」，路径为 安装目录/Engine/UserData/SharedFolder";
        }
        return "请在模拟器设置里打开「共享文件夹」功能后重试";
    }

    public static String windowsHint(String str, String str2) {
        if (str == null || str.length() == 0) {
            return "";
        }
        if (str.equals("MuMu")) {
            return "Windows 路径：MuMu 共享文件夹（通常在 文档\\MuMu共享文件夹）";
        }
        if (str.equals("LDPlayer")) {
            return "Windows 路径：雷电安装目录\\vms\\leidian0\\data\\media\\0\\leidian";
        }
        if (str.equals("BlueStacks")) {
            return "Windows 路径：蓝叠安装目录\\Engine\\UserData\\SharedFolder";
        }
        if (str.equals("Nox")) {
            return "Windows 路径：夜神安装目录\\BignoxVMS\\...\\Nox_shared";
        }
        if (str.equals("MEmu")) {
            return "Windows 路径：逍遥安装目录\\MEmu\\MEmuHyperv\\...\\MEmu";
        }
        return "Android 路径：" + str2;
    }
}
