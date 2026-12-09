package com.example.yaritai;

import java.util.List;
import java.util.Random;
import java.util.Set;

// 「なにか提案して」で出す候補
public class Suggestions {

    private static final List<String> CANDIDATES = List.of(
            "古本屋をめぐって気になった1冊を買う",
            "降りたことのない駅で降りて散歩する",
            "新しい料理を1品作ってみる",
            "朝いちばんに近所を30分歩く",
            "図書館で普段読まないジャンルの本を借りる",
            "美術館か博物館に行く",
            "ひとりカラオケで3曲歌う",
            "日帰り温泉に行く",
            "部屋の引き出しを1つだけ片付ける",
            "昔好きだった映画をもう一度観る",
            "知らない喫茶店に入ってみる",
            "日記を3日続けてみる",
            "公園でぼーっと空を眺める",
            "パンを一から焼いてみる",
            "植物を1つ育て始める",
            "近くの山や丘に登る",
            "写真を10枚撮りに出かける",
            "銭湯に行く",
            "ストレッチかヨガを15分やる",
            "気になっていた資格のテキストを1章読む",
            "プラネタリウムに行く",
            "手紙を1通書く",
            "自転車で行ったことのない方向へ走る",
            "外国語のあいさつを10個覚える",
            "家にある材料だけでお弁当を作って外で食べる",
            "ポッドキャストを1つ聴いてみる",
            "古い写真を見返して整理する",
            "絵やスケッチを1枚描く",
            "地元のイベントやお祭りを調べて行ってみる",
            "夜に星を見に出かける");

    private final Random random = new Random();

    // すでにリストにあるものは除いて1つ選ぶ。全部出し切ったら null
    public String pick(Set<String> exclude) {
        List<String> rest = CANDIDATES.stream().filter(c -> !exclude.contains(c)).toList();
        if (rest.isEmpty()) {
            return null;
        }
        return rest.get(random.nextInt(rest.size()));
    }
}
