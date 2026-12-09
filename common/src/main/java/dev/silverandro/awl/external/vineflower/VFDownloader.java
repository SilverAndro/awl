package dev.silverandro.awl.external.vineflower;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;

public final class VFDownloader {
    private VFDownloader() {}

    private static final File jar = new File("awl_external_libs/vineflower.jar");
    private static final URI location = URI.create("https://awl.silverandro.dev");

    private static boolean alreadyDownloaded() {
        return jar.exists();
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

    public static void downloadVineflower() throws IOException, InterruptedException, NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException, SignatureException {
        if (alreadyDownloaded()) return;

        byte[] index = download(location.resolve("/index.json"));
        byte[] signature = download(location.resolve("/index.json.sig"));

        PublicKey key = KeyFactory.getInstance("RSA").generatePublic(
                new X509EncodedKeySpec(
                        VFDownloader.class.getResourceAsStream("/awl_public.key").readAllBytes()
                )
        );

        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(key);
        sig.update(index);
        if (sig.verify(signature)) {
            System.out.println("Signature verification passed");
            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(new ByteArrayInputStream(index), StandardCharsets.UTF_8)
            ).getAsJsonObject();

            if (root.get("schema").getAsInt() != 1) {
                throw new IllegalArgumentException("Dont know how to read schema of version " + root.get("schema").getAsString());
            }
        } else {
            throw new SecurityException("Unable to verify index file signature");
        }
    }
}
