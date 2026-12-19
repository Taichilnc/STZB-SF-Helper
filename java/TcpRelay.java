package com.stzbmumu.helper;

import android.net.VpnService;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public final class TcpRelay {
    private static final int ACK = 16;
    private static final int FIN = 1;
    private static final int PSH = 8;
    private static final int RST = 4;
    private static final int SYN = 2;
    private final String myIp;
    private final Sink sink;
    private OutputStream tunOut;
    private final VpnService vpn;
    private final Map<String, Flow> flows = new HashMap();
    private final List<Flow> graveyard = new ArrayList();
    private long txFrames = 0;

    public interface Sink {
        void onPayload(int i, int i2, int i3, byte[] bArr, int i4, int i5);
    }

    private static void dumpFlow(Flow flow) {
        try {
            Zone.log("conn: 客户端=" + flow.cIp + ":" + flow.cPort + " 服务器=" + flow.sIp + ":" + flow.sPort);
        } catch (Throwable unused) {
        }
    }

    public TcpRelay(VpnService vpnService, Sink sink, String str) {
        this.vpn = vpnService;
        this.sink = sink;
        this.myIp = str;
    }

    public long frames() {
        return this.txFrames;
    }

    public void onPacket(byte[] bArr, int i) {
        int i2;
        int i3 = 0;
        while (i3 + 20 <= i) {
            byte b = bArr[i3];
            if (((b >> 4) & 15) != RST) {
                return;
            }
            int i4 = (b & 15) * RST;
            int i5 = ((bArr[i3 + SYN] & 255) << 8) | (bArr[i3 + 3] & 255);
            if (i5 <= 0 || (i2 = i3 + i5) > i) {
                return;
            }
            if ((bArr[i3 + 9] & 255) == 6) {
                try {
                    tcp(bArr, i3, i4, i5);
                } catch (Throwable unused) {
                }
            }
            i3 = i2;
        }
    }

    private void tcp(byte[] bArr, int i, int i2, int i3) {
        int i4;
        int i5 = i + i2;
        int u16 = u16(bArr, i5);
        int u162 = u16(bArr, i5 + SYN);
        long u32 = u32(bArr, i5 + RST);
        long u322 = u32(bArr, i5 + 8);
        int i6 = bArr[i5 + 13] & 255;
        int i7 = ((bArr[i5 + 12] >> RST) & 15) * RST;
        int i8 = (i3 - i2) - i7;
        String ipStr = ipStr(bArr, i + 12);
        String ipStr2 = ipStr(bArr, i + ACK);
        String str = ipStr + ":" + u16 + ">" + ipStr2 + ":" + u162;
        Flow flow = this.flows.get(str);
        if ((i6 & SYN) != 0 && (i6 & ACK) == 0) {
            if (flow != null) {
                flow.close();
                this.flows.remove(str);
            }
            Flow flow2 = new Flow(str, ipStr, u16, ipStr2, u162, u32);
            this.flows.put(str, flow2);
            if (!flow2.connect()) {
                this.flows.remove(str);
                sendTcp(flow2, 20, flow2.sSeq, flow2.cNext, null, 0);
                return;
            } else {
                dumpFlow(flow2);
                sendTcp(flow2, 18, flow2.sSeq, flow2.cNext, null, 0);
                flow2.sSeq++;
                return;
            }
        }
        if (flow == null) {
            Flow flow3 = new Flow(str, ipStr, u16, ipStr2, u162, u32);
            flow3.sSeq = 1L;
            sendTcp(flow3, 20, 1L, u32 + 1, null, 0);
            flow3.close();
            return;
        }
        if ((i6 & RST) != 0) {
            flow.close();
            this.flows.remove(str);
            return;
        }
        if (i8 > 0) {
            byte[] bArr2 = new byte[i8];
            System.arraycopy(bArr, i5 + i7, bArr2, 0, i8);
            flow.cNext = u32 + i8;
            Sink sink = this.sink;
            if (sink != null) {
                i4 = i8;
                sink.onPayload(0, u16, u162, bArr2, 0, i4);
            } else {
                i4 = i8;
            }
            flow.writeUp(bArr2);
        } else {
            i4 = i8;
            if ((i6 & FIN) != 0) {
                flow.cNext = u32 + 1;
                flow.close();
                this.flows.remove(str);
                sendTcp(flow, 17, flow.sSeq, flow.cNext, null, 0);
                return;
            }
        }
        if (i4 != 0 || (i6 & ACK) == 0) {
            return;
        }
        flow.lastClientAck = u322;
    }

    final class Flow {
        final String cIp;
        long cNext;
        final int cPort;
        volatile boolean dead;
        InputStream in;
        final String key;
        long lastClientAck;
        OutputStream out;
        final String sIp;
        final int sPort;
        long sSeq = (System.nanoTime() & 2147483647L) | 268435456;
        Socket sock;

        Flow(String str, String str2, int i, String str3, int i2, long j) {
            this.key = str;
            this.cIp = str2;
            this.cPort = i;
            this.sIp = str3;
            this.sPort = i2;
            this.cNext = j + 1;
        }

        boolean connect() {
            try {
                Socket socket = new Socket();
                socket.setTcpNoDelay(true);
                if (!TcpRelay.this.vpn.protect(socket)) {
                    socket.close();
                    return false;
                }
                socket.connect(new InetSocketAddress(this.sIp, this.sPort), 6000);
                this.sock = socket;
                this.in = socket.getInputStream();
                this.out = socket.getOutputStream();
                Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.TcpRelay.Flow.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Flow.this.pump();
                    }
                }, "relay-" + this.sPort);
                thread.setDaemon(true);
                thread.start();
                return true;
            } catch (Throwable unused) {
                close();
                return false;
            }
        }

        void writeUp(byte[] bArr) {
            try {
                if (this.sPort == 58608) {
                    Store.dumpRaw("58608", bArr);
                }
            } catch (Throwable unused) {
            }
            try {
                if (bArr.length == 75) {
                    Zone.log("seqdbg: sSeq=" + this.sSeq + " cNext=" + this.cNext + " ack=" + this.lastClientAck);
                }
            } catch (Throwable unused2) {
            }
            try {
                OutputStream outputStream = this.out;
                if (outputStream == null) {
                    return;
                }
                outputStream.write(bArr);
                this.out.flush();
                TcpRelay.this.sendTcp(this, TcpRelay.ACK, this.sSeq, this.cNext, null, 0);
            } catch (Throwable unused3) {
                close();
            }
        }

        void pump() {
            int read;
            byte[] bArr = new byte[16384];
            while (!this.dead && (read = this.in.read(bArr)) >= 0) {
                try {
                    if (read != 0) {
                        if (TcpRelay.this.sink != null) {
                            TcpRelay.this.sink.onPayload(TcpRelay.FIN, this.cPort, this.sPort, bArr, 0, read);
                        }
                        TcpRelay.this.sendTcp(this, 24, this.sSeq, this.cNext, bArr, read);
                        this.sSeq += read;
                    }
                } catch (Throwable unused) {
                }
            }
            close();
            TcpRelay.this.flows.remove(this.key);
            TcpRelay.this.sendTcp(this, 17, this.sSeq, this.cNext, null, 0);
        }

        void close() {
            this.dead = true;
            try {
                InputStream inputStream = this.in;
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Throwable unused) {
            }
            try {
                OutputStream outputStream = this.out;
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (Throwable unused2) {
            }
            try {
                Socket socket = this.sock;
                if (socket != null) {
                    socket.close();
                }
            } catch (Throwable unused3) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendTcp(Flow flow, int i, long j, long j2, byte[] bArr, int i2) {
        int i3;
        int i4 = i2 + 20;
        int i5 = i4 + 20;
        try {
            byte[] bArr2 = new byte[i5];
            bArr2[0] = 69;
            bArr2[FIN] = 0;
            bArr2[SYN] = (byte) (i5 >> 8);
            bArr2[3] = (byte) i5;
            bArr2[RST] = 0;
            bArr2[5] = 0;
            bArr2[6] = 64;
            bArr2[7] = 0;
            bArr2[8] = 64;
            bArr2[9] = 6;
            bArr2[10] = 0;
            bArr2[11] = 0;
            putIp(bArr2, 12, flow.sIp);
            putIp(bArr2, ACK, flow.cIp);
            int checksum = checksum(bArr2, 0, 20);
            bArr2[10] = (byte) (checksum >> 8);
            bArr2[11] = (byte) checksum;
            bArr2[20] = (byte) (flow.sPort >> 8);
            bArr2[21] = (byte) flow.sPort;
            bArr2[22] = (byte) (flow.cPort >> 8);
            bArr2[23] = (byte) flow.cPort;
            put32(bArr2, 24, j);
            put32(bArr2, 28, j2);
            bArr2[32] = 80;
            bArr2[33] = (byte) i;
            bArr2[34] = -1;
            bArr2[35] = -1;
            bArr2[36] = 0;
            bArr2[37] = 0;
            bArr2[38] = 0;
            bArr2[39] = 0;
            if (i2 > 0) {
                System.arraycopy(bArr, 0, bArr2, 40, i2);
            }
            int pseudoSum = pseudoSum(flow.sIp, flow.cIp, i4);
            int checksumRaw = checksumRaw(bArr2, 20, i4);
            while (true) {
                i3 = pseudoSum + checksumRaw;
                checksumRaw = i3 >> ACK;
                if (checksumRaw == 0) {
                    break;
                } else {
                    pseudoSum = i3 & 65535;
                }
            }
            int i6 = (~i3) & 65535;
            bArr2[36] = (byte) (i6 >> 8);
            bArr2[37] = (byte) i6;
            synchronized (this) {
                OutputStream outputStream = this.tunOut;
                if (outputStream != null) {
                    outputStream.write(bArr2);
                    this.tunOut.flush();
                }
            }
            this.txFrames++;
        } catch (Throwable unused) {
        }
    }

    public void setTunOut(OutputStream outputStream) {
        this.tunOut = outputStream;
    }

    private static int u16(byte[] bArr, int i) {
        return (bArr[i + FIN] & 255) | ((bArr[i] & 255) << 8);
    }

    private static long u32(byte[] bArr, int i) {
        return (bArr[i + 3] & 255) | ((bArr[i] & 255) << 24) | ((bArr[i + FIN] & 255) << ACK) | ((bArr[i + SYN] & 255) << 8);
    }

    private static void put32(byte[] bArr, int i, long j) {
        bArr[i] = (byte) (j >> 24);
        bArr[i + FIN] = (byte) (j >> 16);
        bArr[i + SYN] = (byte) (j >> 8);
        bArr[i + 3] = (byte) j;
    }

    private static String ipStr(byte[] bArr, int i) {
        return (bArr[i] & 255) + "." + (bArr[i + FIN] & 255) + "." + (bArr[i + SYN] & 255) + "." + (bArr[i + 3] & 255);
    }

    private static void putIp(byte[] bArr, int i, String str) {
        String[] split = str.split("\\.");
        for (int i2 = 0; i2 < RST && i2 < split.length; i2 += FIN) {
            bArr[i + i2] = (byte) Integer.parseInt(split[i2]);
        }
    }

    private static int checksum(byte[] bArr, int i, int i2) {
        int checksumRaw = checksumRaw(bArr, i, i2);
        while (true) {
            int i3 = checksumRaw >> ACK;
            if (i3 == 0) {
                return (~checksumRaw) & 65535;
            }
            checksumRaw = (checksumRaw & 65535) + i3;
        }
    }

    private static int checksumRaw(byte[] bArr, int i, int i2) {
        int i3 = i2 + i;
        int i4 = 0;
        while (true) {
            int i5 = i + FIN;
            if (i5 >= i3) {
                break;
            }
            i4 += (bArr[i5] & 255) | ((bArr[i] & 255) << 8);
            i += SYN;
        }
        return i < i3 ? i4 + ((bArr[i] & 255) << 8) : i4;
    }

    private static int pseudoSum(String str, String str2, int i) {
        byte[] bArr = new byte[12];
        putIp(bArr, 0, str);
        putIp(bArr, RST, str2);
        bArr[9] = 6;
        bArr[10] = (byte) (i >> 8);
        bArr[11] = (byte) i;
        return checksumRaw(bArr, 0, 12);
    }
}
