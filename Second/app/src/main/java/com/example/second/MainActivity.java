package com.example.second;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // URI для доступа к данным студентов через ContentProvider второго приложения
    private static final Uri STUDENTS_URI = Uri.parse(
            "content://site.sunmeat.helloworld.provider/students"
    );

    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView listView = findViewById(R.id.listView);

        // Колонки из Cursor, которые мы хотим отобразить
        String[] from = {"firstName", "lastName"};

        // ID текстовых полей в layout simple_list_item_2
        int[] to = {android.R.id.text1, android.R.id.text2};

        // Создаём адаптер для отображения данных из Cursor
        adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,  // встроенный layout с двумя строками
                null,                                 // курсор пока пустой
                from,
                to,
                0
        );

        listView.setAdapter(adapter);

        // Загружаем данные из ContentProvider
        loadStudents();
    }

    private void loadStudents() {
        Cursor cursor = null;
        try {
            // Запрашиваем все записи студентов через ContentResolver
            cursor = getContentResolver().query(
                    STUDENTS_URI,      // URI провайдера
                    null,              // все колонки
                    null,              // без условия WHERE
                    null,              // без аргументов
                    null               // без сортировки
            );

            if (cursor != null) {
                // Передаём курсор в адаптер → список автоматически обновится
                adapter.swapCursor(cursor);
            } else {
                Toast.makeText(this,
                        "Нет доступа к данным или второе приложение не установлено",
                        Toast.LENGTH_LONG).show();
            }

        } catch (SecurityException e) {
            // Срабатывает, если нет разрешения или провайдер не экспортирован
            Toast.makeText(this,
                    "Нет разрешения! Убедитесь, что первое приложение установлено и провайдер доступен",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Ошибка загрузки данных: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
        // Важно: не закрываем cursor вручную, т.к. SimpleCursorAdapter сам управляет им
        // (при смене курсора старый закрывается автоматически)
    }
}