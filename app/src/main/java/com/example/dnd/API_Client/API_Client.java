//package com.example.dnd.API_Client;
//import okhttp3.OkHttpClient;
//import okhttp3.Request;
//import okhttp3.Response;
//import okhttp3.Call;
//import okhttp3.Callback;
//import java.io.IOException;
//import java.util.concurrent.TimeUnit;
//public class API_Client {
//    private static final String BASE_URL = "http://10.1.144.77:8080"   /*"http://192.168.0.188:8080"*/;  // Замените на ваш IP/URL
//    private static OkHttpClient client;
//
//    static {
//        client = new OkHttpClient.Builder()
//                .connectTimeout(10, TimeUnit.SECONDS)  // Таймаут подключения
//                .readTimeout(10, TimeUnit.SECONDS)     // Таймаут чтения
//                .build();
//    }
//    public static void get(String hello, Callback callback) {
//        Request request = new Request.Builder()
//                .url(BASE_URL + "/hell")  // Пример: "/api/users"
//                .get()
//                .build();
//
//        client.newCall(request).enqueue(callback);
//    }
//
//    // Метод для POST-запроса (добавьте, если нужно)
//    public static void post(String hello, String jsonBody, Callback callback) {
//        okhttp3.MediaType JSON = okhttp3.MediaType.get("application/json; charset=utf-8");
//        okhttp3.RequestBody body = okhttp3.RequestBody.create(jsonBody, JSON);
//
//        Request request = new Request.Builder()
//                .url(BASE_URL + "/api/hello")
//                .post(body)
//                .build();
//
//        client.newCall(request).enqueue(callback);
//    }
//
//
//
//}

package com.example.dnd.API_Client;

import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.RequestBody;
import okhttp3.MediaType;
import okhttp3.Call;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class API_Client {
    private static final String BASE_URL = "https://serverforctf-production.up.railway.app";
    private static OkHttpClient client;

    static {
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)  // Таймаут подключения
                .readTimeout(10, TimeUnit.SECONDS)     // Таймаут чтения
                .build();
    }

    // Получить все способности
    public static void getAllAbilities(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/A/abilities")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Получить имена способностей
    public static void getAllAbilitiesNames(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/A/names")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Создать новую способность
    public static void createAbility(String jsonBody, Callback callback) {
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/A")
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Удалить способность по id
    public static void deleteAbility(Long id, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/A/" + id)
                .delete()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Получить всех персонажей
    public static void getAllCharacters(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/C/hell")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Получить имена персонажей
    public static void getAllCharacterNames(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/C/names")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Создать нового персонажа
    public static void createCharacter(String jsonBody, Callback callback) {
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/C")
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Обновить персонажа по id
    public static void updateCharacter(Long id, String jsonBody, Callback callback) {
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/C/" + id)
                .put(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Удалить персонажа по id
    public static void deleteCharacter(Long id, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/C/" + id)
                .delete()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Получить всех мобов
    public static void getAllMobs(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/M/mobs")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Получить имена мобов
    public static void getAllMobsNames(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/M/names")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Создать моба
    public static void createMobs(String jsonBody, Callback callback) {
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/M")
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Удалить моба по id
    public static void deleteMobs(Long id, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/M/" + id)
                .delete()
                .build();
        client.newCall(request).enqueue(callback);
    }

    public static void test(Callback callback) {
        String url = BASE_URL + "/test";

        Request request = new Request.Builder()
                .url(url)
                .build();

        OkHttpClient client = new OkHttpClient();
        client.newCall(request).enqueue(callback);
    }

    public static void getTest(Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/test")
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // --- Методы для Mobs_Ability (/MA) ---

    // Получить способности конкретного моба по его ID
    public static void getMobsAbilitiesByMobId(Long mobId, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/MA/mobs/" + mobId)
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    // Создать связь Моб-Способность (привязать способность к мобу)
    public static void createMobsAbility(String jsonBody, Callback callback) {
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/MA")
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }
}
