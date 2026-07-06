package com.example.quanlythuchi; // <--- SỬA TÊN PACKAGE THEO MÁY BẠN

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText edtUser, edtPass;
    Button btnLogin, btnRegister;
    TextView tvForgot; // Nút quên mật khẩu
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Ánh xạ View
        edtUser = findViewById(R.id.edtUsernameLogin);
        edtPass = findViewById(R.id.edtPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvForgot = findViewById(R.id.tvForgotPassword);

        db = new DatabaseHelper(this);

        // Nút Đăng nhập
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String user = edtUser.getText().toString();
                String pass = edtPass.getText().toString();

                if(user.equals("") || pass.equals("")) {
                    Toast.makeText(LoginActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                } else {
                    if(db.checkLogin(user, pass)) {
                        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("USERNAME", user); // Lưu tên người dùng
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Nút Đăng ký
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        // Nút Quên mật khẩu -> Bắt đầu quy trình 3 bước
        tvForgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogNhapEmail(); // Bước 1
            }
        });
    }

    // --- BƯỚC 1: DIALOG NHẬP EMAIL ---
    private void showDialogNhapEmail() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Khôi phục mật khẩu");
        builder.setMessage("Nhập Email bạn đã đăng ký để nhận mã:");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        builder.setView(input);

        builder.setPositiveButton("GỬI MÃ", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String email = input.getText().toString();
                if (email.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Kiểm tra email trong DB
                if (db.checkEmail(email)) {
                    // Giả lập gửi mã OTP
                    Toast.makeText(LoginActivity.this, "Mã xác nhận là: 123456", Toast.LENGTH_LONG).show();

                    // Sang bước 2
                    showDialogNhapMaOTP(email);
                } else {
                    Toast.makeText(LoginActivity.this, "Email này chưa được đăng ký!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- BƯỚC 2: DIALOG NHẬP MÃ OTP ---
    private void showDialogNhapMaOTP(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác thực");
        builder.setMessage("Nhập mã OTP vừa được gửi (Mã demo: 123456):");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("XÁC NHẬN", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String otp = input.getText().toString();
                // So sánh với mã cứng "123456"
                if (otp.equals("123456")) {
                    showDialogDoiMatKhau(email); // Mã đúng -> Sang bước 3
                } else {
                    Toast.makeText(LoginActivity.this, "Mã xác nhận sai!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.show();
    }

    // --- BƯỚC 3: DIALOG ĐẶT LẠI MẬT KHẨU ---
    private void showDialogDoiMatKhau(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Đặt lại mật khẩu");
        builder.setMessage("Nhập mật khẩu mới của bạn:");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("LƯU", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newPass = input.getText().toString();
                if (!newPass.isEmpty()) {
                    // Lưu mật khẩu mới vào DB
                    if (db.updatePassword(email, newPass)) {
                        Toast.makeText(LoginActivity.this, "Đổi mật khẩu thành công! Hãy đăng nhập lại.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "Lỗi hệ thống!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Mật khẩu không được để trống", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.show();
    }
}