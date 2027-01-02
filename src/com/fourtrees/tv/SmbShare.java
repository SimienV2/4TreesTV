package com.fourtrees.tv;

import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.FileAttributes;
import com.hierynomus.msfscc.fileinformation.FileIdBothDirectoryInformation;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.SmbConfig;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;
import com.hierynomus.smbj.share.Share;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Small files in one folder on a network share (SMB 2 and 3), through the smbj library. */
final class SmbShare {
    private static final int MAX_BYTES = 20 * 1024 * 1024;

    private final String host;
    private final String share;
    private final String folder;
    private final String user;
    private final String password;

    /**
     * @param path the share, and optionally folders inside it, such as {@code backups/tv}
     * @param user empty for a guest, and may hold a domain, such as {@code HOME\name}
     */
    SmbShare(String host, String path, String user, String password) {
        this.host = cleanHost(host);
        String p = cleanPath(path);
        int slash = p.indexOf('\\');
        this.share = slash < 0 ? p : p.substring(0, slash);
        this.folder = slash < 0 ? "" : p.substring(slash + 1);
        this.user = user == null ? "" : user.trim();
        this.password = password == null ? "" : password;
    }

    static String cleanHost(String host) {
        String h = host == null ? "" : host.trim();
        if (h.toLowerCase(Locale.US).startsWith("smb:")) h = h.substring(4);
        h = h.replace('\\', '/');
        while (h.startsWith("/")) h = h.substring(1);
        int slash = h.indexOf('/');
        return slash < 0 ? h : h.substring(0, slash);
    }

    static String cleanPath(String path) {
        StringBuilder sb = new StringBuilder();
        for (String part : (path == null ? "" : path).replace('\\', '/').split("/")) {
            String s = part.trim();
            if (s.isEmpty() || ".".equals(s) || "..".equals(s)) continue;
            if (sb.length() > 0) sb.append('\\');
            sb.append(s);
        }
        return sb.toString();
    }

    private interface Work<T> {
        T run(DiskShare disk) throws IOException;
    }

    private interface SessionWork<T> {
        T run(Session session) throws IOException;
    }

    private <T> T with(Work<T> work) throws IOException {
        return signedIn(session -> {
            try (Share s = session.connectShare(share)) {
                if (!(s instanceof DiskShare)) throw new IOException("Not a file share: " + share);
                return work.run((DiskShare) s);
            }
        });
    }

    private <T> T signedIn(SessionWork<T> work) throws IOException {
        SmbConfig config = SmbConfig.builder()
                .withTimeout(15, TimeUnit.SECONDS)
                .withSoTimeout(20, TimeUnit.SECONDS)
                .build();
        try (SMBClient client = new SMBClient(config); Connection connection = client.connect(host)) {
            return work.run(connection.authenticate(credentials()));
        }
    }

    private AuthenticationContext credentials() {
        if (user.isEmpty()) return AuthenticationContext.guest();
        int slash = Math.max(user.indexOf('\\'), user.indexOf('/'));
        String domain = slash > 0 ? user.substring(0, slash) : "";
        return new AuthenticationContext(user.substring(slash + 1), password.toCharArray(), domain);
    }

    private String inFolder(String name) {
        return folder.isEmpty() ? name : folder + "\\" + name;
    }

    /** The .json files in the folder, newest name first. */
    List<String> listJson() throws IOException {
        return with(disk -> {
            List<String> out = new ArrayList<>();
            if (!folder.isEmpty() && !disk.folderExists(folder)) return out;
            for (FileIdBothDirectoryInformation f : disk.list(folder)) {
                boolean dir = (f.getFileAttributes() & FileAttributes.FILE_ATTRIBUTE_DIRECTORY.getValue()) != 0;
                if (!dir && f.getFileName().toLowerCase(Locale.US).endsWith(".json")) out.add(f.getFileName());
            }
            Collections.sort(out, Collections.reverseOrder());
            return out;
        });
    }

    /** The shares on the server, or the folders in the folder that this was made for. */
    List<String> listFolders() throws IOException {
        if (share.isEmpty()) return signedIn(ShareList::read);
        return with(disk -> {
            List<String> out = new ArrayList<>();
            for (FileIdBothDirectoryInformation f : disk.list(folder)) {
                long a = f.getFileAttributes();
                String n = f.getFileName();
                boolean hidden = (a & (FileAttributes.FILE_ATTRIBUTE_HIDDEN.getValue()
                        | FileAttributes.FILE_ATTRIBUTE_SYSTEM.getValue())) != 0;
                if ((a & FileAttributes.FILE_ATTRIBUTE_DIRECTORY.getValue()) == 0 || hidden || n.startsWith(".")) continue;
                out.add(n);
            }
            Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
            return out;
        });
    }

    void makeFolder(String name) throws IOException {
        with(disk -> {
            if (!disk.folderExists(inFolder(name))) disk.mkdir(inFolder(name));
            return null;
        });
    }

    byte[] read(String name) throws IOException {
        return with(disk -> {
            try (File f = disk.openFile(inFolder(name), EnumSet.of(AccessMask.GENERIC_READ), null,
                    EnumSet.of(SMB2ShareAccess.FILE_SHARE_READ), SMB2CreateDisposition.FILE_OPEN, null);
                 InputStream in = f.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_BYTES) throw new IOException("The file is too large.");
                }
                return out.toByteArray();
            }
        });
    }

    /** Writes the file under another name first, so a broken connection never leaves half a backup. */
    void write(String name, byte[] bytes) throws IOException {
        with(disk -> {
            if (!folder.isEmpty()) {
                StringBuilder path = new StringBuilder();
                for (String part : folder.split("\\\\")) {
                    if (path.length() > 0) path.append('\\');
                    path.append(part);
                    if (!disk.folderExists(path.toString())) disk.mkdir(path.toString());
                }
            }
            String part = inFolder(name + ".part");
            try (File f = disk.openFile(part, EnumSet.of(AccessMask.GENERIC_WRITE, AccessMask.DELETE), null,
                    EnumSet.noneOf(SMB2ShareAccess.class), SMB2CreateDisposition.FILE_OVERWRITE_IF, null)) {
                try (OutputStream out = f.getOutputStream()) {
                    out.write(bytes);
                }
                f.rename(inFolder(name), true);
            }
            return null;
        });
    }

    /** Writes and deletes a tiny file, so a share that can only be read is found out now. */
    void test() throws IOException {
        String name = "4TreesTV-test.json";
        write(name, "{}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        with(disk -> {
            disk.rm(inFolder(name));
            return null;
        });
    }
}
