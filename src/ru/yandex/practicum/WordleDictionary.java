package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {

    private List<String> words;

    public WordleDictionary(List<String> words) {
        this.words = new ArrayList<>(words);
    }

    public List<String> getWords() {
        return words;
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public int size() {
        return words.size();
    }

    public static String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim().toLowerCase().replace('ё', 'е');
    }

    public static String compare(String guess, String answer) {
        char[] g = guess.toCharArray();
        char[] a = answer.toCharArray();
        char[] result = new char[g.length];
        boolean[] answerUsed = new boolean[a.length];
        for (int i = 0; i < g.length; i++) {
            if (g[i] == a[i]) {
                result[i] = '+';
                answerUsed[i] = true;
            }
        }
        for (int i = 0; i < g.length; i++) {
            if (result[i] == '+') {
                continue;
            }
            result[i] = '-';
            for (int j = 0; j < a.length; j++) {
                if (!answerUsed[j] && g[i] == a[j]) {
                    result[i] = '^';
                    answerUsed[j] = true;
                    break;
                }
            }
        }
        return new String(result);
    }
}
