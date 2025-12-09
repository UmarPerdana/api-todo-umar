package com.unimus.apitodo;

import androidx.appcompat.app.AlertDialog; // Import Dialog
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);
        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TodoAdapter(new ArrayList<>());
        rvTodo.setAdapter(adapter);

        loadTodo();

        btnAdd.setOnClickListener(v -> {
            String title = inputTodo.getText().toString().trim();

            // 1. Validasi Input Kosong/Pendek
            if (TextUtils.isEmpty(title)) {
                inputTodo.setError("Tugas tidak boleh kosong!");
                inputTodo.requestFocus();
                return;
            }

            if (title.length() < 3) {
                inputTodo.setError("Minimal 3 karakter!");
                inputTodo.requestFocus();
                return;
            }

            // 2. Tampilkan Dialog Konfirmasi sebelum menambah
            showAddConfirmationDialog(title);
        });
    }

    // Method khusus untuk menampilkan dialog konfirmasi tambah
    private void showAddConfirmationDialog(String title) {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Tambah")
                .setMessage("Apakah Anda yakin ingin menambahkan tugas: \"" + title + "\"?")
                .setPositiveButton("Ya, Tambah", (dialog, which) -> {
                    // Jika user pilih Ya, baru jalankan fungsi API
                    addTodo(title);
                })
                .setNegativeButton("Batal", (dialog, which) -> {
                    // Jika user pilih Batal, tutup dialog
                    dialog.dismiss();
                })
                .show();
    }

    private void addTodo(String title) {
        btnAdd.setEnabled(false);
        btnAdd.setText("Menyimpan...");

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                btnAdd.setEnabled(true);
                btnAdd.setText("Tambah");

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(MainActivity.this, "Berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    inputTodo.setText("");
                    inputTodo.setError(null);
                    loadTodo();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menyimpan", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                btnAdd.setEnabled(true);
                btnAdd.setText("Tambah");
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter = new TodoAdapter(response.body().getData());
                    rvTodo.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}