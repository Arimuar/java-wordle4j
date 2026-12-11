package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.WordNotFoundInDictionary;
import ru.yandex.practicum.exception.WordleGameException;

import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {

    private WordleGame game;
    private PrintWriter log;

    private static final List<String> WORDS = List.of("герой", "гонец", "поезд", "слово", "добро",
            "актер", "терка", "олово", "молот", "поток");

    @BeforeEach
    void setUp() {
        log = new PrintWriter(System.out);
        game = new WordleGame(new WordleDictionary(WORDS), 6, log);
    }

    @Test
    void constructorRejectsNullDictionary() {
        boolean thrown = false;
        try {
            new WordleGame(null, 6, log);
        } catch (WordleGameException e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordleGameException для null-словаря");
    }

    @Test
    void constructorRejectsEmptyDictionary() {
        boolean thrown = false;
        try {
            new WordleGame(new WordleDictionary(List.of()), 6, log);
        } catch (WordleGameException e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordleGameException для пустого словаря");
    }

    @Test
    void constructorSetsSteps() {
        assertEquals(6, game.getSteps());
    }

    @Test
    void answerIsFromDictionary() {
        assertTrue(WORDS.contains(game.getAnswer()));
    }

    @Test
    void answerIsNotNull() {
        assertNotNull(game.getAnswer());
    }

    @Test
    void hintsLeftStartsAtThree() {
        assertEquals(3, game.getHintsLeft());
    }

    // ===== makeMove: валидация =====

    @Test
    void makeMoveRejectsShortWord() {
        boolean thrown = false;
        try {
            game.makeMove("абв");
        } catch (WordNotFoundInDictionary e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordNotFoundInDictionary для слова из 3 букв");
    }

    @Test
    void makeMoveRejectsLongWord() {
        boolean thrown = false;
        try {
            game.makeMove("абвгде");
        } catch (WordNotFoundInDictionary e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordNotFoundInDictionary для слова из 6 букв");
    }

    @Test
    void makeMoveRejectsWordNotInDictionary() {
        boolean thrown = false;
        try {
            game.makeMove("ааааа");
        } catch (WordNotFoundInDictionary e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordNotFoundInDictionary для слова не из словаря");
    }

    @Test
    void makeMoveDoesNotDecreaseStepsOnInvalidInput() {
        int before = game.getSteps();
        try {
            game.makeMove("ааааа");
        } catch (WordNotFoundInDictionary ignored) {
        }
        assertEquals(before, game.getSteps(),
                "невалидный ввод не должен тратить попытку");
    }

    // ===== makeMove: успешный ход =====

    @Test
    void makeMoveDecreasesSteps() {
        int before = game.getSteps();
        String hint = null;
        try {
            hint = game.makeMove("гонец");
        } catch (WordNotFoundInDictionary e) {
            fail("Слово из словаря не должно бросать исключение: " + e.getMessage());
        }
        assertNotNull(hint);
        assertEquals(before - 1, game.getSteps());
    }

    @Test
    void isWinTrueForAnswer() {
        assertTrue(game.isWin(game.getAnswer()));
    }

    @Test
    void isWinTrueForAnswerInDifferentCase() {
        assertTrue(game.isWin(game.getAnswer().toUpperCase()));
    }

    @Test
    void isWinFalseForOtherWord() {
        String other = game.getAnswer().equals("герой") ? "гонец" : "герой";
        assertFalse(game.isWin(other));
    }

    @Test
    void hintIsFiveChars() {
        String hint = game.getHint();
        assertNotNull(hint);
        assertEquals(5, hint.length());
    }

    @Test
    void hintDecreasesHintsLeft() {
        int before = game.getHintsLeft();
        game.getHint();
        assertEquals(before - 1, game.getHintsLeft());
    }

    @Test
    void hintDoesNotRepeat() {
        String h1 = game.getHint();
        String h2 = game.getHint();
        assertNotEquals(h1, h2, "подсказки не должны повторяться");
    }

    @Test
    void hintDoesNotReturnAlreadyGuessedWord() {
        String guess = game.getAnswer().equals("гонец") ? "герой" : "гонец";
        try {
            game.makeMove(guess);
        } catch (WordNotFoundInDictionary e) {
            fail("Слово из словаря не должно бросать исключение: " + e.getMessage());
        }
        String hint = game.getHint();
        assertNotEquals(guess, hint, "подсказка не должна повторять уже введённое слово");
    }

    @Test
    void hintsAreLimitedToThree() {
        game.getHint();
        game.getHint();
        game.getHint();

        boolean thrown = false;
        try {
            game.getHint();
        } catch (WordleGameException e) {
            thrown = true;
        }
        assertTrue(thrown, "Ожидалось WordleGameException после 3 подсказок");
    }

    @Test
    void hintsLeftDecreasesToZero() {
        game.getHint();
        game.getHint();
        game.getHint();
        assertEquals(0, game.getHintsLeft());
    }
}
