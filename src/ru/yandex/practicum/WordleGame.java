package ru.yandex.practicum;

import ru.yandex.practicum.exception.WordNotFoundInDictionary;
import ru.yandex.practicum.exception.WordleDictionaryException;
import ru.yandex.practicum.exception.WordleGameException;

import java.io.PrintWriter;
import java.util.*;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {

    private String answer;

    private int steps;

    private WordleDictionary dictionary;

    private final PrintWriter log;

    private final LinkedHashMap<String, String> history = new LinkedHashMap<>();
    private final Set<String> hintsGiven = new HashSet<>();

    public WordleGame(WordleDictionary dictionary, int steps, PrintWriter log) {
        if (dictionary == null || dictionary.size() == 0) {
            throw new WordleGameException("Пустой словарь нельзя передать в игру");
        }
        this.dictionary = dictionary;
        this.steps = steps;
        this.log = log;
        this.answer = dictionary.getWords().get(new Random().nextInt(dictionary.size()));
        log.println("Загаданное слово: " + answer);
    }

    public int getSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isWin(String word) {
        return answer.equals(WordleDictionary.normalize(word));
    }

    public boolean isOver() {
        return steps <= 0;
    }

    public String makeMove(String input) throws WordNotFoundInDictionary {
        String word = WordleDictionary.normalize(input);
        if (word.length() != 5) {
            throw new WordNotFoundInDictionary("Слово должно состоять из 5 букв.");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary("Слово отсутствует в словаре.");
        }
        if (steps <= 0) {
            throw new WordleGameException("Ходы закончились, но игра продолжается.");
        }

        steps--;
        String hint = WordleDictionary.compare(word, answer);
        history.put(word, hint);
        log.println("Ход: " + word + " → " + hint + " (осталось " + steps + ")");
        return hint;
    }

    private int hintsLeft = 3;

    public int getHintsLeft() {
        return hintsLeft;
    }

    public String getHint() {
        if (hintsLeft <= 0) {
            throw new WordleGameException("Подсказки закончились :( ");
        }
        List<String> candidates = new ArrayList<>();

        for (String w : dictionary.getWords()) {
            if (history.containsKey(w)) {
                continue;
            }
            if (hintsGiven.contains(w)) {
                continue;
            }
            if (!fitsHistory(w)) {
                continue;
            }
            candidates.add(w);
        }

        String hint = candidates.get(new Random().nextInt(candidates.size()));
        hintsGiven.add(hint);
        hintsLeft--;
        log.println("Подсказка: " + hint);
        return hint;
    }

    private boolean fitsHistory(String word) {
        for (Map.Entry<String, String> entry : history.entrySet()) {
            if (!WordleDictionary.compare(word, entry.getKey()).equals(entry.getValue())) {
                return false;
            }
        }
        return true;
    }

}
