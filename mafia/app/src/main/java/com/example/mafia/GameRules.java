package com.example.mafia;

import java.util.List;

public class GameRules {

    // Логіка з MainActivity (визначення кількості мафії)
    public static int getMafiaCount(int playerCount) {
        if (playerCount < 4) return 0; // Помилка або невалідний ввід
        if (playerCount >= 6 && playerCount <= 8) return 2;
        if (playerCount >= 9) return 3;
        return 1; // Для 4-5 гравців
    }

    // Логіка з GameActivity (перевірка перемоги)
    // Повертає: 0 - гра триває, 1 - перемогли мирні, 2 - перемогла мафія
    public static int checkWinCondition(List<String> roles, List<Boolean> isAlive) {
        int mafiaCount = 0;
        int civilCount = 0;

        for (int i = 0; i < roles.size(); i++) {
            if (!isAlive.get(i)) continue; // Пропускаємо мертвих

            if (roles.get(i).equals("Мафия")) {
                mafiaCount++;
            } else {
                civilCount++;
            }
        }

        if (mafiaCount == 0) return 1; // Мирні перемогли
        if (mafiaCount >= civilCount) return 2; // Мафія перемогла (або паритет)

        return 0; // Гра продовжується
    }
}