package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // Tambahkan ini

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    // HAPUS: ImageView btnDelete; -> Ini tidak perlu ditaruh di sini, bikin bingung.

    public TodoAdapter(List<Todo> list) {
        this.list = list;
    }

    @NonNull // Tambahkan ini (Best Practice)
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Ambil data berdasarkan posisi
        Todo todo = list.get(position);

        holder.title.setText(todo.getTitle());

        // --- EDIT LOGIC ---
        holder.itemView.setOnClickListener(v -> {
            // PENTING: Gunakan getAdapterPosition() untuk posisi yang akurat saat async
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return; // Cek validitas

            AlertDialog.Builder dialog = new AlertDialog.Builder(v.getContext());
            dialog.setTitle("Edit Tugas");

            final EditText input = new EditText(v.getContext());
            input.setText(list.get(currentPos).getTitle());
            dialog.setView(input);

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString();

                ApiClient.getService().updateTodo(list.get(currentPos).getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                if (response.isSuccessful()) {
                                    list.get(currentPos).setTitle(newTitle);
                                    notifyItemChanged(currentPos);
                                    Toast.makeText(v.getContext(), "Berhasil update", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Gagal update", Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        // --- DELETE LOGIC ---
        holder.btnDelete.setOnClickListener(v -> {
            // PENTING: Gunakan getAdapterPosition()
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            ApiClient.getService().deleteTodo(list.get(currentPos).getId())
                    .enqueue(new Callback<BasicResponse>() {
                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                            if (response.isSuccessful()) {
                                list.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                // Penting: update sisa list agar urutannya benar lagi
                                notifyItemRangeChanged(currentPos, list.size());
                                Toast.makeText(v.getContext(), "Terhapus", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(v.getContext(), "Gagal hapus", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder { // Tambahkan 'static' (Best Practice)
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}