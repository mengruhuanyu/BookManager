package com.example.bookmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddBookActivity extends AppCompatActivity {

    private EditText etTitle, etAuthor, etYear;
    private Button btnAdd; // 对应 XML 中的 btnAdd
    private DatabaseHelper dbHelper;

    private int bookId = -1; // 默认为 -1 表示添加新书

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        // 初始化数据库
        dbHelper = new DatabaseHelper(this);

        // 绑定控件 (注意 ID 必须与 XML 一致)
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etYear = findViewById(R.id.etYear);
        btnAdd = findViewById(R.id.btnAdd);

        // 检查是否是编辑模式
        if (getIntent() != null && getIntent().hasExtra("BOOK_ID")) {
            bookId = getIntent().getIntExtra("BOOK_ID", -1);
            btnAdd.setText("更新书籍"); // 改变按钮文字提示
            loadBookInfo(bookId);
        }

        // 设置点击事件
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBook();
            }
        });
    }

    // 加载旧数据用于编辑
    private void loadBookInfo(int id) {
        Book book = dbHelper.getBookById(id);
        if (book != null) {
            etTitle.setText(book.getTitle());
            etAuthor.setText(book.getAuthor());
            etYear.setText(String.valueOf(book.getYear()));
        }
    }

    // 保存或更新数据
    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        int year = Integer.parseInt(yearStr);

        if (bookId == -1) {
            // 添加新书
            boolean isSuccess = dbHelper.addBook(new Book(0, title, author, year));
            if (isSuccess) {
                Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
                finish(); // 关闭页面返回
            } else {
                Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show();
            }
        } else {
            // 更新旧书
            Book updatedBook = new Book(bookId, title, author, year);
            boolean isSuccess = dbHelper.updateBook(updatedBook);
            if (isSuccess) {
                Toast.makeText(this, "更新成功", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
}