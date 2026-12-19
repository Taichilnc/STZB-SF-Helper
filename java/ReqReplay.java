package com.stzbmumu.helper;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.Map;

/* loaded from: classes.dex */
public class ReqReplay {

    public static class Result {
        public String detail = "";
        public int sent;
        public int total;
    }

    public static Result send(byte[] bArr, String str, int i) {
        Result result = new Result();
        if (bArr == null || bArr.length == 0) {
            result.detail = "数据为空";
            return result;
        }
        Object relay = getRelay();
        if (relay == null) {
            result.detail = "TcpRelay 未就绪（未开始采集？）";
            return result;
        }
        Map<?, ?> flows = getFlows(relay);
        if (flows == null || flows.isEmpty()) {
            result.detail = "当前没有活动连接";
            return result;
        }
        StringBuilder sb = new StringBuilder();
        try {
            for (Object obj : flows.values()) {
                if (obj != null) {
                    Class<?> cls = obj.getClass();
                    if (!getBool(cls, obj, "dead")) {
                        String str2 = getStr(cls, obj, "sIp");
                        int i2 = getInt(cls, obj, "sPort");
                        if (str == null || (str2 != null && str2.startsWith(str))) {
                            if (i < 0 || i2 == i) {
                                result.total++;
                                if (sb.length() > 0) {
                                    sb.append("; ");
                                }
                                sb.append(str2);
                                sb.append(':');
                                sb.append(i2);
                                if (writeTo(obj, bArr)) {
                                    result.sent++;
                                }
                            }
                        }
                    }
                }
            }
            result.detail = sb.length() > 0 ? sb.toString() : "未匹配到游戏服连接";
            return result;
        } catch (Throwable th) {
            result.detail = "异常：" + String.valueOf(th);
            return result;
        }
    }

    private static boolean writeTo(Object obj, byte[] bArr) {
        try {
            Field declaredField = obj.getClass().getDeclaredField("out");
            declaredField.setAccessible(true);
            OutputStream outputStream = (OutputStream) declaredField.get(obj);
            if (outputStream == null) {
                return false;
            }
            outputStream.write(bArr);
            outputStream.flush();
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    private static Object getRelay() {
        try {
            Class<?> cls = Class.forName("com.stzbmumu.helper.CaptureService");
            Field declaredField = cls.getDeclaredField("INST");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(null);
            if (obj == null) {
                return null;
            }
            Field declaredField2 = cls.getDeclaredField("relay");
            declaredField2.setAccessible(true);
            return declaredField2.get(obj);
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Map<?, ?> getFlows(Object obj) {
        try {
            Field declaredField = obj.getClass().getDeclaredField("flows");
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            if (obj2 instanceof Map) {
                return (Map) obj2;
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    private static boolean getBool(Class<?> cls, Object obj, String str) {
        try {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.getBoolean(obj);
        } catch (Throwable unused) {
            return true;
        }
    }

    private static String getStr(Class<?> cls, Object obj, String str) {
        try {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return (String) declaredField.get(obj);
        } catch (Throwable unused) {
            return null;
        }
    }

    private static int getInt(Class<?> cls, Object obj, String str) {
        try {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.getInt(obj);
        } catch (Throwable unused) {
            return -1;
        }
    }

    public static String describe() {
        Object relay = getRelay();
        if (relay == null) {
            return "未开始采集";
        }
        Map<?, ?> flows = getFlows(relay);
        if (flows == null) {
            return "无法读取连接表";
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (Object obj : flows.values()) {
            if (obj != null) {
                Class<?> cls = obj.getClass();
                if (!getBool(cls, obj, "dead")) {
                    String str = getStr(cls, obj, "sIp");
                    int i2 = getInt(cls, obj, "sPort");
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(str);
                    sb.append(':');
                    sb.append(i2);
                    i++;
                }
            }
        }
        if (i == 0) {
            return "无活动连接";
        }
        return i + " 个连接 · " + String.valueOf(sb);
    }
}
