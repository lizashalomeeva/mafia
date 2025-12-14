package com.example.mafiosi; // ИСПРАВЛЕН

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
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

    private int phase = 0; // 0 = ночь, 1 = день
    private int selected = -1; // выбранный игрок индекс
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
        startPhase(0); // Начинаем с Ночи

        nextPhaseButton.setOnClickListener(v -> {
            if (checkWin()) return;

            if (selected == -1) {
                Toast.makeText(this, "Сначала выберите игрока!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (countDownTimer != null) countDownTimer.cancel();
            applyActionAndProceed();
        });

        playerList.setOnItemClickListener((parent, view, position, id) -> {
            if (!isAlive.get(position)) {
                Toast.makeText(this, "Этот игрок мёртв 💀", Toast.LENGTH_SHORT).show();
                selected = -1;
                highlightSelected(-1);
                nextPhaseButton.setEnabled(false);
                return;
            }

            selected = position;
            highlightSelected(position);
            nextPhaseButton.setEnabled(true);

            if (phase == 0) {
                nextPhaseButton.setText("УБИТЬ Игрока " + (position + 1) + " (Мафия)");
            } else {
                nextPhaseButton.setText("ПРОГОЛОСОВАТЬ за Игрока " + (position + 1));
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
            String status = isAlive.get(i) ? " (жив)" : " 💀 (мертв) - " + roles.get(i);
            list.add("Игрок " + (i + 1) + status);
        }
        return list;
    }

    private void startPhase(int nextPhase) {
        phase = nextPhase;
        selected = -1;
        nextPhaseButton.setText(nextPhase == 0 ? "Ожидание выбора (Ночь)" : "Ожидание выбора (День)");
        nextPhaseButton.setEnabled(false);

        if (phase == 0) { // Ночь
            phaseText.setText("🌙 Ночь — Мафия выбирает жертву");
            applyVisuals(true);
        } else { // День
            phaseText.setText("☀️ День — Голосование");
            applyVisuals(false);
        }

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
                timerText.setText("Время вышло");
                if (selected == -1) {
                    Toast.makeText(GameActivity.this, "Время вышло. Никто не выбыл.", Toast.LENGTH_SHORT).show();
                }
                applyActionAndProceed();
            }
        }.start();
    }

    private void applyActionAndProceed() {
        String message = "Никто не выбыл. Переход к следующей фазе.";

        if (selected != -1) {
            String action = phase == 0 ? "убит мафией. Его роль: " : "казнён голосованием. Его роль: ";
            isAlive.set(selected, false);
            message = "Игрок " + (selected + 1) + " " + action + roles.get(selected) + "!";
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

            if (roles.get(i).equals("Мафия")) {
                mafiaCount++;
            } else {
                civilCount++;
            }
        }

        boolean gameEnded = false;

        if (mafiaCount == 0) {
            phaseText.setText("🎉 Мирные победили! 🎉");
            gameEnded = true;
        }
        else if (mafiaCount >= civilCount) {
            phaseText.setText("💀 Мафия победила! 💀");
            gameEnded = true;
        }

        if (gameEnded) {
            stopTimers();
            nextPhaseButton.setText("ИГРА ЗАВЕРШЕНА");
            nextPhaseButton.setEnabled(false);
            playerList.setEnabled(false);
            Toast.makeText(this, "Игра завершена. Нажмите назад, чтобы начать новую.", Toast.LENGTH_LONG).show();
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