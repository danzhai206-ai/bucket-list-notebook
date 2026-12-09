package com.example.yaritai;

// やりたいこと1件分。record は「値をまとめて持つだけの型」を短く書く書き方
public record Item(String id, String text, boolean done, String comment) {

    // 保存ファイルに感想が無いときも、空文字として扱う（null だと画面がエラーになるため）
    public Item {
        comment = comment == null ? "" : comment;
    }
}
