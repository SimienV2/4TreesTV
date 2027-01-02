package com.fourtrees.tv;

import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ImpersonationLevel;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.NamedPipe;
import com.hierynomus.smbj.share.PipeShare;
import com.hierynomus.smbj.share.Share;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * The names of the shares on a server. smbj opens shares but doesn't list them, so this asks the
 * server's "srvsvc" service with one call, NetrShareEnum (MS-SRVS 3.1.4.8), over its named pipe.
 */
final class ShareList {
    private ShareList() { }

    private static final UUID SRVSVC = UUID.fromString("4b324fc8-1670-01d3-1278-5a47bf6ee188");
    private static final UUID NDR = UUID.fromString("8a885d04-1ceb-11c9-9fe8-08002b104860");
    private static final int REQUEST = 0, RESPONSE = 2, BIND = 11, BIND_ACK = 12, LAST_FRAGMENT = 2;
    private static final int HEADER = 16, MAX_FRAGMENT = 4280, MAX_ANSWER = 4 * 1024 * 1024;
    private static final int OP_SHARE_ENUM = 15;
    private static final int TYPE_MASK = 0x0FFFFFFF, TYPE_DISK = 0, TYPE_SPECIAL = 0x80000000;

    /** The folders that the server shares, without printers and the hidden ones that end in $. */
    static List<String> read(Session session) throws IOException {
        try (Share ipc = session.connectShare("IPC$")) {
            if (!(ipc instanceof PipeShare)) throw new IOException("No service pipe");
            try (NamedPipe pipe = ((PipeShare) ipc).open("srvsvc", SMB2ImpersonationLevel.Impersonation,
                    EnumSet.of(AccessMask.FILE_READ_DATA, AccessMask.FILE_WRITE_DATA), null,
                    EnumSet.of(SMB2ShareAccess.FILE_SHARE_READ, SMB2ShareAccess.FILE_SHARE_WRITE),
                    SMB2CreateDisposition.FILE_OPEN, null)) {
                pipe.write(packet(BIND, 1, bind()));
                answer(pipe, BIND_ACK);
                pipe.write(packet(REQUEST, 2, shareEnum()));
                return names(ByteBuffer.wrap(answer(pipe, RESPONSE)).order(ByteOrder.LITTLE_ENDIAN));
            }
        } catch (BufferUnderflowException | IllegalArgumentException e) {
            throw new IOException("The server's list of shares could not be read", e);
        }
    }

    private static ByteBuffer buffer(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }

    private static byte[] packet(int type, int call, byte[] body) {
        ByteBuffer b = buffer(HEADER + body.length);
        b.put((byte) 5).put((byte) 0).put((byte) type).put((byte) 3);  // 3: first and last fragment
        b.putInt(0x10);  // little-endian, ASCII
        b.putShort((short) (HEADER + body.length)).putShort((short) 0).putInt(call).put(body);
        return b.array();
    }

    private static void putUuid(ByteBuffer b, UUID u) {
        long hi = u.getMostSignificantBits();
        b.putInt((int) (hi >>> 32)).putShort((short) (hi >>> 16)).putShort((short) hi);
        for (int shift = 56; shift >= 0; shift -= 8) b.put((byte) (u.getLeastSignificantBits() >>> shift));
    }

    private static byte[] bind() {
        ByteBuffer b = buffer(56);
        b.putShort((short) MAX_FRAGMENT).putShort((short) MAX_FRAGMENT).putInt(0);
        b.putInt(1);                                  // one context
        b.putShort((short) 0).putShort((short) 1);    // its id, and one transfer syntax
        putUuid(b, SRVSVC);
        b.putInt(3);
        putUuid(b, NDR);
        b.putInt(2);
        return b.array();
    }

    private static byte[] shareEnum() {
        ByteBuffer b = buffer(8 + 32);
        b.putInt(32).putShort((short) 0).putShort((short) OP_SHARE_ENUM);
        b.putInt(0);                                  // the server this is sent to
        b.putInt(1).putInt(1).putInt(0x20000);        // level 1: name, type and remark
        b.putInt(0).putInt(0);                        // nothing in the list yet
        b.putInt(-1).putInt(0);                       // as much as there is, from the start
        return b.array();
    }

    /** One whole answer, which the server may send in several fragments. */
    private static byte[] answer(NamedPipe pipe, int expected) throws IOException {
        ByteArrayOutputStream whole = new ByteArrayOutputStream();
        ByteArrayOutputStream pending = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        while (true) {
            byte[] have = pending.toByteArray();
            int length = have.length < HEADER ? -1
                    : ByteBuffer.wrap(have).order(ByteOrder.LITTLE_ENDIAN).getShort(8) & 0xFFFF;
            if (length < 0 || have.length < length) {
                int n = pipe.read(buf);
                if (n <= 0) throw new IOException("The server ended the answer early");
                pending.write(buf, 0, n);
                continue;
            }
            if (have[2] != expected) throw new IOException("The server doesn't list its shares");
            int skip = expected == RESPONSE ? HEADER + 8 : HEADER;
            if (length < skip) throw new IOException("The server's answer is too short");
            whole.write(have, skip, length - skip);
            if (whole.size() > MAX_ANSWER) throw new IOException("The server's answer is too long");
            pending.reset();
            pending.write(have, length, have.length - length);
            if ((have[3] & LAST_FRAGMENT) != 0) return whole.toByteArray();
        }
    }

    private static List<String> names(ByteBuffer b) throws IOException {
        int status = b.getInt(b.limit() - 4);
        if (status == 5) throw new IOException("STATUS_ACCESS_DENIED");
        if (status != 0) throw new IOException("The server doesn't list its shares (" + status + ")");
        List<String> out = new ArrayList<>();
        b.getInt();  // level
        b.getInt();  // the same again
        if (b.getInt() == 0) return out;
        int count = b.getInt();
        if (b.getInt() == 0) return out;
        b.getInt();  // the size of the array
        if (count < 0 || count > b.remaining() / 12) throw new IOException("The server's list of shares could not be read");
        int[] name = new int[count], type = new int[count], remark = new int[count];
        for (int i = 0; i < count; i++) {
            name[i] = b.getInt();
            type[i] = b.getInt();
            remark[i] = b.getInt();
        }
        for (int i = 0; i < count; i++) {
            String n = name[i] == 0 ? "" : string(b);
            if (remark[i] != 0) string(b);
            boolean disk = (type[i] & TYPE_MASK) == TYPE_DISK && (type[i] & TYPE_SPECIAL) == 0;
            if (disk && !n.isEmpty() && !n.endsWith("$")) out.add(n);
        }
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    /** A string with its sizes in front, and a zero at its end. */
    private static String string(ByteBuffer b) throws IOException {
        b.getInt();
        b.getInt();
        int chars = b.getInt();
        if (chars < 0 || chars > b.remaining() / 2) throw new IOException("The server's list of shares could not be read");
        byte[] raw = new byte[chars * 2];
        b.get(raw);
        while (b.position() % 4 != 0) b.get();
        String s = new String(raw, StandardCharsets.UTF_16LE);
        int end = s.indexOf('\0');
        return end < 0 ? s : s.substring(0, end);
    }
}
