package com.bernzy;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;

import okhttp3.Dns;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.dnsoverhttps.DnsOverHttps;
import okio.BufferedSink;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLException;

final class BernzyLicenseClient {
    // Endpoint armazenado em bytes XOR para não ficar visível como texto puro no APK.
    private static final String VALIDATE_URL = decodeEndpoint(new byte[]{
            (byte)0x32,(byte)0x2e,(byte)0x2e,(byte)0x2a,(byte)0x29,(byte)0x60,(byte)0x75,(byte)0x75,
            (byte)0x38,(byte)0x3f,(byte)0x28,(byte)0x34,(byte)0x20,(byte)0x23,(byte)0x3e,(byte)0x3b,
            (byte)0x29,(byte)0x32,(byte)0x77,(byte)0x23,(byte)0x2b,(byte)0x2e,(byte)0x31,(byte)0x3e,
            (byte)0x20,(byte)0x69,(byte)0x63,(byte)0x74,(byte)0x37,(byte)0x3b,(byte)0x34,(byte)0x2f,
            (byte)0x29,(byte)0x74,(byte)0x29,(byte)0x2a,(byte)0x3b,(byte)0x39,(byte)0x3f,(byte)0x75,
            (byte)0x3b,(byte)0x2a,(byte)0x33,(byte)0x75,(byte)0x38,(byte)0x3f,(byte)0x28,(byte)0x34,
            (byte)0x20,(byte)0x23,(byte)0x75,(byte)0x2c,(byte)0x3b,(byte)0x36,(byte)0x33,(byte)0x3e,
            (byte)0x3b,(byte)0x2e,(byte)0x3f
    }, (byte)0x5a);

    private static String decodeEndpoint(byte[] value, byte key) {
        byte[] decoded = new byte[value.length];
        for (int i = 0; i < value.length; i++) decoded[i] = (byte) (value[i] ^ key);
        return new String(decoded, java.nio.charset.StandardCharsets.UTF_8);
    }
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json");
    private static final int CONNECT_TIMEOUT_SECONDS = 15;
    private static final int READ_TIMEOUT_SECONDS = 15;
    private static final OkHttpClient HTTP_CLIENT = createHttpClient();

    private BernzyLicenseClient() {}

    private static boolean isOfficialEndpoint() {
        try {
            HttpUrl endpoint = HttpUrl.get(VALIDATE_URL);
            return "https".equalsIgnoreCase(endpoint.scheme())
                    && "bernzydash-yqtkdz39.manus.space".equalsIgnoreCase(endpoint.host())
                    && "/api/bernzy/validate".equals(endpoint.encodedPath());
        } catch (Exception ignored) {
            return false;
        }
    }

    private static OkHttpClient createHttpClient() {
        try {
            OkHttpClient bootstrapClient = new OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .build();

            final Dns googleDoh = new DnsOverHttps.Builder()
                    .client(bootstrapClient)
                    .url(HttpUrl.get("https://dns.google/dns-query"))
                    .bootstrapDnsHosts(
                            InetAddress.getByAddress(new byte[]{8, 8, 8, 8}),
                            InetAddress.getByAddress(new byte[]{8, 8, 4, 4}))
                    .build();

            final Dns cloudflareDoh = new DnsOverHttps.Builder()
                    .client(bootstrapClient)
                    .url(HttpUrl.get("https://cloudflare-dns.com/dns-query"))
                    .bootstrapDnsHosts(
                            InetAddress.getByAddress(new byte[]{1, 1, 1, 1}),
                            InetAddress.getByAddress(new byte[]{1, 0, 0, 1}))
                    .build();

            Dns systemThenDoh = new Dns() {
                @Override
                public List<InetAddress> lookup(String hostname) throws UnknownHostException {
                    try {
                        return Dns.SYSTEM.lookup(hostname);
                    } catch (UnknownHostException systemFailure) {
                        try {
                            return googleDoh.lookup(hostname);
                        } catch (UnknownHostException googleFailure) {
                            try {
                                return cloudflareDoh.lookup(hostname);
                            } catch (UnknownHostException cloudflareFailure) {
                                systemFailure.addSuppressed(googleFailure);
                                systemFailure.addSuppressed(cloudflareFailure);
                                throw systemFailure;
                            }
                        }
                    }
                }
            };

            return new OkHttpClient.Builder()
                    .dns(systemThenDoh)
                    .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();
        } catch (Exception ignored) {
            // If DoH setup is unavailable, retain the Android system resolver as a fallback.
            return new OkHttpClient.Builder()
                    .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();
        }
    }

    private static boolean hasTrustedSignature(Context context) {
        final String[] expectedSha256 = {
                "580cf3fbd325f72215afd440340b5df2367002a58657bcd7573e20e5eb95cc05",
                "ce5480cd9048fd4d74d7ed5a1f8d830503115351ccceb08c6a787856886af273",
                "7fe965d9bda5c7ee39e96c2ae519f265b40d68cba7870a4aa0ffca869ada8db6",
                "34e6276fdbc012f45b952ac833059f67e1a3164e994795df0efd5232781498a0",
                "960cd604f1d7386470036b1cc45ba9c5b7d9b9f8fce13da6c554eb45b0b1e956",
                "6fc5b67214b012e879e002670da14a047e870e0aa5f20a4a6f287d12ad170b23",
                "6ad01146e936d83add99abeb8dade06619f417f3eff87238ec8bd34503425b7f"
        };
        try {
            android.content.pm.PackageManager pm = context.getPackageManager();
            android.content.pm.Signature[] signatures;
            if (Build.VERSION.SDK_INT >= 28) {
                android.content.pm.PackageInfo info = pm.getPackageInfo(
                        context.getPackageName(),
                        android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES);
                signatures = info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners();
            } else {
                android.content.pm.PackageInfo info = pm.getPackageInfo(
                        context.getPackageName(),
                        android.content.pm.PackageManager.GET_SIGNATURES);
                signatures = info.signatures;
            }
            if (signatures == null) return false;
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            for (android.content.pm.Signature signature : signatures) {
                byte[] hash = digest.digest(signature.toByteArray());
                StringBuilder hex = new StringBuilder(hash.length * 2);
                for (byte value : hash) {
                    hex.append(String.format(java.util.Locale.US, "%02x", value & 0xff));
                }
                for (String expected : expectedSha256) {
                    if (expected.equalsIgnoreCase(hex.toString())) return true;
                }
            }
        } catch (Exception ignored) {
            return false;
        }
        return false;
    }

    static Result validate(Context context, String key) {
        if (!isOfficialEndpoint()) {
            return Result.failure("endpoint_mismatch", "Endpoint de validação não autorizado.");
        }
        if (BuildConfig.REQUIRE_OFFICIAL_SIGNATURE && !hasTrustedSignature(context)) {
            return Result.failure("signature_mismatch", "Assinatura do app não reconhecida.");
        }
        try {
            JSONObject payload = new JSONObject();
            payload.put("key", key);
            payload.put("deviceId", getStableDeviceId(context));
            payload.put("deviceName", getDeviceName());
            payload.put("appVersion", getAppVersion(context));
            payload.put("appId", context.getPackageName());

            final byte[] requestBytes = payload.toString().getBytes("UTF-8");
            RequestBody requestBody = new RequestBody() {
                @Override
                public MediaType contentType() {
                    return JSON_MEDIA_TYPE;
                }

                @Override
                public long contentLength() {
                    return requestBytes.length;
                }

                @Override
                public void writeTo(BufferedSink sink) throws IOException {
                    sink.write(requestBytes);
                }
            };

            Request request = new Request.Builder()
                    .url(VALIDATE_URL)
                    .post(requestBody)
                    .header("Accept", "application/json")
                    .header("Cache-Control", "no-store")
                    .build();

            try (Response response = HTTP_CLIENT.newCall(request).execute()) {
                int statusCode = response.code();
                ResponseBody responseBody = response.body();
                String responseText = responseBody == null ? "" : responseBody.string();
                if (responseText.trim().isEmpty()) {
                    return Result.failure("empty_response",
                            "O servidor respondeu HTTP " + statusCode + ", mas não enviou conteúdo.");
                }

                final JSONObject responseJson;
                try {
                    responseJson = new JSONObject(responseText);
                } catch (JSONException invalidJson) {
                    return Result.failure("invalid_response",
                            "O servidor respondeu fora do formato JSON esperado (HTTP " + statusCode + ").");
                }

                boolean approved;
                if (responseJson.has("ok")) {
                    approved = responseJson.optBoolean("ok", false);
                } else {
                    approved = responseJson.optBoolean("valid", false)
                            && "active".equalsIgnoreCase(responseJson.optString("status", ""));
                }
                approved = approved && statusCode >= 200 && statusCode < 300;
                String expiresAt = responseJson.optString("expiresAt", "");
                if (expiresAt.isEmpty()) {
                    JSONObject account = responseJson.optJSONObject("account");
                    if (account != null) expiresAt = account.optString("expiresAt", "");
                }
                if (approved && !isAcceptableExpiry(expiresAt)) {
                    return Result.failure("invalid_expiry",
                            "O servidor não informou uma validade de licença válida.");
                }

                return new Result(
                        approved,
                        responseJson.optString("reason", ""),
                        responseJson.optString("title", ""),
                        responseJson.optString("message", ""),
                        responseJson.optString("joinUrl", ""),
                        responseJson.optString("joinLabel", ""),
                        expiresAt
                );
            }
        } catch (UnknownHostException e) {
            return Result.failure("dns_error",
                    "Não foi possível resolver o domínio pelos DNS do aparelho nem pelo fallback DNS-over-HTTPS.");
        } catch (SocketTimeoutException e) {
            return Result.failure("timeout",
                    "O servidor demorou para responder. Tente novamente em alguns instantes.");
        } catch (SSLException e) {
            return Result.failure("tls_error",
                    "Falha na conexão HTTPS/TLS. Confira a data e a hora do aparelho e tente novamente.");
        } catch (JSONException e) {
            return Result.failure("json_error", "Falha ao preparar os dados da validação.");
        } catch (IOException e) {
            return Result.failure("connection_error",
                    "Falha de comunicação com o servidor (" + e.getClass().getSimpleName() + ").");
        } catch (Exception e) {
            return Result.failure("connection_error",
                    "Falha técnica de validação (" + e.getClass().getSimpleName() + ").");
        }
    }

    private static boolean isAcceptableExpiry(String value) {
        if (value == null || value.trim().isEmpty()) return false;
        long expiry = parseExpiryMillis(value.trim());
        long now = System.currentTimeMillis();
        // Rejeita expiração no passado, overflow e datas artificiais muito distantes.
        long maximum = now + TimeUnit.DAYS.toMillis(3650L);
        return expiry > now && expiry <= maximum;
    }

    private static long parseExpiryMillis(String value) {
        try {
            long timestamp = Long.parseLong(value);
            if (timestamp < 100000000000L) {
                if (timestamp > Long.MAX_VALUE / 1000L) return -1L;
                timestamp *= 1000L;
            }
            return timestamp;
        } catch (NumberFormatException ignored) {
            // Continue with the supported ISO/date formats.
        }

        String normalized = value;
        if (normalized.matches(".*[+-]\\d{2}:\\d{2}$")) {
            int colon = normalized.length() - 3;
            normalized = normalized.substring(0, colon) + normalized.substring(colon + 1);
        }
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                "yyyy-MM-dd'T'HH:mm:ssZ",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
        };
        for (String pattern : patterns) {
            try {
                java.text.SimpleDateFormat parser = new java.text.SimpleDateFormat(
                        pattern, java.util.Locale.US);
                parser.setLenient(false);
                if (pattern.endsWith("'Z'")) {
                    parser.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                }
                java.util.Date parsed = parser.parse(normalized);
                if (parsed != null) return parsed.getTime();
            } catch (java.text.ParseException ignored) {
                // Try the next supported representation.
            }
        }
        return -1L;
    }

    private static String getStableDeviceId(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                "BERNZY_LICENSE", Context.MODE_PRIVATE);
        String savedId = preferences.getString("device_id", "");
        if (!savedId.isEmpty()) {
            return savedId;
        }

        String deviceId = Settings.Secure.getString(
                context.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (deviceId == null || deviceId.trim().isEmpty()
                || "9774d56d682e549c".equalsIgnoreCase(deviceId)) {
            deviceId = UUID.randomUUID().toString();
        }
        preferences.edit().putString("device_id", deviceId).apply();
        return deviceId;
    }

    private static String getDeviceName() {
        String manufacturer = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
        String model = Build.MODEL == null ? "Android" : Build.MODEL.trim();
        if (manufacturer.isEmpty()) {
            return model;
        }
        return manufacturer + " " + model;
    }

    private static String getAppVersion(Context context) {
        try {
            String version = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).versionName;
            if (version != null && !version.trim().isEmpty()) {
                return version;
            }
        } catch (Exception ignored) {
            // Fall back to the version declared for this build.
        }
        return BuildConfig.VERSION_NAME;
    }

    static final class Result {
        final boolean approved;
        final String reason;
        final String title;
        final String message;
        final String joinUrl;
        final String joinLabel;
        final String expiresAt;

        Result(boolean approved, String reason, String title, String message,
               String joinUrl, String joinLabel, String expiresAt) {
            this.approved = approved;
            this.reason = reason;
            this.title = title;
            this.message = message;
            this.joinUrl = joinUrl;
            this.joinLabel = joinLabel;
            this.expiresAt = expiresAt;
        }

        static Result failure(String reason, String message) {
            return new Result(false, reason, "", message, "", "", "");
        }
    }
}
