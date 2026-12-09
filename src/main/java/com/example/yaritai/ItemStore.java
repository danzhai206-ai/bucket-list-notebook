package com.example.yaritai;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

// やりたいこと一覧を持ち、変更のたびに JSON ファイルへ保存する
@Component
public class ItemStore {

    private static final Logger log = LoggerFactory.getLogger(ItemStore.class);

    private final Path file;
    private final JsonMapper json = JsonMapper.builder().build();
    private List<Item> items = List.of();

    public ItemStore(@Value("${yaritai.data-file:data/items.json}") Path file) {
        this.file = file;
        load();
    }

    public synchronized List<Item> all() {
        return items;
    }

    // 同じ内容がまだ「やりたいこと」にあれば追加しない（ボタンの2度押し対策）
    public synchronized boolean add(String text) {
        if (items.stream().anyMatch(i -> !i.done() && i.text().equals(text))) {
            return false;
        }
        List<Item> next = new ArrayList<>(items);
        next.add(new Item(UUID.randomUUID().toString(), text, false, ""));
        commit(next);
        return true;
    }

    // まだ「やった」になっていない項目が見つかったときだけ true
    public synchronized boolean markDone(String id, String comment) {
        if (items.stream().noneMatch(i -> i.id().equals(id) && !i.done())) {
            return false;
        }
        commit(items.stream()
                .map(i -> i.id().equals(id) ? new Item(i.id(), i.text(), true, comment) : i)
                .toList());
        return true;
    }

    public synchronized void delete(String id) {
        commit(items.stream().filter(i -> !i.id().equals(id)).toList());
    }

    // 保存に成功してから一覧を差し替える。失敗したら画面とファイルの中身がずれないよう元のまま
    private void commit(List<Item> next) {
        save(next);
        items = List.copyOf(next);
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            items = List.copyOf(json.readValue(Files.readString(file), new TypeReference<List<Item>>() {}));
        } catch (JacksonException | MalformedInputException e) {
            // 壊れたファイルで起動できなくならないよう、別名で残して空から始める
            Path broken = file.resolveSibling(file.getFileName() + ".broken");
            log.warn("{} が読めないため {} に移して、空の一覧で始めます", file, broken, e);
            try {
                Files.move(file, broken, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                throw new UncheckedIOException(moveError);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void save(List<Item> list) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            // いったん別名で書いてから置き換える。書き込み途中で止まってもデータが消えないように
            Path tmp = parent.resolve(file.getFileName() + ".tmp");
            Files.writeString(tmp, json.writeValueAsString(list));
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
