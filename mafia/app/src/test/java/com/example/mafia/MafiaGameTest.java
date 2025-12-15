package com.example.mafia;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class MafiaGameTest {

    // ТЕСТ 1: Перевірка розподілу мафії
    @Test
    public void testMafiaCountCalculation() {
        assertEquals(1, GameRules.getMafiaCount(4));
        assertEquals(2, GameRules.getMafiaCount(7));
        assertEquals(3, GameRules.getMafiaCount(10));
    }

    // ТЕСТ 2: Перемога мирних
    @Test
    public void testCivilianWin() {
        List<String> roles = Arrays.asList("Мафия", "Мирный житель");
        List<Boolean> isAlive = Arrays.asList(false, true); // Мафія мертва
        assertEquals(1, GameRules.checkWinCondition(roles, isAlive));
    }

    // ТЕСТ 3: Перемога мафії
    @Test
    public void testMafiaWin() {
        List<String> roles = Arrays.asList("Мафия", "Мирный житель");
        List<Boolean> isAlive = Arrays.asList(true, true); // 1 на 1 = перемога мафії
        assertEquals(2, GameRules.checkWinCondition(roles, isAlive));
    }

    // ТЕСТ 4: Нова функція - Час обговорення
    @Test
    public void testDiscussionTime() {
        // Очікуємо 60 сек для 4 гравців
        assertEquals(60, GameRules.calculateDiscussionTime(4));
        // Очікуємо 90 сек для 7 гравців
        assertEquals(90, GameRules.calculateDiscussionTime(7));
        // Очікуємо 120 сек для 10 гравців
        assertEquals(120, GameRules.calculateDiscussionTime(10));
    }

    // ТЕСТ 5: Гра триває
    @Test
    public void testGameContinues() {
        List<String> roles = Arrays.asList("Мафия", "Мирный житель", "Мирный житель");
        List<Boolean> isAlive = Arrays.asList(true, true, true);
        assertEquals(0, GameRules.checkWinCondition(roles, isAlive));
    }
}