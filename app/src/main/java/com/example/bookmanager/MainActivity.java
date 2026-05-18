package com.example.bookmanager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private DatabaseHelper dbHelper;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookAdapter(null);
        recyclerView.setAdapter(adapter);

        // 设置适配器的点击监听
        adapter.setOnItemClickListener(new BookAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Book book) {
                // 跳转到编辑页面，携带书籍ID
                Intent intent = new Intent(MainActivity.this, AddBookActivity.class);
                intent.putExtra("BOOK_ID", book.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Book book) {
                // 执行删除
                dbHelper.deleteBook(book.getId());
                Toast.makeText(MainActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                loadBookData(); // 刷新列表
            }
        });

        // 添加按钮点击
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddBookActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookData();
    }

    private void loadBookData() {
        List<Book> books = dbHelper.getAllBooks();
        adapter.updateData(books);
    }
}