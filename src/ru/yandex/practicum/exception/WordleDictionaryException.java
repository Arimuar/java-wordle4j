package ru.yandex.practicum.exception;

public class WordleDictionaryException extends Exception {

    public WordleDictionaryException(String message) {
        super(message);
    }

    public WordleDictionaryException(String message, Throwable cause) {
        super(message, cause);
    }
}