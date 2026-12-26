package dev.silverandro.awl.external.vineflower;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.silverandro.awl.Constants;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.HexFormat;

final class VineflowerInstaller {
    private static final URI DOWNLOAD_LOCATION = URI.create("https://awl.silverandro.dev");

    private final Path vineflowerJar;
    private boolean installed = false;

    VineflowerInstaller(Path vineflowerJar) {
        this.vineflowerJar = vineflowerJar;
    }

    void install() throws IOException, InterruptedException {
        if (installed || Files.exists(vineflowerJar)) {
            installed = true;
            return;
        }

        byte[] index = download(DOWNLOAD_LOCATION.resolve("/index.json"));
        byte[] signature = download(DOWNLOAD_LOCATION.resolve("/index.json.sig"));

        try {
            PublicKey key = publicKey();
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(key);
            sig.update(index);
            if (!sig.verify(signature)) {
                throw new SecurityException("Unable to verify index file signature");
            }

            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(new ByteArrayInputStream(index), StandardCharsets.UTF_8)
            ).getAsJsonObject();
            if (root.get("schema").getAsInt() != 1) {
                throw new IllegalArgumentException("Dont know how to read schema of version " + root.get("schema").getAsString());
            }

            Constants.LOG.info("Signature verification passed");

            JsonObject artifact = selectArtifact(root.getAsJsonArray("artifacts"));
            String fileName = artifact.get("fileName").getAsString();
            String expectedHash = artifact.get("hash").getAsString();
            long expectedSize = artifact.get("size").getAsLong();

            Constants.LOG.info("Downloading Vineflower {} from {}", artifact.get("version").getAsString(), fileName);
            byte[] jarBytes = download(DOWNLOAD_LOCATION.resolve("/" + fileName));
            verifyArtifact(jarBytes, fileName, expectedHash, expectedSize);
            writeAtomically(vineflowerJar, jarBytes);
            Constants.LOG.info("Vineflower {} installed at {}", artifact.get("version").getAsString(), vineflowerJar);
            installed = true;
        } catch (NoSuchAlgorithmException | InvalidKeyException | InvalidKeySpecException | SignatureException e) {
            throw new IOException("Unable to verify Vineflower index", e);
        }
    }

    private static JsonObject selectArtifact(JsonArray artifacts) {
        if (artifacts == null || artifacts.isEmpty()) {
            throw new IllegalStateException("Index contains no Vineflower artifacts");
        }

        JsonObject best = null;
        for (JsonElement element : artifacts) {
            JsonObject candidate = element.getAsJsonObject();
            int minimumJava = candidate.has("minimumJava") ? candidate.get("minimumJava").getAsInt() : 0;
            if (Runtime.version().feature() < minimumJava) {
                continue;
            }
            if (best == null || compareVersions(candidate.get("version").getAsString(), best.get("version").getAsString()) > 0) {
                best = candidate;
            }
        }

        if (best == null) {
            throw new IllegalStateException("No Vineflower artifact supports Java " + Runtime.version().feature());
        }
        return best;
    }

    private static int compareVersions(String a, String b) {
        String[] left = a.split("\\.");
        String[] right = b.split("\\.");
        int parts = Math.max(left.length, right.length);
        for (int i = 0; i < parts; i++) {
            int l = i < left.length ? Integer.parseInt(left[i]) : 0;
            int r = i < right.length ? Integer.parseInt(right[i]) : 0;
            if (l != r) {
                return Integer.compare(l, r);
            }
        }
        return 0;
    }

    private static void verifyArtifact(byte[] bytes, String fileName, String expectedHash, long expectedSize)
            throws NoSuchAlgorithmException {
        if (bytes.length != expectedSize) {
            throw new SecurityException("Size mismatch for " + fileName + ": expected " + expectedSize + ", got " + bytes.length);
        }
        String actualHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        if (!actualHash.equalsIgnoreCase(expectedHash)) {
            throw new SecurityException("Hash mismatch for " + fileName + ": expected " + expectedHash + ", got " + actualHash);
        }
    }

    private static void writeAtomically(Path target, byte[] bytes) throws IOException {
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Files.createTempFile(parent, target.getFileName().toString(), ".tmp");
        try {
            Files.write(temp, bytes);
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static PublicKey publicKey() throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        try (var stream = VineflowerInstaller.class.getResourceAsStream("/awl_public.key")) {
            if (stream == null) {
                throw new IOException("Missing /awl_public.key resource");
            }
            return KeyFactory.getInstance("RSA").generatePublic(
                    new X509EncodedKeySpec(stream.readAllBytes())
            );
        }
    }

    private static byte[] download(URI uri) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        HttpResponse<byte[]> response =
                client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Download failed: HTTP " + response.statusCode());
        }
        return response.body();
    }
}
