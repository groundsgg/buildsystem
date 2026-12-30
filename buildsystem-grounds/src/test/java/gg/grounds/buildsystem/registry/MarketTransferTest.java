/*
 * Copyright (c) 2026, Grounds
 * Copyright (c) 2018-2026, Thomas Meaney
 * Copyright (c) contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package gg.grounds.buildsystem.registry;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.luben.zstd.ZstdOutputStream;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gg.grounds.buildsystem.world.WorldArchive;
import gg.grounds.cinematic.asset.SceneValidator;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

class MarketTransferTest {
    private static final String SCENE = "cinematics/scenes/market.json";
    private static final String MANIFEST = "grounds/derived-manifest.json";
    private static final String ADDRESS = "lobby/market";
    private static final TokenSource AUTH = () -> "test";

    @TempDir
    Path tmp;

    private final List<String> versions = new ArrayList<>();
    private byte[] upload;
    private String base;
    private String bundleDigest;

    @Test
    @Timeout(30)
    void rejectedSceneKeepsThePublishedMarketAvailableForPullAndReExport() throws Exception {
        // Same 0.8.0 example used by the Paper editor and Maps derivation tests.
        Path world = tmp.resolve("world");
        Files.createDirectories(world.resolve(SCENE).getParent());
        try (var source = Objects.requireNonNull(getClass().getResourceAsStream("/" + SCENE))) {
            Files.copy(source, world.resolve(SCENE));
        }
        byte[] original = Files.readAllBytes(world.resolve(SCENE));
        Files.writeString(world.resolve("level.dat"), "level");
        Files.createDirectories(world.resolve("grounds"));
        Files.writeString(world.resolve(MANIFEST), "stale");
        var first = WorldArchive.pack(world, tmp.resolve("source.tar.zst"));

        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
        server.createContext("/", this::handle);
        server.start();
        try {
            var client = new RegistryClient(base, base + "/token", "id", "secret");
            var published = client.push(AUTH, ADDRESS, first.file(), first.sha256(), first.sizeBytes(), null, null);
            assertEquals(1, published.version());
            assertNotEquals(first.sha256(), published.bundleSha256());
            assertArrayEquals(
                    original, Files.readAllBytes(tmp.resolve("upload-1").resolve(SCENE)));

            Files.writeString(
                    world.resolve(SCENE),
                    Files.readString(world.resolve(SCENE)).replace("\"actor\": \"guard\"", "\"actor\": \"absent\""));
            var invalid = WorldArchive.pack(world, tmp.resolve("invalid.tar.zst"));
            var error = assertThrows(
                    RegistryException.class,
                    () -> client.push(AUTH, ADDRESS, invalid.file(), invalid.sha256(), invalid.sizeBytes(), 1, null));
            for (String detail : List.of("v2", "CINEMATIC", SCENE, "UNKNOWN_REFERENCE", "$.audio[1].actor"))
                assertTrue(error.getMessage().contains(detail), error.getMessage());

            var resolver = new MapPullResolver();
            var latest = resolver.resolveVersion(client, AUTH, base, ADDRESS, null);
            assertEquals(published.version(), latest.version());
            assertEquals(published.bundleSha256(), latest.bundleSha256());
            assertThrows(RegistryException.class, () -> resolver.resolveVersion(client, AUTH, base, ADDRESS, 2));
            Path download = tmp.resolve("pull.tar.zst");
            resolver.download(latest.bundleUrl(), latest.bundleSha256(), download);
            Path restored = tmp.resolve("restored");
            WorldArchive.unpack(download, restored);
            assertFalse(Files.exists(restored.resolve(MANIFEST)));
            assertArrayEquals(original, Files.readAllBytes(restored.resolve(SCENE)));
            var exported = WorldArchive.pack(restored, tmp.resolve("reexport.tar.zst"));
            assertEquals(first.sha256(), exported.sha256());
            Path check = tmp.resolve("check");
            WorldArchive.unpack(exported.file(), check);
            assertArrayEquals(original, Files.readAllBytes(check.resolve(SCENE)));
        } finally {
            server.stop(0);
        }
    }

    /** Local registry and CDN. Validate the received upload with the same library as Maps. */
    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String reply;
            if (path.endsWith("/uploads")) {
                reply = "{\"uploadId\":\"test\",\"url\":\"" + base + "/upload\"}";
            } else if (path.equals("/upload")) {
                upload = exchange.getRequestBody().readAllBytes();
                exchange.sendResponseHeaders(200, -1);
                return;
            } else if (path.endsWith("/versions") && exchange.getRequestMethod().equals("POST")) {
                var commit = JsonParser.parseString(
                                new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8))
                        .getAsJsonObject();
                byte[] archive = Objects.requireNonNull(upload);
                upload = null;
                if (!commit.get("derive").getAsBoolean()
                        || !digest(archive).equals(commit.get("sourceSha256").getAsString())) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }
                int version = versions.size() + 1;
                Path unpacked = tmp.resolve("upload-" + version);
                WorldArchive.unpack(Files.write(tmp.resolve("incoming.tar.zst"), archive), unpacked);
                versions.add(derive(unpacked, version));
                reply = "{\"state\":\"DRAFT\",\"version\":" + version + "}";
            } else if (path.endsWith("/versions")) {
                reply = "[" + String.join(",", versions) + "]";
            } else if (path.matches(".*/versions/[0-9]+")) {
                reply = versions.get(Integer.parseInt(path.substring(path.lastIndexOf('/') + 1)) - 1);
            } else if (bundleDigest != null && path.equals("/" + BundleRef.bundleKey(bundleDigest))) {
                Path bundle = tmp.resolve("published.tar.zst");
                exchange.sendResponseHeaders(200, Files.size(bundle));
                Files.copy(bundle, exchange.getResponseBody());
                return;
            } else {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] json = reply.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.length);
            exchange.getResponseBody().write(json);
        }
    }

    private String derive(Path unpacked, int version) throws IOException {
        var problem = new SceneValidator()
                .validate("market", Files.readString(unpacked.resolve(SCENE)))
                .getProblem();
        if (problem != null) return """
          {"version":%d,"state":"DERIVE_FAILED","scene":{"status":"INVALID","problems":[
            {"code":"CINEMATIC","path":"%s","message":"Invalid cinematic scene (%s at %s)"}]}}
          """.formatted(version, SCENE, problem.getCode(), problem.getPath());
        Path bundle = tmp.resolve("published.tar.zst");
        try (var tar = new TarArchiveOutputStream(new ZstdOutputStream(Files.newOutputStream(bundle)))) {
            for (String name : List.of("level.dat", SCENE, MANIFEST)) {
                byte[] data = name.equals(MANIFEST)
                        ? "{}".getBytes(StandardCharsets.UTF_8)
                        : Files.readAllBytes(unpacked.resolve(name));
                var entry = new TarArchiveEntry(name);
                entry.setSize(data.length);
                tar.putArchiveEntry(entry);
                tar.write(data);
                tar.closeArchiveEntry();
            }
        }
        bundleDigest = digest(Files.readAllBytes(bundle));
        return """
            {"version":%d,"state":"PUBLISHED","bundleSha256":"%s","sizeBytes":%d,
             "preparation":{"stage":"READY","lightFormat":2}}
            """.formatted(version, bundleDigest, Files.size(bundle));
    }

    private static String digest(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }
}
