package com.example.mafia; // Переконайтеся, що назва пакету правильна

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private TextView phaseText, timerText;
    private ListView playerList;
    private Button nextPhaseButton;
    private ProgressBar progressBar;

    private List<String> roles;
    private List<Boolean> isAlive;
    private ArrayAdapter<String> adapter;

    private int phase = 0; // 0 = ніч, 1 = день
    private int selected = -1; // обраний гравець індекс
    private CountDownTimer countDownTimer;
    private final int PHASE_TIME_SEC = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        phaseText = findViewById(R.id.phaseText);
        timerText = findViewById(R.id.timerText);
        playerList = findViewById(R.id.playerList);
        nextPhaseButton = findViewById(R.id.nextPhaseButton);
        progressBar = findViewById(R.id.phaseProgress);

        roles = GameData.getRoles();
        isAlive = GameData.getAliveList();

        setupList();
        startPhase(0); // Починаємо з Ночі

        nextPhaseButton.setOnClickListener(v -> {
            if (checkWin()) return;

            if (selected == -1) {
                Toast.makeText(this, "Спочатку оберіть гравця!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (countDownTimer != null) countDownTimer.cancel();
            applyActionAndProceed();
        });

        playerList.setOnItemClickListener((parent, view, position, id) -> {
            if (!isAlive.get(position)) {
                Toast.makeText(this, "Цей гравець мертвий 💀", Toast.LENGTH_SHORT).show();
                selected = -1;
                highlightSelected(-1);
                nextPhaseButton.setEnabled(false);
                return;
            }

            selected = position;
            highlightSelected(position);
            nextPhaseButton.setEnabled(true);

            if (phase == 0) {
                nextPhaseButton.setText("ВБИТИ Гравця " + (position + 1) + " (Мафія)");
            } else {
                nextPhaseButton.setText("ПРОГОЛОСУВАТИ за Гравця " + (position + 1));
            }
        });
    }

    private void setupList() {
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, getPlayerStrings());
        playerList.setAdapter(adapter);
    }

    private List<String> getPlayerStrings() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < roles.size(); i++) {
            // ВИПРАВЛЕНО: Текстовий опис статусу для доступності
            String status = isAlive.get(i) ? " (Статус: Живий)" : " (Статус: Вибув з гри. Роль: " + roles.get(i) + ")";
            list.add("Гравець " + (i + 1) + status);
        }
        return list;
    }

    private void startPhase(int nextPhase) {
        phase = nextPhase;
        selected = -1;
        nextPhaseButton.setText(nextPhase == 0 ? "Очікування вибору (Ніч)" : "Очікування вибору (День)");
        nextPhaseButton.setEnabled(false);

        String announcement;
        if (phase == 0) { // Ніч
            announcement = "Ніч. Мафія обирає жертву";
            phaseText.setText("🌙 " + announcement);
            applyVisuals(true);
        } else { // День
            announcement = "День. Загальне голосування";
            phaseText.setText("☀️ " + announcement);
            applyVisuals(false);
        }

        // ВИПРАВЛЕНО: Тепер зміна фази озвучується автоматично (Принцип "Зрозумілість")
        phaseText.announceForAccessibility(announcement);

        startTimerAndProgress(PHASE_TIME_SEC);
    }

    private void applyVisuals(boolean night) {
        int colorFrom = ContextCompat.getColor(this, night ? android.R.color.transparent : android.R.color.darker_gray);
        int colorTo = ContextCompat.getColor(this, night ? android.R.color.darker_gray : android.R.color.transparent);

        ValueAnimator colorAnimation = ValueAnimator.ofObject(new ArgbEvaluator(), colorFrom, colorTo);
        colorAnimation.setDuration(500);
        colorAnimation.addUpdateListener(animator -> {
            getWindow().getDecorView().setBackgroundColor((int) animator.getAnimatedValue());
        });
        colorAnimation.start();
    }

    private void startTimerAndProgress(int seconds) {
        if (countDownTimer != null) countDownTimer.cancel();
        progressBar.setMax(seconds);
        progressBar.setProgress(seconds);

        countDownTimer = new CountDownTimer(seconds * 1000L, 1000L) {
            int s = seconds;
            @Override
            public void onTick(long millisUntilFinished) {
                s--;
                timerText.setText("Таймер: " + s + " с");
                progressBar.setProgress(s);
            }

            @Override
            public void onFinish() {
                timerText.setText("Час вийшов");
                if (selected == -1) {
                    Toast.makeText(GameActivity.this, "Час вийшов. Ніхто не вибув.", Toast.LENGTH_SHORT).show();
                }
                applyActionAndProceed();
            }
        }.start();
    }

    private void applyActionAndProceed() {
        String message = "Ніхто не вибув. Перехід до наступної фази.";

        if (selected != -1) {
            String action = phase == 0 ? "вбитий мафією. Його роль: " : "страчений голосуванням. Його роль: ";
            isAlive.set(selected, false);
            message = "Гравець " + (selected + 1) + " " + action + roles.get(selected) + "!";
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        updateListAnimated();

        if (checkWin()) return;

        startPhase(1 - phase);
    }

    private void updateListAnimated() {
        adapter.clear();
        adapter.addAll(getPlayerStrings());
        adapter.notifyDataSetChanged();
        playerList.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
    }

    private void highlightSelected(int pos) {
        for (int i = 0; i < playerList.getChildCount(); i++) {
            View child = playerList.getChildAt(i);
            if (child != null) {
                child.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
            }
        }

        if (pos != -1) {
            playerList.post(() -> {
                View selectedView = playerList.getChildAt(pos - playerList.getFirstVisiblePosition());
                if (selectedView != null) {
                    selectedView.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_orange_light));
                }
            });
        }
    }

    private boolean checkWin() {
        int mafiaCount = 0, civilCount = 0;

        for (int i = 0; i < roles.size(); i++) {
            if (!isAlive.get(i)) continue;

            if (roles.get(i).equals("Мафія")) {
                mafiaCount++;
            } else {
                civilCount++;
            }
        }

        boolean gameEnded = false;

        if (mafiaCount == 0) {
            phaseText.setText("🎉 Мирні перемогли! 🎉");
            gameEnded = true;
        }
        else if (mafiaCount >= civilCount) {
            phaseText.setText("💀 Мафія перемогла! 💀");
            gameEnded = true;
        }

        if (gameEnded) {
            stopTimers();
            nextPhaseButton.setText("ГРУ ЗАВЕРШЕНО");
            nextPhaseButton.setEnabled(false);
            playerList.setEnabled(false);
            Toast.makeText(this, "Гра завершена. Поверніться назад, щоб почати нову.", Toast.LENGTH_LONG).show();
        }

        return gameEnded;
    }

    private void stopTimers() {
        if (countDownTimer != null) countDownTimer.cancel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimers();
    }
}