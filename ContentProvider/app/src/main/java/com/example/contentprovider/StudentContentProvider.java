package com.example.contentprovider;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import androidx.annotation.*;
import androidx.room.Room;
import java.util.Objects;

public class StudentContentProvider extends ContentProvider {

    // authority — это уникальное имя провайдера (должно совпадать в обоих приложениях!)
    public static final String AUTHORITY = "com.example.contentprovider";

    // пути доступа к ресурсам
    private static final String PATH_STUDENTS = "students";
    private static final String PATH_STUDENTS_ID = "students/#";

    // базовый URI для всех студентов
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + PATH_STUDENTS);

    // если пришёл Uri вида content://site.sunmeat.helloworld.provider/students → вернётся код 100
    // если пришёл Uri вида content://site.sunmeat.helloworld.provider/students/8 (любое число) → вернётся код 101
    private static final int CODE_STUDENTS = 100;
    private static final int CODE_STUDENT_ID = 101;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, PATH_STUDENTS, CODE_STUDENTS);
        uriMatcher.addURI(AUTHORITY, PATH_STUDENTS + "/#", CODE_STUDENT_ID);
    }

    private AppDatabase database;

    @Override
    public boolean onCreate() {
        // Инициализация базы данных Room
        database = Room.databaseBuilder(Objects.requireNonNull(getContext()).getApplicationContext(),
                        AppDatabase.class, "student_database")
                // .allowMainThreadQueries() // только для примера! в реальном коде — НЕ использовать!
                .build();
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection, @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {

        // Выборка данных в зависимости от типа URI
        Cursor cursor = switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS -> database.studentDao()
                    .getAllStudentsBlocking(); // синхронный метод в DAO (блокирующий)
            case CODE_STUDENT_ID -> {
                long id = ContentUris.parseId(uri);
                yield database.studentDao().getStudentByIdBlocking(id);
            }
            default -> throw new IllegalArgumentException("Неизвестный URI: " + uri);
        };

        // Регистрируем URI для наблюдения за изменениями (чтобы другие компоненты получали уведомления)
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }

        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        // Возвращает MIME-тип в зависимости от запрошенного URI
        return switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS -> "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + PATH_STUDENTS;
            case CODE_STUDENT_ID ->
                    "vnd.android.cursor.item/vnd." + AUTHORITY + "." + PATH_STUDENTS;
            default -> throw new IllegalArgumentException("Неизвестный URI: " + uri);
        };
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // Пока вставка извне не реализована (можно добавить при необходимости)
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        // Удаление пока не реализовано
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        // Обновление пока не реализовано
        return 0;
    }
}