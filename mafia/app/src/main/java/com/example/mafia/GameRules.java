package com.example.mafia;

import java.util.List;

public class GameRules {

    // 1. Логіка визначення кількості мафії
    public static int getMafiaCount(int playerCount) {
        if (playerCount < 4) return 0;
        if (playerCount >= 6 && playerCount <= 8) return 2;
        if (playerCount >= 9) return 3;
        return 1; // Для 4-5 гравців
    }

    // 2. Логіка перевірки перемоги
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
        if (mafiaCount >= civilCount) return 2; // Мафія перемогла

        return 0; // Гра продовжується
    }

    // 3. НОВА ФУНКЦІЯ: Розрахунок часу на обговорення (в секундах)
    // Логіка: 4-5 гравців = 60с, 6-8 = 90с, 9+ = 120с
    public static int calculateDiscussionTime(int playerCount) {
        if (playerCount <= 5) return 60;
        if (playerCount <= 8) return 90;
        return 120;
    }
}