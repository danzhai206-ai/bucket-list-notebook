package com.example.yaritai;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 画面の表示と、ボタンが押されたときの処理
@Controller
public class ItemController {

    private final ItemStore store;
    private final Suggestions suggestions = new Suggestions();

    public ItemController(ItemStore store) {
        this.store = store;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String suggest, Model model) {
        List<Item> items = store.all();
        model.addAttribute("todo", items.stream().filter(i -> !i.done()).toList());
        model.addAttribute("done", items.stream().filter(Item::done).toList());
        if (suggest != null) {
            Set<String> already = items.stream().map(Item::text).collect(Collectors.toSet());
            String picked = suggestions.pick(already);
            model.addAttribute("suggestion", picked);
            model.addAttribute("noMoreSuggestions", picked == null);
        }
        return "index";
    }

    @PostMapping("/add")
    public String add(@RequestParam String text, RedirectAttributes redirect) {
        String trimmed = text.strip();
        // 画面の maxlength はブラウザ任せなので、サーバーでも上限を確かめる
        if (trimmed.isEmpty() || trimmed.length() > 100) {
            return "redirect:/";
        }
        if (store.add(trimmed)) {
            redirect.addFlashAttribute("message", "「" + trimmed + "」を追加しました");
            redirect.addFlashAttribute("justAdded", trimmed);
        }
        return "redirect:/";
    }

    @PostMapping("/done")
    public String done(@RequestParam String id, @RequestParam(defaultValue = "") String comment,
            RedirectAttributes redirect) {
        String note = comment.strip();
        store.markDone(id, note.length() > 200 ? note.substring(0, 200) : note);
        redirect.addFlashAttribute("message", "おつかれさま！「やったこと」に記録しました");
        redirect.addFlashAttribute("justDone", id);
        return "redirect:/#just-done";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam String id) {
        store.delete(id);
        return "redirect:/";
    }
}
