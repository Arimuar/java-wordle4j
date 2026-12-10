package ru.yandex.practicum;

import ru.yandex.practicum.exception.WordleDictionaryException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.io.PrintWriter;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary load(String filename) throws WordleDictionaryException {
        List<String> words = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(filename, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String normalized = WordleDictionary.normalize(line);
                if (isValidGameWord(normalized)) {
                    words.add(normalized);
                }
            }
        } catch (IOException e) {
            log.println("Ошибка чтения словаря" + e.getMessage());
            throw new WordleDictionaryException("Не удалось загрузить словарь: " + filename, e);
        }

        if (words.isEmpty()) {
            log.println("Словарь пуст после фильтрации.");
            throw new WordleDictionaryException("Словарь не содержит подходящих слов.");
        }

        log.println("Загружено слов: " + words.size());
        return new WordleDictionary(words);
    }

    private boolean isValidGameWord(String word) {
        if (word.length() != 5) {
            return false;
        }
        for (char c : word.toCharArray()) {
            if (c < 'а' || c > 'я') {
                return false;
            }
        }
        return true;
    }
}
