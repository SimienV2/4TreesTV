package com.fourtrees.tv;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * One JSON call to a server on the home network, over plain HTTP. Android blocks plain HTTP for the
 * whole app by default, and that stays so: this class only talks to private home network addresses.
 */
final class LanHttp {
    private static final int MAX_BYTES = 1024 * 1024;

    static final class Reply {
        final int status;
        final JSONObject body;
        /** This TV's own address on the way to the server. */
        String localAddress = "";

        Reply(int status, JSONObject body) {
            this.status = status;
            this.body = body;
        }
    }

    private LanHttp() {}

    static Reply call(String host, int port, String method, String path, String bearer, JSONObject body) throws IOException {
        InetAddress addr = InetAddress.getByName(host);
        if (!isHomeNetwork(addr)) throw new IOException("Not a home network address.");
        byte[] data = body == null ? new byte[0] : body.toString().getBytes(StandardCharsets.UTF_8);
        StringBuilder head = new StringBuilder();
        head.append(method).append(' ').append(path).append(" HTTP/1.0\r\n")
                .append("Host: ").append(host).append(':').append(port).append("\r\n")
                .append("Accept: application/json\r\nConnection: close\r\n");
        if (bearer != null) head.append("Authorization: Bearer ").append(bearer).append("\r\n");
        if (body != null) {
            head.append("Content-Type: application/json\r\nContent-Length: ").append(data.length).append("\r\n");
        }
        head.append("\r\n");
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(addr, port), 6000);
            s.setSoTimeout(10000);
            ByteArrayOutputStream req = new ByteArrayOutputStream();
            req.write(head.toString().getBytes(StandardCharsets.US_ASCII));
            req.write(data);
            s.getOutputStream().write(req.toByteArray());
            s.getOutputStream().flush();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            InputStream in = s.getInputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES) throw new IOException("The answer is too large.");
            }
            Reply r = parse(out.toByteArray());
            r.localAddress = s.getLocalAddress().getHostAddress();
            return r;
        }
    }

    static Reply parse(byte[] raw) throws IOException {
        String text = new String(raw, StandardCharsets.UTF_8);
        int end = text.indexOf("\r\n\r\n");
        String[] first = text.split("\r\n", 2)[0].split(" ");
        if (end < 0 || first.length < 2 || !first[0].startsWith("HTTP/")) throw new IOException("This is not Plex Manager.");
        try {
            String json = text.substring(end + 4).trim();
            return new Reply(Integer.parseInt(first[1]), json.startsWith("{") ? new JSONObject(json) : new JSONObject());
        } catch (Exception e) {
            throw new IOException("This is not Plex Manager.");
        }
    }

    private static boolean isHomeNetwork(InetAddress a) {
        byte[] b = a.getAddress();
        boolean uniqueLocalV6 = b.length == 16 && (b[0] & 0xFE) == 0xFC;
        return a.isSiteLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress() || uniqueLocalV6;
    }
}
