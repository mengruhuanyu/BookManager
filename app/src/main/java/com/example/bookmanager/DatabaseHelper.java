package com.example.bookmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "BookManager.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_NAME = "books";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "year INTEGER)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // 添加书籍
    public boolean addBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", book.getTitle());
        values.put("author", book.getAuthor());
        values.put("year", book.getYear());

        // insert 方法会返回新行的 ID，如果 ID 为 -1 则说明插入失败
        long newRowId = db.insert("books", null, values);

        // 如果 newRowId 不等于 -1，说明插入成功，返回 true
        return newRowId != -1;
    }

    // 获取所有书籍
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, "id DESC");
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
            int year = cursor.getInt(cursor.getColumnIndexOrThrow("year"));
            list.add(new Book(id, title, author, year));
        }
        cursor.close();
        db.close();
        return list;
    }

    // 删除书籍
    public void deleteBook(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NAME, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 根据ID获取书籍（用于编辑）
    public Book getBookById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Book book = null;
        if (cursor.moveToFirst()) {
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
            int year = cursor.getInt(cursor.getColumnIndexOrThrow("year"));
            book = new Book(id, title, author, year);
        }
        cursor.close();
        db.close();
        return book;
    }

    // 更新书籍
    public boolean updateBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", book.getTitle());
        values.put("author", book.getAuthor());
        values.put("year", book.getYear());

        // update 方法返回受影响的行数
        // 如果行数大于 0，说明更新成功
        int rowsAffected = db.update("books", values, "id = ?", new String[]{String.valueOf(book.getId())});

        return rowsAffected > 0;
    }
}