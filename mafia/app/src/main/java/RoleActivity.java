package com.example.mafiosi; // ИСПРАВЛЕН

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class RoleActivity extends AppCompatActivity {

    private TextView infoText, roleText, passPrompt;
    private Button revealButton, passButton;
    private RelativeLayout roleLayout;
    private RelativeLayout fullScreenTapView; // Добавлен затемненный экран для передачи

    private int currentPlayer = 0;
    private List<String> roles;
    private boolean roleRevealed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role);

        infoText = findViewById(R.id.infoText);
        roleText = findViewById(R.id.roleText);
        passPrompt = findViewById(R.id.passPrompt);
        revealButton = findViewById(R.id.revealButton);
        passButton = findViewById(R.id.passButton);

        roleLayout = findViewById(R.id.role_layout);
        fullScreenTapView = findViewById(R.id.full_screen_tap_view);

        roles = GameData.getRoles();
        showPromptFor(currentPlayer);

        revealButton.setOnClickListener(v -> {
            roleRevealed = true;
            // Вам нужно создать эти файлы в res/anim/
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);

            // Показываем роль
            roleText.setText(roles.get(currentPlayer));
            roleText.setVisibility(TextView.VISIBLE);
            roleText.startAnimation(fadeIn);
            roleText.startAnimation(zoomIn);

            revealButton.setVisibility(Button.GONE);
            passPrompt.setVisibility(TextView.VISIBLE);
            passButton.setVisibility(Button.VISIBLE);
        });

        passButton.setOnClickListener(v -> {
            // Скрываем основной контент и показываем затемненный экран для безопасной передачи
            roleLayout.setVisibility(View.GONE);
            fullScreenTapView.setVisibility(View.VISIBLE);
        });

        // Обработчик нажатия на затемненный экран
        fullScreenTapView.setOnClickListener(v -> {
            v.setVisibility(View.GONE);

            currentPlayer++;
            if (currentPlayer < roles.size()) {
                roleLayout.setVisibility(View.VISIBLE);
                showPromptFor(currentPlayer);
            } else {
                Toast.makeText(this, "Все роли распределены. Начинаем игру!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(() -> {
                    startActivity(new Intent(RoleActivity.this, GameActivity.class));
                    finish();
                }, 1000);
            }
        });
    }

    private void showPromptFor(int idx) {
        roleRevealed = false;
        infoText.setText("Игрок " + (idx + 1));
        roleText.setVisibility(TextView.INVISIBLE);
        passPrompt.setVisibility(TextView.INVISIBLE);
        passButton.setVisibility(TextView.INVISIBLE);
        revealButton.setVisibility(Button.VISIBLE);
    }
}