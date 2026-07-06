package com.example.quanlythuchi; // <--- Kiểm tra tên package

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText edtUser, edtPass, edtRePass, edtName, edtPhone, edtEmail;
    Button btnDangKy;
    TextView tvLogin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_register);
        // --------------------------

        // Ánh xạ
        edtUser = findViewById(R.id.edtUserReg);
        edtPass = findViewById(R.id.edtPassReg);
        edtRePass = findViewById(R.id.edtRePassReg);
        edtName = findViewById(R.id.edtNameReg);
        edtPhone = findViewById(R.id.edtPhoneReg);
        edtEmail = findViewById(R.id.edtEmailReg);
        btnDangKy = findViewById(R.id.btnDangKy);
        tvLogin = findViewById(R.id.tvLoginLink);

        db = new DatabaseHelper(this);

        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String user = edtUser.getText().toString();
                String pass = edtPass.getText().toString();
                String rePass = edtRePass.getText().toString();
                String name = edtName.getText().toString();
                String phone = edtPhone.getText().toString();
                String email = edtEmail.getText().toString();

                if (user.equals("") || pass.equals("") || rePass.equals("") || name.equals("") || email.equals("")) {
                    Toast.makeText(RegisterActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                } else if (!pass.equals(rePass)) {
                    Toast.makeText(RegisterActivity.this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                }
                // Nếu báo đỏ ở checkUsername -> Xem Bước 2 bên dưới
                else if (db.checkUsername(user)) {
                    Toast.makeText(RegisterActivity.this, "Tài khoản đã tồn tại!", Toast.LENGTH_SHORT).show();
                } else {
                    boolean insert = db.insertUser(user, pass, name, phone, email);
                    if (insert) {
                        Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Đăng ký thất bại!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}