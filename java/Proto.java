package com.stzbmumu.helper;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class Proto {
    public static final int HEAD = 8;
    public static final byte[] MAGIC = {0, 0, 0, 0, 5};
    public static final int MAGIC_LEN = 5;
    public static final int MIN_FRAME = 13;

    private Proto() {
    }

    public static final class Frame {
        public byte[] body;
        public int cmd;

        public Frame(int i, byte[] bArr) {
            this.cmd = i;
            this.body = bArr;
        }
    }

    public static int u32(byte[] bArr, int i) {
        return (bArr[i + 3] & 255) | ((bArr[i] & 255) << 24) | ((bArr[i + 1] & 255) << 16) | ((bArr[i + 2] & 255) << 8);
    }

    public static byte[] xor98(byte[] bArr, int i, int i2) {
        byte[] bArr2 = new byte[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            bArr2[i3] = (byte) (bArr[i + i3] ^ 152);
        }
        return bArr2;
    }

    public static List<Frame> extract(ByteBuf byteBuf) {
        ArrayList arrayList = new ArrayList();
        while (true) {
            byte[] array = byteBuf.array();
            if (array.length < 13) {
                break;
            }
            int min = Math.min(array.length - 5, 72);
            int i = 0;
            while (true) {
                if (i > min) {
                    i = -1;
                    break;
                }
                if (matchMagic(array, i)) {
                    break;
                }
                i++;
            }
            if (i < 0) {
                byteBuf.keepTail(Math.min(array.length, 4));
                break;
            }
            if (i < 8) {
                if (i <= 0) {
                    i = 1;
                }
                byteBuf.drop(i);
            } else {
                int u32 = u32(array, i - 4);
                int i2 = i - 8;
                int u322 = u32(array, i2);
                if (u322 < 5 || u322 > 12582912) {
                    byteBuf.drop(i2 + 1);
                } else {
                    int i3 = u322 + 8;
                    if (array.length < i3) {
                        break;
                    }
                    int i4 = u322 - 5;
                    byte[] bArr = new byte[i4];
                    System.arraycopy(array, 13, bArr, 0, i4);
                    arrayList.add(new Frame(u32, bArr));
                    byteBuf.drop(i3);
                }
            }
        }
        return arrayList;
    }

    private static boolean matchMagic(byte[] bArr, int i) {
        if (i + 5 > bArr.length) {
            return false;
        }
        for (int i2 = 0; i2 < 5; i2++) {
            if (bArr[i + i2] != MAGIC[i2]) {
                return false;
            }
        }
        return true;
    }

    public static String cmdName(int i) {
        switch (i) {
            case 10:
                return "10 部队/战报详情";
            case 202:
                return "202 邮件";
            case 261:
                return "261 地块属主";
            case 262:
                return "262 地块变更";
            case 694:
                return "694 服务器时间";
            case 2100:
                return "2100 聊天";
            case 3603:
                return "3603 心跳";
            case 4159:
                return "4159 要塞部队";
            case 5025:
                return "5025 请求场景";
            case 5026:
                return "5026 场景全量";
            case 5028:
                return "5028 场景增量";
            case 6219:
                return "6219 空包";
            case 6231:
                return "6231 战报";
            case 6316:
                return "6316 战报列表";
            case 90005:
                return "90005 表更新";
            case 90006:
                return "90006 单值";
            case 99991:
                return "99991 整库快照";
            default:
                return i + " 未知";
        }
    }

    public static Object parse(byte[] bArr) {
        return value(new String(bArr, Charset.forName("UTF-8")), new int[]{0});
    }

    private static Object value(String str, int[] iArr) {
        ws(str, iArr);
        if (iArr[0] >= str.length()) {
            return null;
        }
        char charAt = str.charAt(iArr[0]);
        if (charAt == '{') {
            return table(str, iArr);
        }
        if (charAt == '[') {
            return arr(str, iArr);
        }
        if (charAt == '\"') {
            return str(str, iArr);
        }
        return literal(str, iArr);
    }

    private static Object arr(String str, int[] iArr) {
        iArr[0] = iArr[0] + 1;
        ArrayList arrayList = new ArrayList();
        while (true) {
            ws(str, iArr);
            if (iArr[0] >= str.length()) {
                break;
            }
            char charAt = str.charAt(iArr[0]);
            if (charAt == ']') {
                iArr[0] = iArr[0] + 1;
                break;
            }
            if (charAt == ',') {
                iArr[0] = iArr[0] + 1;
            } else {
                int i = iArr[0];
                Object value = value(str, iArr);
                int i2 = iArr[0];
                if (i2 == i) {
                    iArr[0] = i2 + 1;
                } else {
                    arrayList.add(value);
                }
            }
        }
        return arrayList;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0094  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x00af A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:45:0x0012 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x009d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.Object table(java.lang.String r12, int[] r13) {
        /*
            Method dump skipped, instructions count: 246
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.Proto.table(java.lang.String, int[]):java.lang.Object");
    }

    private static Object numKey(Object obj) {
        return obj instanceof Double ? Long.valueOf((long) ((Double) obj).doubleValue()) : obj;
    }

    private static String str(String str, int[] iArr) {
        iArr[0] = iArr[0] + 1;
        StringBuilder sb = new StringBuilder();
        while (iArr[0] < str.length()) {
            int i = iArr[0];
            iArr[0] = i + 1;
            char charAt = str.charAt(i);
            if (charAt == '\\' && iArr[0] < str.length()) {
                int i2 = iArr[0];
                iArr[0] = i2 + 1;
                char charAt2 = str.charAt(i2);
                if (charAt2 == '\"') {
                    sb.append('\"');
                } else if (charAt2 == '\\') {
                    sb.append('\\');
                } else if (charAt2 == 'n') {
                    sb.append('\n');
                } else if (charAt2 == 'r') {
                    sb.append('\r');
                } else if (charAt2 == 't') {
                    sb.append('\t');
                } else {
                    sb.append(charAt2);
                }
            } else {
                if (charAt == '\"') {
                    break;
                }
                sb.append(charAt);
            }
        }
        return sb.toString();
    }

    private static Object literal(String str, int[] iArr) {
        char charAt;
        int i = iArr[0];
        while (iArr[0] < str.length() && (charAt = str.charAt(iArr[0])) != ',' && charAt != '}' && charAt != ']' && charAt != ':' && charAt != ';' && charAt != ' ' && charAt != '\n' && charAt != '\r' && charAt != '\t') {
            iArr[0] = iArr[0] + 1;
        }
        String substring = str.substring(i, iArr[0]);
        if (substring.equals("true")) {
            return Boolean.TRUE;
        }
        if (substring.equals("false")) {
            return Boolean.FALSE;
        }
        if (substring.equals("null") || substring.equals("nil")) {
            return null;
        }
        try {
            if (substring.indexOf(46) < 0 && substring.indexOf(101) < 0 && substring.indexOf(69) < 0) {
                return Long.valueOf(substring);
            }
            return Double.valueOf(substring);
        } catch (Exception unused) {
            return substring;
        }
    }

    private static void ws(String str, int[] iArr) {
        while (iArr[0] < str.length()) {
            char charAt = str.charAt(iArr[0]);
            if (charAt != ' ' && charAt != '\n' && charAt != '\r' && charAt != '\t') {
                return;
            } else {
                iArr[0] = iArr[0] + 1;
            }
        }
    }

    public static final class ByteBuf {
        private byte[] a = new byte[0];

        public byte[] array() {
            return this.a;
        }

        public int size() {
            return this.a.length;
        }

        public void append(byte[] bArr, int i, int i2) {
            byte[] bArr2 = this.a;
            byte[] bArr3 = new byte[bArr2.length + i2];
            System.arraycopy(bArr2, 0, bArr3, 0, bArr2.length);
            System.arraycopy(bArr, i, bArr3, this.a.length, i2);
            this.a = bArr3;
        }

        public void drop(int i) {
            if (i <= 0) {
                return;
            }
            byte[] bArr = this.a;
            if (i >= bArr.length) {
                this.a = new byte[0];
                return;
            }
            int length = bArr.length - i;
            byte[] bArr2 = new byte[length];
            System.arraycopy(bArr, i, bArr2, 0, length);
            this.a = bArr2;
        }

        public void keepTail(int i) {
            byte[] bArr = this.a;
            if (bArr.length <= i) {
                return;
            }
            byte[] bArr2 = new byte[i];
            System.arraycopy(bArr, bArr.length - i, bArr2, 0, i);
            this.a = bArr2;
        }
    }
}
