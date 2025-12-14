package com.example.mafiosi; // ИСПРАВЛЕН

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ИСПРАВЛЕННЫЕ ИМПОРТЫ
import com.example.mafiosi.InstructionActivity;
import com.example.mafiosi.GameData;
import com.example.mafiosi.RoleActivity;

public class MainActivity extends AppCompatActivity {

    private EditText playerCountInput;
    private Button startButton, instrButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerCountInput = findViewById(R.id.playerCountInput);
        startButton = findViewById(R.id.startButton);
        instrButton = findViewById(R.id.instructionButton);

        instrButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, InstructionActivity.class)));

        startButton.setOnClickListener(v -> {
            String text = playerCountInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Введите количество игроков", Toast.LENGTH_SHORT).show();
                return;
            }
            int playerCount;
            try {
                playerCount = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Неверное число", Toast.LENGTH_SHORT).show();
                return;
            }
            if (playerCount < 4) {
                Toast.makeText(this, "Минимум 4 игрока", Toast.LENGTH_SHORT).show();
                return;
            }

            // Логика распределения ролей
            List<String> roles = new ArrayList<>();
            int mafiaCount = 1;
            if (playerCount >= 6 && playerCount <= 8) mafiaCount = 2;
            if (playerCount >= 9) mafiaCount = 3;
            for (int i = 0; i < mafiaCount; i++) roles.add("Мафия");
            roles.add("Комиссар");
            if (playerCount >= 7) roles.add("Доктор");
            while (roles.size() < playerCount) roles.add("Мирный житель");
            Collections.shuffle(roles);

            GameData.setRoles(roles);
            GameData.initAliveList(roles.size());

            startActivity(new Intent(MainActivity.this, RoleActivity.class));
        });
    }
}