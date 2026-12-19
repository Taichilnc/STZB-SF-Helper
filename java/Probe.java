package com.stzbmumu.helper;

import com.stzbmumu.helper.ReqReplay;

/* loaded from: classes.dex */
public class Probe {
    public static final int HEADER = 13;
    public static final int XOR_KEY = 152;
    public static final byte[] MAGIC = {0, 0, 0, 0, 5};
    public static final Trial[] TRIALS = {new Trial("92 空参数（基线）", 92, "[]"), new Trial("92 带0", 92, "[0]"), new Trial("92 带时间", 92, "[0,0]"), new Trial("92 数组", 92, "[[0]]"), new Trial("90005 战报表 id=0", 90005, "[[2,\"Tb_battle_report_defend\",[0,0]]]"), new Trial("90005 战报表 仅序号", 90005, "[[2,\"Tb_battle_report_defend\",[0]]]"), new Trial("90005 战报表 空条件", 90005, "[[2,\"Tb_battle_report_defend\",[]]]"), new Trial("90005 攻方战报表", 90005, "[[2,\"Tb_battle_report_attack\",[0,0]]]"), new Trial("90005 战报总表", 90005, "[[2,\"Tb_battle_report\",[0,0]]]")};
    public static final String[] GAME_IPS = {"0.0.0.0", "0.0.0.0"};

    public static byte[] xor98(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        byte[] bArr2 = new byte[bArr.length];
        for (int i = 0; i < bArr.length; i++) {
            bArr2[i] = (byte) (bArr[i] ^ 152);
        }
        return bArr2;
    }

    public static byte[] build(int i, byte[] bArr) {
        byte[] xor98 = xor98(bArr);
        int length = xor98 == null ? 0 : xor98.length;
        byte[] bArr2 = new byte[length + 13];
        bArr2[0] = (byte) (i >>> 24);
        bArr2[1] = (byte) (i >>> 16);
        bArr2[2] = (byte) (i >>> 8);
        bArr2[3] = (byte) i;
        bArr2[4] = (byte) (length >>> 24);
        bArr2[5] = (byte) (length >>> 16);
        bArr2[6] = (byte) (length >>> 8);
        bArr2[7] = (byte) length;
        byte[] bArr3 = MAGIC;
        bArr2[8] = bArr3[0];
        bArr2[9] = bArr3[1];
        bArr2[10] = bArr3[2];
        bArr2[11] = bArr3[3];
        bArr2[12] = bArr3[4];
        if (length > 0) {
            System.arraycopy(xor98, 0, bArr2, 13, length);
        }
        return bArr2;
    }

    public static byte[] build(int i, String str) {
        return build(i, bytes(str));
    }

    private static byte[] bytes(String str) {
        if (str == null) {
            return new byte[0];
        }
        try {
            return str.getBytes("UTF-8");
        } catch (Throwable unused) {
            return str.getBytes();
        }
    }

    public static class Trial {
        public String body;
        public int cmd;
        public String name;

        Trial(String str, int i, String str2) {
            this.name = str;
            this.cmd = i;
            this.body = str2;
        }
    }

    private static boolean isGameIp(String str) {
        if (str == null) {
            return false;
        }
        for (String str2 : GAME_IPS) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    public static void runAll(final int i) {
        new Thread(new Runnable() { // from class: com.stzbmumu.helper.Probe.1
            @Override // java.lang.Runnable
            public void run() {
                for (int i2 = 0; i2 < Probe.TRIALS.length; i2++) {
                    Trial trial = Probe.TRIALS[i2];
                    try {
                        byte[] build = Probe.build(trial.cmd, trial.body);
                        int i3 = 0;
                        int i4 = 0;
                        for (String str : Probe.GAME_IPS) {
                            ReqReplay.Result send = ReqReplay.send(build, str, i);
                            i3 += send.sent;
                            i4 += send.total;
                        }
                        try {
                            Store.probeLog("SEND #" + (i2 + 1) + " " + trial.name + " → 游戏服 " + i3 + "/" + i4);
                        } catch (Throwable unused) {
                        }
                    } catch (Throwable th) {
                        Store.probeLog("SEND #" + (i2 + 1) + " 异常 " + String.valueOf(th));
                    }
                    try {
                        Thread.sleep(3500L);
                    } catch (Throwable unused2) {
                    }
                }
                try {
                    Store.probeLog("SEND 全部探测已发出，请查看 probe_log.txt");
                } catch (Throwable unused3) {
                }
            }
        }, "probe").start();
    }
}
