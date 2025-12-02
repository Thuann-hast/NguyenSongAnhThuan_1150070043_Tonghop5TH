package com.example.lab55;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ShoeAdapter shoeAdapter;
    private List<Shoe> shoeList;
    private ProgressBar progressBar;
    private com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lấy thông tin user từ Intent (nếu có)
        String fullName = getIntent().getStringExtra("FULL_NAME");
        if (fullName != null) {
            Toast.makeText(this, "Xin chào, " + fullName, Toast.LENGTH_LONG).show();
        }

        // Khởi tạo views
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Xử lý Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Đang ở trang chủ
                return true;
            } else if (itemId == R.id.nav_cart) {
                Toast.makeText(MainActivity.this, "Chức năng Giỏ hàng đang phát triển", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Toast.makeText(MainActivity.this, "Chức năng Tài khoản đang phát triển", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });

        // Cấu hình RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // Hiển thị 2 cột
        shoeList = new ArrayList<>();
        shoeAdapter = new ShoeAdapter(this, shoeList, new ShoeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Shoe shoe) {
                Toast.makeText(MainActivity.this, "Đã chọn: " + shoe.getName(), Toast.LENGTH_SHORT).show();
                // TODO: Chuyển sang màn hình chi tiết sản phẩm
            }

            @Override
            public void onAddToCartClick(Shoe shoe) {
                Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng: " + shoe.getName(), Toast.LENGTH_SHORT).show();
                // TODO: Thêm vào giỏ hàng trong database
            }
        });
        recyclerView.setAdapter(shoeAdapter);

        // Load dữ liệu từ database
        new LoadShoesTask().execute();
    }

    /**
     * AsyncTask để load danh sách giày từ database
     */
    private class LoadShoesTask extends AsyncTask<Void, Void, List<Shoe>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected List<Shoe> doInBackground(Void... voids) {
            return DatabaseHelper.getAllShoes();
        }

        @Override
        protected void onPostExecute(List<Shoe> shoes) {
            super.onPostExecute(shoes);
            progressBar.setVisibility(View.GONE);

            if (shoes != null && !shoes.isEmpty()) {
                shoeList.clear();
                shoeList.addAll(shoes);
                shoeAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(MainActivity.this, "Không có sản phẩm nào hoặc lỗi kết nối!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}