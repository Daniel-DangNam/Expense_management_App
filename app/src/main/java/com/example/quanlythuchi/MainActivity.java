package com.example.quanlythuchi;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    FloatingActionButton fabChatAI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ thanh điều hướng
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fabChatAI = findViewById(R.id.fabChatAI);

        // Mặc định khi mở App sẽ load màn hình Khoản Thu
        loadFragment(new fragment_khoan_thu());

        // Bắt sự kiện bấm nút Chat AI
        fabChatAI.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        // Bắt sự kiện bấm vào thanh điều hướng
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_thu) {
                selectedFragment = new fragment_khoan_thu();
            } else if (id == R.id.nav_chi) {
                selectedFragment = new fragment_khoan_chi();
            } else if (id == R.id.nav_thongke) {
                selectedFragment = new fragment_thong_ke();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });

        // Hiển thị xin chào (Optional)
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = prefs.getString("USERNAME", "Bạn");
        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Xin chào, " + name);
        }
    }

    // Hàm hỗ trợ chuyển đổi Fragment
    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.frame_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    // --- TẠO MENU ĐĂNG XUẤT TRÊN GÓC PHẢI ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // --- XỬ LÝ ĐĂNG XUẤT (QUAN TRỌNG ĐỂ XÓA DỮ LIỆU CŨ) ---
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất không?")
                .setPositiveButton("CÓ", (dialog, which) -> {
                    // 1. Đăng xuất Firebase (QUAN TRỌNG)
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

                    // 2. Xóa sạch các thông tin lưu trong máy
                    // Lấy username hiện tại trước khi xóa
                    SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    String currentUsername = userPrefs.getString("USERNAME", "");

// XÓA SẠCH LỊCH SỬ CHAT CỦA USER NÀY
                    SharedPreferences chatPrefs = getSharedPreferences("ChatHistory_" + currentUsername, MODE_PRIVATE);
                    chatPrefs.edit().clear().apply();

// Sau đó thực hiện các lệnh đăng xuất của bạn (chuyển qua LoginActivity)
// ...

                    // 3. Chuyển về màn hình đăng nhập
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("KHÔNG", null)
                .show();
    }
}