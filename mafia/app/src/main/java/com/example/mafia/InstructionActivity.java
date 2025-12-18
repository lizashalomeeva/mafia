package com.example.mafia;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;

public class InstructionActivity extends AppCompatActivity {

    private TextView instructionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instruction);

        instructionText = findViewById(R.id.instructionText);

        String formattedText = "<h2>📜 Інструкція до гри «Мафія»</h2>" +
                "<p><i>Гра для компанії від 4 осіб на одному пристрої.</i></p>" +

                "<br><b>1. Підготовка:</b><br>" +
                "• Введіть кількість гравців (від 4).<br>" +
                "• Ролі розподіляються випадковим чином.<br>" +

                "<br><b>2. Розподіл ролей:</b><br>" +
                "• Кожен гравець по черзі натискає <b>«Показати роль»</b>.<br>" +
                "• Запам'ятайте свою роль та передайте телефон наступному.<br>" +

                "<br><b>3. Ігрові фази:</b><br>" +
                "• <b>🌙 Ніч:</b> Мафія таємно обирає жертву на екрані.<br>" +
                "• <b>☀️ День:</b> Усі гравці обговорюють підозрюваних та голосують.<br>" +

                "<br><b>4. Як перемогти:</b><br>" +
                "• <b>Мирні:</b> Мають усунути всіх мафіозі.<br>" +
                "• <b>Мафія:</b> Має зрівняти свою кількість із кількістю мирних.<br>" +

                "<br><p>⚠️ <i>Порада: Грайте чесно, обговорюйте вголос та стежте за таймером!</i></p>";

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            instructionText.setText(Html.fromHtml(formattedText, Html.FROM_HTML_MODE_LEGACY));
        } else {
            instructionText.setText(Html.fromHtml(formattedText));
        }
    }
}