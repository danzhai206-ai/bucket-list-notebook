package com.example.yaritai;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

// やりたいこと一覧を持ち、変更のたびに JSON ファイルへ保存する
@Component
public class ItemStore {

    private final Path file;
    private final JsonMapper json = JsonMapper.builder().build();
    private final List<Item> items = new ArrayList<>();

    public ItemStore(@Value("${yaritai.data-file:data/items.json}") Path file) {
        this.file = file;
        load();
    }

    public synchronized List<Item> all() {
        return List.copyOf(items);
    }

    // 同じ内容がまだ「やりたいこと」にあれば追加しない（ボタンの2度押し対策）
    public synchronized boolean add(String text) {
        if (items.stream().anyMatch(i -> !i.done() && i.text().equals(text))) {
            return false;
        }
        items.add(new Item(UUID.randomUUID().toString(), text, false, ""));
        save();
        return true;
    }

    public synchronized void markDone(String id, String comment) {
        items.replaceAll(i -> i.id().equals(id) ? new Item(i.id(), i.text(), true, comment) : i);
        save();
    }

    public synchronized void delete(String id) {
        items.removeIf(i -> i.id().equals(id));
        save();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            items.addAll(json.readValue(Files.readString(file), new TypeReference<List<Item>>() {}));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void save() {
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            // いったん別名で書いてから置き換える。書き込み途中で止まってもデータが消えないように
            Path tmp = parent.resolve(file.getFileName() + ".tmp");
            Files.writeString(tmp, json.writeValueAsString(items));
            Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
