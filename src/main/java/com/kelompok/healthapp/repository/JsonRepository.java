package com.kelompok.healthapp.repository;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.kelompok.healthapp.exception.StorageException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class JsonRepository<T> implements Repository<T> {

    private final Path file;
    private final Function<T, String> idExtractor;
    private final Type listType;
    private final Gson gson = GsonFactory.create();

    public JsonRepository(String filePath, Class<T> type, Function<T, String> idExtractor) {
        this.file = Paths.get(filePath);
        this.idExtractor = idExtractor;
        this.listType = TypeToken.getParameterized(List.class, type).getType();
    }

    @Override
    public void save(T item) {
        List<T> all = findAll();
        String id = idExtractor.apply(item);
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (idExtractor.apply(all.get(i)).equals(id)) {
                all.set(i, item);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            all.add(item);
        }
        writeAll(all);
    }

    @Override
    public List<T> findAll() {
        if (!Files.exists(file)) {
            return new ArrayList<>();       // file belum ada = belum ada data
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<T> data = gson.fromJson(reader, listType);
            return data == null ? new ArrayList<>() : new ArrayList<>(data);
        } catch (IOException | JsonParseException e) {
            throw new StorageException("Gagal membaca file " + file, e);
        }
    }

    @Override
    public Optional<T> findById(String id) {
        return findAll().stream()
                .filter(item -> idExtractor.apply(item).equals(id))
                .findFirst();
    }

    @Override
    public boolean delete(String id) {
        List<T> all = findAll();
        boolean removed = all.removeIf(item -> idExtractor.apply(item).equals(id));
        if (removed) {
            writeAll(all);
        }
        return removed;
    }

    private void writeAll(List<T> items) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                gson.toJson(items, listType, writer);
            }
        } catch (IOException e) {
            throw new StorageException("Gagal menulis file " + file, e);
        }
    }
}