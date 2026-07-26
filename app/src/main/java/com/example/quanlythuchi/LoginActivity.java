package com.example.quanlythuchi;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.FirebaseNetworkException;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUser, edtPass;
    private Button btnLogin, btnRegister;
    private TextView tvForgot;
    private ProgressBar progressLogin;
    private DatabaseHelper db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Khởi tạo Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ View
        edtUser = findViewById(R.id.edtUsernameLogin);
        edtPass = findViewById(R.id.edtPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvForgot = findViewById(R.id.tvForgotPassword);
        progressLogin = findViewById(R.id.progressLogin);

        db = new DatabaseHelper(this);

        // Nút Đăng nhập
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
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

        // Nút Quên mật khẩu
        tvForgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogNhapEmail();
            }
        });
    }

    private void handleLogin() {
        String email = edtUser.getText().toString().trim();
        String pass = edtPass.getText().toString().trim();

        // 1. Validate dữ liệu
        if (email.isEmpty()) {
            edtUser.setError("Vui lòng nhập Email");
            edtUser.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtUser.setError("Email không đúng định dạng");
            edtUser.requestFocus();
            return;
        }

        if (pass.isEmpty()) {
            edtPass.setError("Vui lòng nhập mật khẩu");
            edtPass.requestFocus();
            return;
        }

        // 2. Kiểm tra Internet
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Không có kết nối mạng. Vui lòng kiểm tra lại!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Loading Indicator
        setLoading(true);

        // Đăng nhập bằng Firebase Authentication
        mAuth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this, task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    // Đăng nhập thành công
                    saveUserSession(email);
                    Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Xử lý lỗi Việt hóa
                    handleLoginError(task.getException());
                }
            });
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressLogin.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);
            btnRegister.setEnabled(false);
        } else {
            progressLogin.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
            btnRegister.setEnabled(true);
        }
    }

    private void handleLoginError(Exception exception) {
        String message = "Đăng nhập thất bại. Vui lòng thử lại!";
        
        if (exception instanceof FirebaseAuthInvalidUserException) {
            message = "Tài khoản không tồn tại!";
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            message = "Mật khẩu không chính xác hoặc Email không hợp lệ!";
        } else if (exception instanceof FirebaseNetworkException) {
            message = "Lỗi kết nối mạng. Vui lòng thử lại sau!";
        } else if (exception != null) {
            message = exception.getMessage();
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void saveUserSession(String email) {
        android.content.SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor userEditor = userPrefs.edit();
        userEditor.putString("USERNAME", email);
        userEditor.apply();

        android.content.SharedPreferences appPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor appEditor = appPrefs.edit();
        appEditor.putLong("LAST_ACTIVE_TIME", System.currentTimeMillis());
        appEditor.apply();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() != null) {
            android.content.SharedPreferences appPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            long lastActiveTime = appPrefs.getLong("LAST_ACTIVE_TIME", 0);
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - lastActiveTime;

            if (elapsedTime > 900000) {
                mAuth.signOut();
                Toast.makeText(this, "Phiên đăng nhập hết hạn", Toast.LENGTH_LONG).show();
            } else {
                android.content.SharedPreferences.Editor editor = appPrefs.edit();
                editor.putLong("LAST_ACTIVE_TIME", currentTime);
                editor.apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }
    }

    private void showDialogNhapEmail() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Khôi phục mật khẩu");
        builder.setMessage("Nhập Email của bạn để nhận link đặt lại mật khẩu:");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        builder.setView(input);

        builder.setPositiveButton("GỬI LINK", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, 
                            "Link khôi phục đã được gửi! Vui lòng kiểm tra hộp thư của bạn.", 
                            Toast.LENGTH_LONG).show();
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Lỗi không xác định";
                        Toast.makeText(LoginActivity.this, "Lỗi: " + error, Toast.LENGTH_LONG).show();
                    }
                });
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}