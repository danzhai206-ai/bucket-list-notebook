# やりたいこと帳（bucket-list-notebook）

一人の時間に「やってみたいこと」をためて、やったら記録していく Web アプリです。
思いつかないときは、アプリが候補を提案します。

<p>
  <img src="docs/screenshot-desktop.png" alt="パソコンでの画面" width="560">
  <img src="docs/screenshot-mobile.png" alt="スマホでの画面" width="200">
</p>

## できること

- **提案してもらう**：「なにか提案して」で、30個の候補から1つ出る（もうリストにあるものは出ない）
- **自分で書く**：思いついたことを入力して追加
- **やったら記録**：ひとこと感想と一緒に「やったこと」へ移す。はんこが押される
- **削除**：確認してから消す

データはファイル（JSON）に保存され、アプリを止めても残ります。

## 使った技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 4（Spring Web MVC） |
| 画面 | Thymeleaf、HTML、CSS（JavaScript はほぼ使わない） |
| 保存 | JSON ファイル（Jackson） |
| テスト | JUnit 5、MockMvc |
| ビルド | Maven（Maven Wrapper） |

## 工夫したところ

**使いやすさ**
- 1ページだけで、すべての操作ができる
- 追加・記録したら、その結果をお知らせで表示し、追加した行を一瞬色付けする
- スマホ幅でも崩れない。キーボードだけでも操作できる
- 画面の動きを減らす設定の人には、アニメーションを控えめにする

**データを失わないこと**
- 保存は、一時ファイルに書いてから置き換える。書き込み中に止まってもファイルが壊れない
- 保存に失敗したら、画面の一覧も元のままにする（画面とファイルの中身がずれない）
- 保存ファイルが壊れていても起動できる。壊れたファイルは別名で残す

**安全性**
- アプリはこのパソコンからだけ開ける（`127.0.0.1` で待ち受け）
- 他のサイトから送られた操作は断る（`Origin` と `Host` を確かめるフィルター）
- 文字数の上限は、ブラウザだけでなくサーバー側でも確かめる

## 構成

```
src/main/java/com/example/yaritai/
├── ItemController.java   画面の表示と、ボタンが押されたときの処理
├── ItemStore.java        一覧の保持と、JSON ファイルへの保存・読み込み
├── Item.java             やりたいこと1件分のデータ（record）
├── Suggestions.java      提案の候補と、ランダムに選ぶ処理
└── LocalOnlyFilter.java  他のサイトからの操作を断るフィルター
```

## 動かし方

Java 21 が必要です。

```bash
git clone https://github.com/danzhai206-ai/bucket-list-notebook.git
cd bucket-list-notebook
./mvnw spring-boot:run      # Windows は .\mvnw.cmd spring-boot:run
```

ブラウザで http://localhost:8080 を開きます。

テストの実行：

```bash
./mvnw test
```

## 今後やりたいこと

- 保存先をデータベースに変える（Spring Data JPA）
- やりたいことの編集、「やった」の取り消し
- AI に「今日の気分」から提案してもらう

## 開発について

AI コーディングアシスタント（Claude Code）と一緒に開発しました。

## ライセンス

フォント「Klee One」は SIL Open Font License 1.1 です（[OFL.txt](src/main/resources/static/fonts/OFL.txt)）。
