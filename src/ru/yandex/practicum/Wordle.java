package ru.yandex.practicum;

import ru.yandex.practicum.exception.WordNotFoundInDictionary;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {

    private static final int MAX_STEPS = 6;
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter("wordle.log", StandardCharsets.UTF_8)) { // немного разбиралась с ии

            log.println(" Старт игры Wordle ");

            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.load("words_ru.txt");
            WordleGame game = new WordleGame(dictionary, MAX_STEPS, log);

            printRules();

            while (!game.isOver()) {
                System.out.println("> ");
                String input = sc.nextLine();

                if (input.isBlank()) {
                    try {
                        String hint = game.getHint();
                        System.out.println("Подсказка: " + hint);
                    } catch (RuntimeException e) {
                        log.println("Не удалось выдать подсказку: " + e.getMessage());
                        System.out.println("Подсказок больше нет.");
                    }
                    continue;
                }

                try {
                    String result = game.makeMove(input);
                    System.out.println(result);
                    if (game.isWin(input)) {
                        System.out.println("Поздравляем! Вы угадали слово: " + game.getAnswer());
                        log.println("Победа. Слово: " + game.getAnswer());
                        return;
                    }
                    System.out.println("Осталось попыток: " + game.getSteps());
                } catch (WordNotFoundInDictionary e) {
                    System.out.println(e.getMessage() + " Попробуйте ещё раз.");
                }
            }

            System.out.println("Попытки закончились. Загаданное слово: " + game.getAnswer());
            log.println("Поражение. Слово: " + game.getAnswer());

        } catch (Exception e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printRules() {
        System.out.println("Старт игры Wordle");
        System.out.println("Правила игры: ");
        System.out.println(" '+' — буква есть в слове и стоит на месте ");
        System.out.println(" '^' — буква есть, но стоит не на своем месте ");
        System.out.println(" '-' — буквы нет в слове");
        System.out.println(" В игре есть подсказки слов на 5 букв");
        System.out.println(" Подсказок всего 3");
        System.out.println(" Чтобы использовать подсказку нужно оставить строку пустой и нажать enter ");
        System.out.println(" Попыток на отгадку всего — 6");
        System.out.println("Игра Wordle началась! Загадано слово из 5 букв");
    }

}
