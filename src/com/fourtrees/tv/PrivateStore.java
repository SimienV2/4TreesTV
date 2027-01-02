package com.fourtrees.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Connections that belong to this TV alone: the network share and Plex Manager. This file is never
 * written to a settings backup, and a restore never touches it. Secrets are encrypted with a key that
 * stays in the Android Keystore.
 */
final class PrivateStore {
    static final String PREFS = "private_tv";
    private static final String KEY_ALIAS = "fourtrees_private";

    private PrivateStore() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String get(Context c, String key) {
        return prefs(c).getString(key, "");
    }

    static void putSecret(Context c, String key, String value) throws Exception {
        if (value == null || value.isEmpty()) {
            prefs(c).edit().remove(key).apply();
            return;
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey());
        byte[] iv = cipher.getIV();
        byte[] enc = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        byte[] out = new byte[1 + iv.length + enc.length];
        out[0] = (byte) iv.length;
        System.arraycopy(iv, 0, out, 1, iv.length);
        System.arraycopy(enc, 0, out, 1 + iv.length, enc.length);
        prefs(c).edit().putString(key, Base64.encodeToString(out, Base64.NO_WRAP)).apply();
    }

    /** The stored secret, or "" when there is none or it can't be read any more. */
    static String getSecret(Context c, String key) {
        String s = get(c, key);
        if (s.isEmpty()) return "";
        try {
            byte[] all = Base64.decode(s, Base64.NO_WRAP);
            int n = all[0];
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, all, 1, n));
            return new String(cipher.doFinal(Arrays.copyOfRange(all, 1 + n, all.length)), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return "";
        }
    }

    private static synchronized SecretKey secretKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        java.security.Key k = ks.getKey(KEY_ALIAS, null);
        if (k instanceof SecretKey) return (SecretKey) k;
        KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return gen.generateKey();
    }
}
