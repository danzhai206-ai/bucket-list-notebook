package com.example.yaritai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ItemStoreTest {

    @Test
    void 保存した内容が読み込み直しても残る(@TempDir Path dir) {
        Path file = dir.resolve("items.json");
        ItemStore store = new ItemStore(file);
        store.add("散歩する");
        store.add("パンを焼く");
        store.markDone(store.all().get(0).id(), "楽しかった");
        store.delete(store.all().get(1).id());

        List<Item> reloaded = new ItemStore(file).all();

        assertEquals(1, reloaded.size());
        assertEquals("散歩する", reloaded.get(0).text());
        assertTrue(reloaded.get(0).done());
        assertEquals("楽しかった", reloaded.get(0).comment());
    }

    @Test
    void 同じやりたいことは2回追加されない(@TempDir Path dir) {
        ItemStore store = new ItemStore(dir.resolve("items.json"));
        assertTrue(store.add("散歩する"));
        assertFalse(store.add("散歩する"));
        assertEquals(1, store.all().size());
    }

    @Test
    void 感想が無い保存データも読み込める(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("items.json");
        Files.writeString(file, "[{\"id\":\"x\",\"text\":\"散歩する\",\"done\":true}]");
        assertEquals("", new ItemStore(file).all().get(0).comment());
    }
}
