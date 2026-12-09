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
        if (trimmed.isEmpty()) {
            return "redirect:/";
        }
        // 画面の maxlength はブラウザ任せなので、サーバーでも上限を確かめる
        if (trimmed.codePointCount(0, trimmed.length()) > 100) {
            redirect.addFlashAttribute("message", "100文字以内で書いてください");
        } else if (store.add(trimmed)) {
            redirect.addFlashAttribute("message", "「" + trimmed + "」を追加しました");
            redirect.addFlashAttribute("justAdded", trimmed);
        } else {
            redirect.addFlashAttribute("message", "「" + trimmed + "」はもうリストにあります");
        }
        return "redirect:/";
    }

    @PostMapping("/done")
    public String done(@RequestParam String id, @RequestParam(defaultValue = "") String comment,
            RedirectAttributes redirect) {
        if (!store.markDone(id, cut(comment.strip(), 200))) {
            redirect.addFlashAttribute("message", "その項目は見つかりませんでした");
            return "redirect:/";
        }
        redirect.addFlashAttribute("message", "おつかれさま！「やったこと」に記録しました");
        redirect.addFlashAttribute("justDone", id);
        return "redirect:/#just-done";
    }

    // 文字数で切る。substring だと絵文字が半分に割れて保存できなくなるため
    static String cut(String s, int max) {
        int count = s.codePointCount(0, s.length());
        return count <= max ? s : s.substring(0, s.offsetByCodePoints(0, max));
    }

    @PostMapping("/delete")
    public String delete(@RequestParam String id) {
        store.delete(id);
        return "redirect:/";
    }
}
