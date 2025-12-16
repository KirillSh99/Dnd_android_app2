package com.example.dnd;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.dnd.API_Client.API_Client;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class GM_Activity extends AppCompatActivity {

    // Модель Моба для парсинга (совпадает с сервером)
    private static class MobModel {
        long id;
        String name; // Сюда запишем то, что ввели в поле Ability/Name
        String Characteristics;
        String Health;
        String ClassDefense;
        // Если на сервере есть другие поля, добавь их сюда
    }

    // Элементы UI
    private EditText hpInput, kdInput, abilityInput, abilityInput2, infoOutput;
    private Spinner mobsSpinner;
    private Button createButton;

    // Метки (Labels), чтобы их тоже скрывать/показывать
    private TextView hpLabel, kdLabel, abilityLabel, abilityLabel2;

    private List<MobModel> mobsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gm);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- Инициализация кнопок переключения режимов ---
        Button seeModeBtn = findViewById(R.id.mobs_see);
        Button createModeBtn = findViewById(R.id.mobs_create);

        // --- Инициализация полей ввода/вывода (они все внутри block_see в XML) ---
        hpInput = findViewById(R.id.Hp_mob_see);
        kdInput = findViewById(R.id.KD_mob_see);
        abilityInput = findViewById(R.id.Ability_mob_see); // Используем как Имя/Способность для создания
        abilityInput2 = findViewById(R.id.ability_mob_see2);
        infoOutput = findViewById(R.id.charnick2); // Поле вывода инфы

        mobsSpinner = findViewById(R.id.mobs_spin);
        createButton = findViewById(R.id.button); // Кнопка отправки данных на сервер

        // Метки (текст "Нр:", "КД:" и т.д.), чтобы было красиво
        hpLabel = findViewById(R.id.Hp_mob_lable);
        kdLabel = findViewById(R.id.KD_mob_lable);
        abilityLabel = findViewById(R.id.Ability_mob_lable);
        abilityLabel2 = findViewById(R.id.ability_mob_lable);

        // Блоки CardView (если понадобятся для фона)
        CardView blockSee = findViewById(R.id.block_see);
        CardView blockCreate = findViewById(R.id.block_create);

        // Сразу скрываем block_create, так как работаем внутри block_see
        if (blockCreate != null) blockCreate.setVisibility(View.GONE);
        if (blockSee != null) blockSee.setVisibility(View.VISIBLE);

        // ==========================================
        // ЛОГИКА ПЕРЕКЛЮЧЕНИЯ РЕЖИМОВ
        // ==========================================

        // 1. Нажатие на "Просмотр" (mobs_see)
        seeModeBtn.setOnClickListener(v -> {
            // UI настройки кнопок
            seeModeBtn.setClickable(false);
            createModeBtn.setClickable(true);
            seeModeBtn.setBackgroundTintList(getResources().getColorStateList(R.color.spechial_elem)); // Активна
            createModeBtn.setBackgroundTintList(getResources().getColorStateList(R.color.back_elem));

            // ПОКАЗЫВАЕМ: Спиннер, charnick2
            mobsSpinner.setVisibility(View.VISIBLE);
            infoOutput.setVisibility(View.VISIBLE);

            // СКРЫВАЕМ: Поля создания, кнопку создания и подписи
            hpInput.setVisibility(View.GONE);
            kdInput.setVisibility(View.GONE);
            abilityInput.setVisibility(View.GONE);
            abilityInput2.setVisibility(View.GONE);
            createButton.setVisibility(View.GONE);
            hpLabel.setVisibility(View.GONE);
            kdLabel.setVisibility(View.GONE);
            abilityLabel.setVisibility(View.GONE);
            abilityLabel2.setVisibility(View.GONE);

            // ЗАГРУЖАЕМ список мобов
            loadMobsList();
        });

        // 2. Нажатие на "Создание" (mobs_create)
        createModeBtn.setOnClickListener(v -> {
            // UI настройки кнопок
            createModeBtn.setClickable(false);
            seeModeBtn.setClickable(true);
            createModeBtn.setBackgroundTintList(getResources().getColorStateList(R.color.spechial_elem)); // Активна
            seeModeBtn.setBackgroundTintList(getResources().getColorStateList(R.color.back_elem));

            // ПОКАЗЫВАЕМ: Поля создания, кнопку, подписи
            hpInput.setVisibility(View.VISIBLE);
            kdInput.setVisibility(View.VISIBLE);
            abilityInput.setVisibility(View.VISIBLE);
            abilityInput2.setVisibility(View.VISIBLE);
            createButton.setVisibility(View.VISIBLE);
            hpLabel.setVisibility(View.VISIBLE);
            kdLabel.setVisibility(View.VISIBLE);
            abilityLabel.setVisibility(View.VISIBLE);
            abilityLabel2.setVisibility(View.VISIBLE);

            // СКРЫВАЕМ: Спиннер и поле просмотра
            mobsSpinner.setVisibility(View.GONE);
            infoOutput.setVisibility(View.GONE);
        });

        // ==========================================
        // ЛОГИКА КНОПКИ СОЗДАНИЯ (R.id.button)
        // ==========================================
        createButton.setOnClickListener(v -> {
            String hp = hpInput.getText().toString();
            String kd = kdInput.getText().toString();
            String nameOrAbility = abilityInput.getText().toString(); // Используем это поле как Имя
            String characteristicsOrAbility = abilityInput2.getText().toString();

            JSONObject json = new JSONObject();
            try {
                // Важно: Серверу нужно имя ("name"). Берем его из поля abilityInput
                json.put("name", characteristicsOrAbility);
                json.put("Characteristics", nameOrAbility);
                json.put("Health", hp);
                json.put("ClassDefense", kd);
            } catch (Exception e) {
                e.printStackTrace();
            }

            API_Client.createMobs(json.toString(), new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(GM_Activity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        runOnUiThread(() -> {
                            Toast.makeText(GM_Activity.this, "Моб создан!", Toast.LENGTH_SHORT).show();
                            // Очистить поля
                            hpInput.setText("");
                            kdInput.setText("");
                            abilityInput.setText("");
                            abilityInput2.setText("");
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(GM_Activity.this, "Ошибка сервера: " + response.code(), Toast.LENGTH_SHORT).show());
                    }
                }
            });
        });

        // По умолчанию включаем режим "Просмотр"
        seeModeBtn.performClick();
    }

    // ==========================================
    // ЛОГИКА ЗАГРУЗКИ И ПРОСМОТРА
    // ==========================================
    private void loadMobsList() {
        API_Client.getAllMobs(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(GM_Activity.this, "Не удалось загрузить мобов", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String json = response.body().string();
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<MobModel>>(){}.getType();
                    List<MobModel> loaded = gson.fromJson(json, listType);

                    runOnUiThread(() -> {
                        mobsList.clear();
                        if (loaded != null) mobsList.addAll(loaded);
                        setupSpinner();
                    });
                }
            }
        });
    }

    private void setupSpinner() {
        ArrayList<String> names = new ArrayList<>();
        names.add("Выберите моба..."); // Заголовок

        for (MobModel m : mobsList) {
            // В список добавляем имя, чтобы было понятно кого выбирать
            names.add(m.name != null ? m.name : "Без имени (ID: " + m.id + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.custom_spinner, R.id.text1, names.toArray(new String[0]));
        adapter.setDropDownViewResource(R.layout.custom_spinner);
        mobsSpinner.setAdapter(adapter);

        mobsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    // position - 1, т.к. первый элемент это "Выберите моба..."
                    MobModel selected = mobsList.get(position - 1);

                    // Формируем текст для charnick2
                    String fullInfo = "Имя: " + selected.name + "\n" +
                            "Характеристики: " + selected.Characteristics + "\n" +
                            "HP: " + selected.Health + "\n" +
                            "КД: " + selected.ClassDefense;

                    infoOutput.setText(fullInfo);
                } else {
                    infoOutput.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Ничего не делаем
            }
        });
    }
}
