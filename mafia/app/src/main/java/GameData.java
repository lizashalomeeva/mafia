package com.example.mafiosi; // ИСПРАВЛЕН

import java.util.ArrayList;
import java.util.List;

public class GameData {
    private static List<String> roles;
    private static List<Boolean> aliveList;

    public static void setRoles(List<String> r) {
        roles = r;
    }

    public static List<String> getRoles() {
        return roles;
    }

    public static void initAliveList(int n) {
        aliveList = new ArrayList<>();
        for (int i = 0; i < n; i++) aliveList.add(true);
    }

    public static List<Boolean> getAliveList() {
        return aliveList;
    }
}