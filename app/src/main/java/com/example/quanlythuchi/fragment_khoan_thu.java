package com.example.quanlythuchi;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;

import com.example.quanlythuchi.Adapter.KhoanThuAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class fragment_khoan_thu extends Fragment {

    ListView lvKhoanThu;
    FloatingActionButton fab;
    ImageView imgMore; // Nút 3 chấm/tam giác ở góc
    ArrayList<KhoanThu> arrayList;
    KhoanThuAdapter adapter;
    DatabaseHelper db;
    String currentUsername = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_khoan_thu, container, false);

        // 1. Ánh xạ
        lvKhoanThu = view.findViewById(R.id.lvKhoanThu);
        fab = view.findViewById(R.id.fab_khoan_thu);
        imgMore = view.findViewById(R.id.imgMore); // Ánh xạ nút góc phải

        db = new DatabaseHelper(getContext());

        // 2. Lấy User hiện tại
        SharedPreferences prefs = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", "");

        loadData();

        // 3. Sự kiện nút Thêm (+)
        fab.setOnClickListener(v -> showDialogThemOrSua(null));

        // 4. Sự kiện bấm vào dòng (Hiện menu Sửa/Xóa)
        lvKhoanThu.setOnItemClickListener((parent, view1, position, id) -> {
            KhoanThu khoanThu = arrayList.get(position);
            showDialogTuyChon(khoanThu);
        });

        // 5. [MỚI] Sự kiện bấm nút góc phải (Menu Sắp xếp)
        imgMore.setOnClickListener(v -> showOptionMenu(v));

        return view;
    }

    private void loadData() {
        arrayList = db.getAllKhoanThu(currentUsername);
        
        // Tính tổng tiền theo từng danh mục
        HashMap<String, Long> categoryTotals = new HashMap<>();
        for (KhoanThu thu : arrayList) {
            String cat = thu.getCategory();
            long amount = 0;
            try { amount = Long.parseLong(thu.getTien()); } catch (Exception e) {}
            
            if (categoryTotals.containsKey(cat)) {
                categoryTotals.put(cat, categoryTotals.get(cat) + amount);
            } else {
                categoryTotals.put(cat, amount);
            }
        }

        adapter = new KhoanThuAdapter(getContext(), R.layout.dong_khoan_thu, arrayList, categoryTotals);
        lvKhoanThu.setAdapter(adapter);
    }

    // --- [MỚI] HÀM HIỂN THỊ MENU GÓC PHẢI ---
    private void showOptionMenu(View view) {
        PopupMenu popup = new PopupMenu(getContext(), view);
        // Thêm các lựa chọn
        popup.getMenu().add(0, 1, 0, "Sắp xếp theo Ngày (Mới nhất)");
        popup.getMenu().add(0, 2, 0, "Sắp xếp theo Tiền (Cao -> Thấp)");

        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: // Sắp xếp ngày
                    Collections.sort(arrayList, (o1, o2) -> o2.getNgay().compareTo(o1.getNgay()));
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "Đã sắp xếp theo ngày", Toast.LENGTH_SHORT).show();
                    return true;
                case 2: // Sắp xếp tiền
                    Collections.sort(arrayList, (o1, o2) -> {
                        long t1 = Long.parseLong(o1.getTien());
                        long t2 = Long.parseLong(o2.getTien());
                        return Long.compare(t2, t1);
                    });
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "Đã sắp xếp theo tiền", Toast.LENGTH_SHORT).show();
                    return true;
            }
            return false;
        });
        popup.show();
    }

    // --- MENU SỬA/XÓA TỪNG DÒNG ---
    private void showDialogTuyChon(KhoanThu khoanThu) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_chuc_nang, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        View btnSua = view.findViewById(R.id.btnChonSua);
        View btnXoa = view.findViewById(R.id.btnChonXoa);

        btnSua.setOnClickListener(v -> {
            dialog.dismiss();
            showDialogThemOrSua(khoanThu);
        });

        btnXoa.setOnClickListener(v -> {
            dialog.dismiss();
            showDialogXacNhanXoa(khoanThu);
        });

        dialog.show();
    }

    // --- HÀM THÊM HOẶC SỬA ---
    private void showDialogThemOrSua(KhoanThu khoanThu) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_them_khoan_thu, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        EditText edtTen = view.findViewById(R.id.edtTenThu);
        EditText edtTien = view.findViewById(R.id.edtTienThu);
        TextView tvNgay = view.findViewById(R.id.tvNgayThu);
        Spinner spinnerCategory = view.findViewById(R.id.spinnerCategory);
        Button btnLuu = view.findViewById(R.id.btnLuuThu);
        Button btnHuy = view.findViewById(R.id.btnHuyThu);

        // Danh sách danh mục Thu
        String[] categories = {"Lương", "Thưởng", "Đầu tư", "Tiền lãi", "Khác"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        final Calendar calendar = Calendar.getInstance();
        final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        if (khoanThu != null) { // Chế độ Sửa
            edtTen.setText(khoanThu.getTen());
            edtTien.setText(khoanThu.getTien());
            tvNgay.setText(khoanThu.getNgay());
            btnLuu.setText("CẬP NHẬT");

            // Chọn lại danh mục cũ
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(khoanThu.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else { // Chế độ Thêm
            tvNgay.setText(sdf.format(calendar.getTime()));
            btnLuu.setText("LƯU");
            spinnerCategory.setSelection(categories.length - 1); // Mặc định là Khác
        }

        tvNgay.setOnClickListener(v -> {
            new DatePickerDialog(getContext(), (view1, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                tvNgay.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnLuu.setOnClickListener(v -> {
            String ten = edtTen.getText().toString();
            String tien = edtTien.getText().toString();
            String ngay = tvNgay.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString();

            if (ten.isEmpty() || tien.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            } else {
                if (khoanThu == null) {
                    if (db.addKhoanThu(ten, tien, ngay, currentUsername, category)) {
                        Toast.makeText(getContext(), "Đã thêm!", Toast.LENGTH_SHORT).show();
                        loadData();
                        dialog.dismiss();
                    }
                } else {
                    if (db.updateKhoanThu(khoanThu.getId(), ten, tien, ngay, category)) {
                        Toast.makeText(getContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show();
                        loadData();
                        dialog.dismiss();
                    }
                }
            }
        });

        btnHuy.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDialogXacNhanXoa(KhoanThu khoanThu) {
        new AlertDialog.Builder(getContext())
                .setTitle("Cảnh báo")
                .setMessage("Bạn chắc chắn muốn xóa: " + khoanThu.getTen() + "?")
                .setPositiveButton("XÓA", (dialog, which) -> {
                    if (db.deleteKhoanThu(khoanThu.getId())) {
                        Toast.makeText(getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                })
                .setNegativeButton("HỦY", null)
                .show();
    }
}