package com.example.mafiosi; // ИСПРАВЛЕН

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;

public class InstructionActivity extends AppCompatActivity {

    private TextView instructionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instruction);

        instructionText = findViewById(R.id.instructionText);
        instructionText.setText(
                "📜 Инструкция к игре 'Мафия' (локально на одном телефоне)\n\n" +
                        "1) Введите количество игроков (4+). Роли распределятся случайно.\n\n" +
                        "2) Каждый игрок по очереди нажимает «Показать роль» — смотрит свою роль и передаёт телефон.\n\n" +
                        "3) Игра идёт фазами: Ночь (мафия выбирает жертву) и День (все голосуют).\n\n" +
                        "4) Ночь: Мафия (и только она) выбирает жертву. В локальной версии игрок-мафия сам должен тайно выбрать жертву на экране и нажать «Убить». Другие роли (Комиссар, Доктор) пока не используются.\n\n" +
                        "5) День: все игроки обсуждают и голосуют за подозреваемого. На время даётся таймер.\n\n" +
                        "6) Игрок, получивший больше голосов, выбывает и помечается Мёртвым 💀.\n\n" +
                        "7) Условия победы:\n" +
                        "   • Мирные победили — если все мафии устранены (Мафия = 0).\n" +
                        "   • Мафия победила — если число мафий >= числа мирных (Мафия ≥ Мирные).\n\n" +
                        "Советы по игре: играйте честно, передавайте телефон аккуратно, голосуйте вслух и обсуждайте. Удачи!"
        );
    }
}