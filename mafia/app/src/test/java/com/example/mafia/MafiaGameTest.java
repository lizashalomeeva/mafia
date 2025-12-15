package com.example.mafia;

import com.example.mafia.GameData;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class MafiaGameTest {

    // ТЕСТ 1: Перевірка розподілу кількості мафії (Граничні значення)
    @Test
    public void testMafiaCountCalculation() {
        // Логіка: <6 гравців = 1 мафія
        assertEquals(1, GameRules.getMafiaCount(4));
        assertEquals(1, GameRules.getMafiaCount(5));

        // Логіка: 6-8 гравців = 2 мафії
        assertEquals(2, GameRules.getMafiaCount(6));
        assertEquals(2, GameRules.getMafiaCount(8));

        // Логіка: >=9 гравців = 3 мафії
        assertEquals(3, GameRules.getMafiaCount(9));
        assertEquals(3, GameRules.getMafiaCount(12));
    }

    // ТЕСТ 2: Перемога мирних жителів
    @Test
    public void testCivilianWin() {
        // Ролі: Мафія, Мирний, Мирний
        List<String> roles = Arrays.asList("Мафия", "Мирный житель", "Мирный житель");

        // Статус: Мафія мертва (false), інші живі (true)
        List<Boolean> isAlive = Arrays.asList(false, true, true);

        // Очікуємо код 1 (Мирні перемогли)
        int result = GameRules.checkWinCondition(roles, isAlive);
        assertEquals("Мирні мають перемогти, якщо мафій 0", 1, result);
    }

    // ТЕСТ 3: Перемога Мафії (кількість мафії >= мирних)
    @Test
    public void testMafiaWin() {
        // Ситуація: 1 Мафія, 1 Мирний (1 >= 1) -> Мафія виграє
        List<String> roles = Arrays.asList("Мафия", "Мирный житель", "Мирный житель");
        // Один мирний мертвий
        List<Boolean> isAlive = Arrays.asList(true, true, false);

        int result = GameRules.checkWinCondition(roles, isAlive);
        assertEquals("Мафія має перемогти, якщо їх >= мирних", 2, result);
    }

    // ТЕСТ 4: Гра продовжується
    @Test
    public void testGameContinues() {
        // 1 Мафія, 3 Мирних - ніхто не виграв
        List<String> roles = Arrays.asList("Мафия", "Мирный житель", "Мирный житель", "Мирный житель");
        List<Boolean> isAlive = Arrays.asList(true, true, true, true);

        int result = GameRules.checkWinCondition(roles, isAlive);
        assertEquals("Гра має тривати", 0, result);
    }

    // ТЕСТ 5: Перевірка ініціалізації живих гравців (GameData)
    @Test
    public void testAliveListInitialization() {
        int playerCount = 5;
        GameData.initAliveList(playerCount);
        List<Boolean> alive = GameData.getAliveList();

        assertNotNull(alive);
        assertEquals(playerCount, alive.size());

        // Перевіряємо, що всі спочатку живі
        for (Boolean status : alive) {
            assertTrue(status);
        }
    }
}