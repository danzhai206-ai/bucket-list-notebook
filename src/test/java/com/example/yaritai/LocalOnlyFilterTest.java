package com.example.yaritai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "yaritai.data-file=target/test-filter-items.json")
@AutoConfigureMockMvc
class LocalOnlyFilterTest {

    @Autowired
    MockMvc mvc;

    @Test
    void このアプリの画面からの送信は通る() throws Exception {
        mvc.perform(post("/add").param("text", "散歩する").header("Origin", "http://localhost:8080"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void 他のサイトからの送信は断る() throws Exception {
        mvc.perform(post("/add").param("text", "spam").header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/add").param("text", "spam").header("Origin", "null"))
                .andExpect(status().isForbidden());
    }

    @Test
    void 別の名前で届いたアクセスは断る() throws Exception {
        mvc.perform(get("/").with(r -> { r.setServerName("evil.example"); return r; }))
                .andExpect(status().isForbidden());
    }
}
