package com.game1;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.game1.protocol.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Single-process development store. Persist the whole snapshot before acknowledging a write. */
public final class ProfileStore {
    private record Player(long id, String name, int revision, String data, int bestScore) { }
    private final Map<Long, Player> players = new HashMap<>();
    private final Gson gson = new Gson();
    private final Path file;
    private final int itemCount;
    private long nextId = 1;

    public ProfileStore(Path path) throws IOException {
        file = path.toAbsolutePath();
        Files.createDirectories(file.getParent());
        if (Files.exists(file)) {
            var saved = gson.fromJson(Files.readString(file), Player[].class);
            if (saved == null) throw new IOException("Invalid save file");
            for (var p : saved) {
                if (players.putIfAbsent(p.id(), p) != null) throw new IOException("Duplicate player id");
                nextId = Math.max(nextId, p.id() + 1);
            }
        }
        var tables = new cfg.Tables(name -> {
            try (var in = getClass().getResourceAsStream("/json/" + name + ".json")) {
                if (in == null) throw new IOException("Missing table " + name);
                return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        });
        itemCount = tables.getTbItem().getDataList().size();
    }

    public synchronized ProfileResponse login(String name) throws IOException {
        if (name == null || !name.matches("[\\p{L}\\p{N}_-]{1,20}"))
            throw new IllegalArgumentException("Use 1-20 letters, numbers, _ or -");
        for (var p : players.values()) if (p.name().equals(name)) return profile(p);
        var created = new Player(nextId++, name, 0, "", 0);
        return commit(created);
    }

    private Player require(long id) {
        var p = players.get(id);
        if (p == null) throw new IllegalArgumentException("Login required");
        return p;
    }

    public synchronized ProfileResponse read(long id) { return profile(require(id)); }

    public synchronized ProfileResponse save(long id, SaveProfileRequest request) throws IOException {
        var p = require(id);
        if (request.revision() != p.revision()) throw new IllegalArgumentException("Reload before saving");
        if (request.data() == null || request.data().getBytes(StandardCharsets.UTF_8).length > 4096)
            throw new IllegalArgumentException("Save exceeds 4096 bytes");
        return commit(new Player(id, p.name(), p.revision() + 1, request.data(), p.bestScore()));
    }

    public synchronized ProfileResponse score(long id, int score) throws IOException {
        var p = require(id);
        if (score < 0 || score > 1000000) throw new IllegalArgumentException("Score out of range");
        if (score <= p.bestScore()) return profile(p);
        return commit(new Player(id, p.name(), p.revision(), p.data(), score));
    }

    public synchronized LeaderboardResponse ranks(long id) {
        require(id);
        return new LeaderboardResponse(players.values().stream().filter(p -> p.bestScore() > 0)
                .sorted(Comparator.comparingInt(Player::bestScore).reversed().thenComparingLong(Player::id))
                .limit(20).map(p -> new RankEntry(p.name(), p.bestScore())).toList());
    }

    private ProfileResponse profile(Player p) {
        return new ProfileResponse(p.id(), p.name(), p.revision(), p.data(), p.bestScore(), itemCount);
    }

    private ProfileResponse commit(Player p) throws IOException {
        var snapshot = new TreeMap<>(players);
        snapshot.put(p.id(), p);
        var temp = Files.createTempFile(file.getParent(), "players-", ".tmp");
        try {
            Files.writeString(temp, gson.toJson(snapshot.values()));
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        players.put(p.id(), p);
        return profile(p);
    }
}
