package com.example.dnd;

import static com.example.dnd.File_read.type_opis;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;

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

public class ShowActivity extends AppCompatActivity {

    // Внутренний класс для маппинга JSON ответа сервера
    // Поля должны совпадать с тем, что присылает сервер (Character.java на Spring)
    private static class CharacterModel {
        long id;
        String name;
        String race;
        String type;
        String archetype;
        String charnick;
    }

    private TextView AOname, AOrace, AOtype, AOArchtype, AOCharnick;
    private List<CharacterModel> characterList = new ArrayList<>(); // Список загруженных персонажей
    private CharacterModel selectedCharacter = null; // Текущий выбранный персонаж

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_show);

        // Инициализация полей
        AOname = findViewById(R.id.AOName);
        AOrace = findViewById(R.id.AORace);
        AOtype = findViewById(R.id.AOType);
        AOArchtype = findViewById(R.id.AOArchType);

        // 1. Загружаем список персонажей с сервера при старте
        fillNames();

        Button beck = findViewById(R.id.start);
        beck.setOnClickListener(v -> {
            Intent intent = new Intent(ShowActivity.this, MainActivity.class);
            startActivity(intent);
        });

//        // --- КНОПКА ОБНОВЛЕНИЯ (REP) ---
//        Button replace = findViewById(R.id.rep);
//        replace.setOnClickListener(v -> {
//            if (selectedCharacter == null) {
//                Toast.makeText(ShowActivity.this, "Персонаж не выбран", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            // Считываем текущие данные из TextView
//            String currentNameText = AOname.getText().toString();
//            String currentRaceText = AOrace.getText().toString();
//            String currentTypeText = AOtype.getText().toString();
//            String currentArchText = AOArchtype.getText().toString();
//
//            String cleanName = currentNameText.replace("Имя: ", "").trim();
//            String cleanRace = currentRaceText.replace("Раса: ", "").trim();
//            String cleanType = currentTypeText.replace("Класс: ", "").trim();
//            String cleanArch = currentArchText.replace("Архетип: ", "").trim();
//
//            // Используем старый ник, так как его нет в TextView (или добавьте TextView для него)
//            String cleanNick = selectedCharacter.charnick;
//
//            // Собираем JSON для отправки
//            JSONObject jsonObject = new JSONObject();
//            try {
//                jsonObject.put("name", cleanName);
//                jsonObject.put("race", cleanRace);
//                jsonObject.put("type", cleanType);
//                jsonObject.put("archetype", cleanArch);
//                jsonObject.put("charnick", cleanNick);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//
//            // Отправляем PUT запрос
//            API_Client.updateCharacter(selectedCharacter.id, jsonObject.toString(), new Callback() {
//                @Override
//                public void onFailure(Call call, IOException e) {
//                    runOnUiThread(() -> Toast.makeText(ShowActivity.this, "Ошибка обновления", Toast.LENGTH_SHORT).show());
//                }
//
//                @Override
//                public void onResponse(Call call, Response response) throws IOException {
//                    if (response.isSuccessful()) {
//                        runOnUiThread(() -> {
//                            Toast.makeText(ShowActivity.this, "Данные обновлены в БД!", Toast.LENGTH_SHORT).show();
//                            fillNames(); // Обновляем список, вдруг имя изменилось
//                        });
//                    } else {
//                        runOnUiThread(() -> Toast.makeText(ShowActivity.this, "Ошибка сервера: " + response.code(), Toast.LENGTH_SHORT).show());
//                    }
//                }
//            });
//        });

        // --- КНОПКА УДАЛЕНИЯ (DELETE) ---
        Button delite = findViewById(R.id.delite);
        delite.setOnClickListener(v -> {
            if (selectedCharacter != null) {
                // Вызываем API для удаления по ID
                API_Client.deleteCharacter(selectedCharacter.id, new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        runOnUiThread(() -> Toast.makeText(ShowActivity.this, "Ошибка удаления", Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        if (response.isSuccessful()) {
                            runOnUiThread(() -> {
                                Toast.makeText(ShowActivity.this, "Персонаж удален", Toast.LENGTH_SHORT).show();
                                // Очищаем поля
                                clearFields();
                                // Перезагружаем список
                                fillNames();
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(ShowActivity.this, "Не удалось удалить", Toast.LENGTH_SHORT).show());
                        }
                    }
                });
            } else {
                Toast.makeText(ShowActivity.this, "Сначала выберите персонажа", Toast.LENGTH_SHORT).show();
            }
        });

        // Логика кнопок отображения описания
        setupToggleButtons();
    }

    // Метод загрузки списка персонажей с сервера
    private void fillNames() {
        API_Client.getAllCharacters(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(ShowActivity.this, "Ошибка загрузки списка", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String json = response.body().string();

                    // Парсим JSON в список объектов CharacterModel
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<CharacterModel>>(){}.getType();
                    List<CharacterModel> serverList = gson.fromJson(json, listType);

                    runOnUiThread(() -> {
                        characterList.clear();
                        if (serverList != null) {
                            characterList.addAll(serverList);
                        }
                        updateSpinner();
                    });
                }
            }
        });
    }

    private void updateSpinner() {
        Spinner spinner = findViewById(R.id.names);

        // Создаем массив имен для спиннера
        ArrayList<String> spinnerNames = new ArrayList<>();
        spinnerNames.add("Выберите персонажа"); // Нулевой элемент

        for (CharacterModel ch : characterList) {
            spinnerNames.add(ch.name);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                ShowActivity.this,
                R.layout.custom_spinner,
                R.id.text1,
                spinnerNames.toArray(new String[0])
        );
        adapter.setDropDownViewResource(R.layout.custom_spinner);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    // position - 1, т.к. нулевой элемент - это "Выберите персонажа"
                    selectedCharacter = characterList.get(position - 1);
                    Fill(selectedCharacter);
                } else {
                    selectedCharacter = null;
                    clearFields();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // Заполнение полей данными выбранного персонажа
    @SuppressLint("SetTextI18n")
    private void Fill(CharacterModel ch) {
        TextView type_ops = findViewById(R.id.type_show);

        AOname.setText("Имя: " + ch.name);
        AOrace.setText("Раса: " + ch.race);
        AOtype.setText("Класс: " + ch.type);
        AOArchtype.setText("Архетип: " + ch.archetype);

        // Загрузка описания из файла (твоя старая логика)
        type_ops.setText(type_opis(ShowActivity.this, ch.type));
    }

    @SuppressLint("SetTextI18n")
    private void clearFields() {
        AOname.setText("Имя: ");
        AOrace.setText("Раса: ");
        AOtype.setText("Класс: ");
        AOArchtype.setText("Архетип: ");
        TextView type_ops = findViewById(R.id.type_show);
        type_ops.setText("");
    }

    private void setupToggleButtons() {
        ToggleButton race_b = findViewById(R.id.race_button);
        race_b.setOnClickListener(v -> {
            TextView t = findViewById(R.id.race_show);
            t.setVisibility(race_b.isChecked() ? View.VISIBLE : View.INVISIBLE);
        });

        ToggleButton type_b = findViewById(R.id.type_button);
        type_b.setOnClickListener(v -> {
            TextView t = findViewById(R.id.type_show);
            t.setVisibility(type_b.isChecked() ? View.VISIBLE : View.INVISIBLE);
        });
    }

    private void showAlertDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }
}