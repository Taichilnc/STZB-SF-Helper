package com.stzbmumu.helper;

import com.stzbmumu.helper.Proto;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public final class IpFlow {
    private final CaptureService svc;
    private final Map<String, Proto.ByteBuf> flows = new HashMap();
    private final Map<String, Boolean> logged = new HashMap();
    private long frames = 0;
    private int loggedFrames = 0;

    public IpFlow(CaptureService captureService) {
        this.svc = captureService;
    }

    public int feed(byte[] bArr, int i) {
        int i2;
        int i3 = 0;
        int i4 = 0;
        while (i3 + 20 <= i) {
            int i5 = bArr[i3];
            if (((i5 >> 4) & 15) == 4) {
                int i6 = (i5 & 15) * 4;
                int i7 = ((bArr[i3 + 2] & 255) << 8) | (bArr[i3 + 3] & 255);
                if (i7 <= 0 || (i2 = i3 + i7) > i) {
                    break;
                }
                if ((bArr[i3 + 9] & 255) == 6 && i6 >= 20 && i7 > i6) {
                    i4 += oneTcp(bArr, i3 + i6, i2);
                }
                i3 = i2;
            } else {
                break;
            }
        }
        return i4;
    }

    private int oneTcp(byte[] bArr, int i, int i2) {
        if (i + 20 > i2) {
            return 0;
        }
        int i3 = ((bArr[i] & 255) << 8) | (bArr[i + 1] & 255);
        int i4 = ((bArr[i + 2] & 255) << 8) | (bArr[i + 3] & 255);
        int i5 = ((bArr[i + 12] >> 4) & 15) * 4;
        int i6 = (i2 - i) - i5;
        if (i6 <= 0) {
            return 0;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(i3 < i4 ? "s" : "c");
        sb.append(Math.min(i3, i4));
        sb.append(":");
        sb.append(Math.max(i3, i4));
        String sb2 = sb.toString();
        Proto.ByteBuf byteBuf = this.flows.get(sb2);
        if (byteBuf == null) {
            byteBuf = new Proto.ByteBuf();
            this.flows.put(sb2, byteBuf);
        }
        byteBuf.append(bArr, i + i5, i6);
        if (byteBuf.size() > 8388608) {
            byteBuf.drop(byteBuf.size() - 65536);
        }
        List<Proto.Frame> extract = Proto.extract(byteBuf);
        if (extract.isEmpty()) {
            return 0;
        }
        this.frames += extract.size();
        for (Proto.Frame frame : extract) {
            int i7 = this.loggedFrames;
            if (i7 < 12) {
                this.loggedFrames = i7 + 1;
                String peek = peek(frame);
                CaptureService captureService = this.svc;
                StringBuilder sb3 = new StringBuilder("[帧] cmd=");
                sb3.append(frame.cmd);
                sb3.append(" (");
                sb3.append(Proto.cmdName(frame.cmd));
                sb3.append(") len=");
                sb3.append(frame.body.length);
                sb3.append(" port=");
                sb3.append(Math.max(i3, i4));
                sb3.append(peek.isEmpty() ? "" : "  " + peek);
                captureService.logToUi(sb3.toString());
            }
        }
        return extract.size();
    }

    private String peek(Proto.Frame frame) {
        try {
            String replace = new String(Proto.xor98(frame.body, 0, Math.min(frame.body.length, 120)), Charset.forName("UTF-8")).replace('\n', ' ').replace('\r', ' ');
            return replace.length() > 70 ? replace.substring(0, 70) : replace;
        } catch (Throwable unused) {
            return "";
        }
    }
}
