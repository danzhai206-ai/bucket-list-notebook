package com.example.yaritai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void 見つからない項目はやったにならない(@TempDir Path dir) {
        ItemStore store = new ItemStore(dir.resolve("items.json"));
        assertFalse(store.markDone("no-such-id", ""));
    }

    @Test
    void 壊れた保存ファイルがあっても起動でき元のファイルは残る(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("items.json");
        Files.writeString(file, "[{");
        assertTrue(new ItemStore(file).all().isEmpty());
        assertTrue(Files.exists(dir.resolve("items.json.broken")));
    }

    @Test
    void 文字化けした保存ファイルがあっても起動できる(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("items.json");
        Files.write(file, new byte[] {(byte) 0xE3, (byte) 0x81});
        assertTrue(new ItemStore(file).all().isEmpty());
    }

    @Test
    void 保存に失敗したら一覧は変わらない(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("items.json");
        ItemStore store = new ItemStore(file);
        Files.createDirectory(dir.resolve("items.json.tmp")); // 一時ファイルの場所をふさいで保存を失敗させる
        assertThrows(RuntimeException.class, () -> store.add("散歩する"));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void 絵文字を半分に割らずに切る() {
        assertEquals("ab😀", ItemController.cut("ab😀😀", 3));
    }
}
