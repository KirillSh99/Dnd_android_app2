package com.example.dnd;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.dnd.API_Client.API_Client;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;


public class MainActivity extends AppCompatActivity  {
    private String Newname, Newrace, Newtype, NewArchtype, Newcharnick;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            fillRace();
            fillType();

            Intent intent = getIntent();
            String receivedString = intent.getStringExtra("name");
            if(receivedString!=null){
                Newname = receivedString;
                replace();

            }
            return insets;

        });

        Button showButton = findViewById(R.id.show);
        showButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ShowActivity.class);
                startActivity(intent);
            }
        });



        Button add = findViewById(R.id.out);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText nameEditText = findViewById(R.id.name);
                EditText charnickEditText = findViewById(R.id.charnick);
                Spinner r = findViewById(R.id.race);
                Spinner t = findViewById(R.id.type);
                Spinner at = findViewById(R.id.archetype);

                String name = nameEditText.getText().toString();
                String charnick = charnickEditText.getText().toString();

                String race = (r.getSelectedItem() != null) ? r.getSelectedItem().toString() : "";
                String type = (t.getSelectedItem() != null) ? t.getSelectedItem().toString() : "";
                String archetype = (at.getSelectedItem() != null) ? at.getSelectedItem().toString() : "";

                if (name.isEmpty() || race.isEmpty() || type.isEmpty() || charnick.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Пожалуйста, заполните все обязательные поля", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("name", name);
                    jsonObject.put("race", race);
                    jsonObject.put("type", type);
                    jsonObject.put("archetype", archetype);
                    jsonObject.put("charnick", charnick);
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }

                String jsonBody = jsonObject.toString();
                Log.d("API_SEND", "Отправляем данные: " + jsonBody); // Логируем для отладки

                // 4. Асинхронный запрос на сервер (аналог fetch)
                API_Client.createCharacter(jsonBody, new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        // Ошибка сети (аналог catch (error) в JS)
                        runOnUiThread(() -> {
                            Toast.makeText(MainActivity.this, "Ошибка соединения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e("API_ERROR", e.getMessage());
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        // Обработка ответа
                        if (response.isSuccessful()) {
                            // Успех (аналог const data = await response.json())
                            final String responseData = response.body().string();
                            runOnUiThread(() -> {
                                Toast.makeText(MainActivity.this, "Персонаж создан!", Toast.LENGTH_SHORT).show();
                                Log.d("API_SUCCESS", "Ответ сервера: " + responseData);

                                // Перезагрузка активити для сброса полей (опционально)
                                Intent intent = getIntent();
                                finish();
                                startActivity(intent);
                            });
                        } else {
                            // Ошибка сервера (например, 400 или 500)
                            final String errorMsg = response.message();
                            runOnUiThread(() -> {
                                Toast.makeText(MainActivity.this, "Ошибка сервера: " + response.code(), Toast.LENGTH_SHORT).show();
                                Log.e("API_FAIL", "Code: " + response.code() + ", Msg: " + errorMsg);
                            });
                        }
                    }
                });
            }
        });

//        TextView text = findViewById(R.id.mainText);
//        back.setOnClickListener(v -> text.setText(String.valueOf(Alert())));

    }



    private String Alert(){
        String fileContent = File_read.readTextFile(this, "types/Варвар");
        return fileContent;
    }

    private void replace(){
        DataBase db = DataBase.getInstance(MainActivity.this);
        DAO dao = db.Dao();

        EditText  NN = findViewById(R.id.name);
        NN.setText(Newname);

        new Thread(() -> {
            Characters ch = dao.getone(Newname);
            Newrace=ch.race;
            Newtype=ch.type;
            NewArchtype=ch.archetype;
            Newcharnick=ch.charnick;

        }).start();

        EditText  charn = findViewById(R.id.charnick);
        charn.setText(Newcharnick);

    }
    private void fillRace(){
        String fileRace = File_read.readTextFile(this, "races");
        String[] Race=fileRace.split(";");
        Spinner spinner = findViewById(R.id.race);
        int currentPosition = spinner.getSelectedItemPosition();
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(
                this,
                R.layout.custom_spinner,
                R.id.text1,
                Race
        );
        adapter.setDropDownViewResource(R.layout.custom_spinner);
        spinner.setAdapter(adapter);
        if (currentPosition >= 0 && currentPosition < Race.length) {
            spinner.setSelection(currentPosition);
        }
    }
    private void fillType() {
        String fileRace = File_read.readTextFile(this, "type_list");
        String[] Race = fileRace.split(";");
        Spinner spinner = findViewById(R.id.type);
        int currentPosition = spinner.getSelectedItemPosition();
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                R.layout.custom_spinner,
                R.id.text1,
                Race
        );
        adapter.setDropDownViewResource(R.layout.custom_spinner);
        spinner.setAdapter(adapter);

        if (currentPosition >= 0 && currentPosition < Race.length) {
            spinner.setSelection(currentPosition);
        }

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = parent.getItemAtPosition(position).toString();
                if (!selectedItem.equals("Выбор класса:")) {
                    fillArchType(selectedItem);
                }
                else {
                    Spinner spinner = findViewById(R.id.archetype);
                    spinner.setVisibility(View.GONE);
                    TextView charn = findViewById(R.id.charn);
                    charn.setVisibility(View.GONE);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }
    private void fillArchType(String type){
        String filearchetype = File_read.findArchetype(this, "types/"+type);
        if(filearchetype!=null){
            String[] Race = filearchetype.split(", ");
            Spinner spinner = findViewById(R.id.archetype);
            int currentPosition = spinner.getSelectedItemPosition();
            ArrayAdapter<String> adapter=new ArrayAdapter<String>(
                    this,
                    R.layout.custom_spinner,
                    R.id.text1,
                    Race
            );
            adapter.setDropDownViewResource(R.layout.custom_spinner);
            spinner.setAdapter(adapter);
            if (currentPosition >= 0 && currentPosition < Race.length) {
                spinner.setSelection(currentPosition);
            }
            spinner.setVisibility(View.VISIBLE);
            TextView charn = findViewById(R.id.charn);
            charn.setVisibility(View.VISIBLE);
        }
    }
}