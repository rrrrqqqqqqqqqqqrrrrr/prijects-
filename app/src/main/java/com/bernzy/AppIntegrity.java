package com.bernzy;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.cert.Certificate;
import java.util.Enumeration;
import java.util.Locale;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class AppIntegrity {
    private static final String EXPECTED_CERT_SHA256 =
            "6AD01146E936D83ADD99ABEB8DADE06619F417F3EFF87238EC8BD34503425B7F";
    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    private AppIntegrity() { }

    public static boolean hasTrustedSignature(Context context) {
        if (context == null || !"com.bernzy".equals(context.getPackageName())) {
            return false;
        }

        try {
            PackageManager packageManager = context.getPackageManager();
            PackageInfo packageInfo;
            Signature[] signatures;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo = packageManager.getPackageInfo(
                        context.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
                if (packageInfo.signingInfo == null) return false;
                signatures = packageInfo.signingInfo.getApkContentsSigners();
            } else {
                packageInfo = packageManager.getPackageInfo(
                        context.getPackageName(), PackageManager.GET_SIGNATURES);
                signatures = packageInfo.signatures;
            }

            if (signatures == null || signatures.length != 1 || signatures[0] == null) {
                return false;
            }
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(signatures[0].toByteArray());
            if (!EXPECTED_CERT_SHA256.equals(toHex(digest))) return false;
            return verifyInstalledArchive(context);
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean verifyInstalledArchive(Context context) throws Exception {
        String apkPath = context.getApplicationInfo().sourceDir;
        if (apkPath == null || apkPath.length() == 0) return false;

        boolean foundSignedContent = false;
        try (JarFile apk = new JarFile(apkPath, true)) {
            Enumeration<JarEntry> entries = apk.entries();
            byte[] buffer = new byte[8192];
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName().toUpperCase(Locale.ROOT);
                if (entry.isDirectory() || entryName.startsWith("META-INF/")) continue;

                try (InputStream input = apk.getInputStream(entry)) {
                    while (input.read(buffer) != -1) { }
                }

                Certificate[] certificates = entry.getCertificates();
                if (certificates == null || certificates.length == 0) return false;
                boolean trustedSignerFound = false;
                for (Certificate certificate : certificates) {
                    if (certificate == null) continue;
                    byte[] certificateDigest = MessageDigest.getInstance("SHA-256")
                            .digest(certificate.getEncoded());
                    if (EXPECTED_CERT_SHA256.equals(toHex(certificateDigest))) {
                        trustedSignerFound = true;
                        break;
                    }
                }
                if (!trustedSignerFound) return false;
                foundSignedContent = true;
            }
        }
        return foundSignedContent;
    }

    private static String toHex(byte[] bytes) {
        char[] output = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            output[i * 2] = HEX[value >>> 4];
            output[i * 2 + 1] = HEX[value & 0x0F];
        }
        return new String(output);
    }
}
