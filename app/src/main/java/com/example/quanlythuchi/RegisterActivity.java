package com.example.quanlythuchi;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.FirebaseNetworkException;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtPass, edtRePass, edtEmail, edtName;
    private Button btnDangKy;
    private TextView tvLogin;
    private ProgressBar progressRegister;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_register);

        // Khởi tạo Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ
        edtPass = findViewById(R.id.edtPassReg);
        edtRePass = findViewById(R.id.edtRePassReg);
        edtEmail = findViewById(R.id.edtEmailReg);
        edtName = findViewById(R.id.edtNameReg);
        btnDangKy = findViewById(R.id.btnDangKy);
        tvLogin = findViewById(R.id.tvLoginLink);
        progressRegister = findViewById(R.id.progressRegister);

        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void handleRegister() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPass.getText().toString().trim();
        String rePass = edtRePass.getText().toString().trim();

        // 1. Validate dữ liệu
        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập Email");
            edtEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError(" Email không đúng định dạng");
            edtEmail.requestFocus();
            return;
        }

        if (pass.isEmpty()) {
            edtPass.setError("Vui lòng nhập mật khẩu");
            edtPass.requestFocus();
            return;
        }

        if (pass.length() < 6) {
            edtPass.setError("Mật khẩu phải từ 6 ký tự trở lên");
            edtPass.requestFocus();
            return;
        }

        if (!pass.equals(rePass)) {
            edtRePass.setError("Mật khẩu xác nhận không khớp");
            edtRePass.requestFocus();
            return;
        }

        // 2. Kiểm tra Internet
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Không có kết nối mạng!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Hiển thị Loading
        setLoading(true);

        // 4. Thực hiện đăng ký bằng Firebase
        mAuth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this, task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    handleRegisterError(task.getException());
                }
            });
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressRegister.setVisibility(View.VISIBLE);
            btnDangKy.setEnabled(false);
        } else {
            progressRegister.setVisibility(View.GONE);
            btnDangKy.setEnabled(true);
        }
    }

    private void handleRegisterError(Exception exception) {
        String message = "Đăng ký thất bại. Vui lòng thử lại!";

        if (exception instanceof FirebaseAuthUserCollisionException) {
            message = "Email này đã được sử dụng cho một tài khoản khác!";
        } else if (exception instanceof FirebaseAuthWeakPasswordException) {
            message = "Mật khẩu quá yếu!";
        } else if (exception instanceof FirebaseNetworkException) {
            message = "Lỗi kết nối mạng. Vui lòng kiểm tra lại!";
        } else if (exception != null) {
            message = exception.getMessage();
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}