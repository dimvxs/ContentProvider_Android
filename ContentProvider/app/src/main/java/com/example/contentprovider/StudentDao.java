package com.example.contentprovider;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * DAO (Data Access Object) — интерфейс, который отвечает за все операции с базой данных
 * для таблицы "students". Room автоматически генерирует реализацию этого интерфейса
 * во время компиляции.
 */
@Dao
public interface StudentDao {

    /**
     * Вставляет одного студента в таблицу
     *
     * @param student объект студента для вставки
     */
    @Insert
    void insert(Student student);

    /**
     * Возвращает всех студентов, отсортированных по фамилии (LiveData-версия).
     * LiveData позволяет наблюдать за изменениями данных и автоматически обновлять UI.
     *
     * @return LiveData со списком всех студентов
     */
    @Query("SELECT * FROM students ORDER BY lastName")
    LiveData<List<Student>> getAllStudents();

    /**
     * Удаляет всех студентов из таблицы
     */
    @Query("DELETE FROM students")
    void deleteAll();

    // ──────────────────────────────────────────────────────────────
    // Методы для синхронного (блокирующего) доступа — используются в ContentProvider
    // ──────────────────────────────────────────────────────────────

    /**
     * Возвращает всех студентов, отсортированных по фамилии (синхронная версия, возвращает List)
     *
     * @return список всех студентов
     */
    @Query("SELECT * FROM students ORDER BY lastName")
    List<Student> getAllStudentsBlockingList();

    /**
     * Возвращает всех студентов в виде Cursor (для использования в ContentProvider)
     *
     * @return Cursor со всеми студентами, отсортированными по фамилии
     */
    @Query("SELECT * FROM students ORDER BY lastName")
    Cursor getAllStudentsBlocking();

    /**
     * Возвращает одного студента по его ID в виде Cursor
     *
     * @param id идентификатор студента (_id)
     * @return Cursor с данными одного студента или пустой, если не найден
     */
    @Query("SELECT * FROM students WHERE _id = :id")
    Cursor getStudentByIdBlocking(long id);
}