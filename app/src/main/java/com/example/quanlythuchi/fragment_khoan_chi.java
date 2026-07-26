package com.example.quanlythuchi;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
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

import com.example.quanlythuchi.Adapter.KhoanChiAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;

public class fragment_khoan_chi extends Fragment {

    ListView lvKhoanChi;
    FloatingActionButton fab;
    ImageView imgMore; // Nút menu
    ArrayList<KhoanChi> arrayList;
    KhoanChiAdapter adapter;
    DatabaseHelper db;
    String currentUsername = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_khoan_chi, container, false);

        lvKhoanChi = view.findViewById(R.id.lvKhoanChi);
        fab = view.findViewById(R.id.fab_khoan_chi);
        imgMore = view.findViewById(R.id.imgMore); // Ánh xạ

        db = new DatabaseHelper(getContext());

        SharedPreferences prefs = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", "");

        loadData();

        fab.setOnClickListener(v -> showDialogThemOrSua(null));

        lvKhoanChi.setOnItemClickListener((parent, view1, position, id) -> {
            KhoanChi khoanChi = arrayList.get(position);
            showDialogTuyChon(khoanChi);
        });

        // [MỚI] Xử lý nút Menu góc phải
        imgMore.setOnClickListener(v -> showOptionMenu(v));

        return view;
    }

    private void loadData() {
        arrayList = db.getAllKhoanChi(currentUsername);

        // Tính tổng tiền theo từng danh mục
        HashMap<String, Long> categoryTotals = new HashMap<>();
        for (KhoanChi chi : arrayList) {
            String cat = chi.getCategory();
            long amount = 0;
            try { amount = Long.parseLong(chi.getTien()); } catch (Exception e) {}

            if (categoryTotals.containsKey(cat)) {
                categoryTotals.put(cat, categoryTotals.get(cat) + amount);
            } else {
                categoryTotals.put(cat, amount);
            }
        }

        adapter = new KhoanChiAdapter(getContext(), R.layout.dong_khoan_chi, arrayList, categoryTotals);
        lvKhoanChi.setAdapter(adapter);
    }

    // --- [MỚI] HÀM HIỂN THỊ MENU GÓC PHẢI ---
    private void showOptionMenu(View view) {
        PopupMenu popup = new PopupMenu(getContext(), view);
        popup.getMenu().add(0, 1, 0, "Sắp xếp theo Ngày (Mới nhất)");
        popup.getMenu().add(0, 2, 0, "Sắp xếp theo Tiền (Cao -> Thấp)");

        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    Collections.sort(arrayList, (o1, o2) -> o2.getNgay().compareTo(o1.getNgay()));
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "Đã sắp xếp theo ngày", Toast.LENGTH_SHORT).show();
                    return true;
                case 2:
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

    // --- MENU SỬA/XÓA ---
    private void showDialogTuyChon(KhoanChi khoanChi) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_chuc_nang, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        View btnSua = view.findViewById(R.id.btnChonSua);
        View btnXoa = view.findViewById(R.id.btnChonXoa);

        btnSua.setOnClickListener(v -> {
            dialog.dismiss();
            showDialogThemOrSua(khoanChi);
        });

        btnXoa.setOnClickListener(v -> {
            dialog.dismiss();
            showDialogXacNhanXoa(khoanChi);
        });

        dialog.show();
    }

    // --- THÊM/SỬA ---
    private void showDialogThemOrSua(KhoanChi khoanChi) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_them_khoan_chi, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        EditText edtTen = view.findViewById(R.id.edtTenChi);
        EditText edtTien = view.findViewById(R.id.edtTienChi);
        TextView tvNgay = view.findViewById(R.id.tvNgayChi);
        Spinner spinnerCategory = view.findViewById(R.id.spinnerCategory);
        Button btnLuu = view.findViewById(R.id.btnLuuChi);
        Button btnHuy = view.findViewById(R.id.btnHuyChi);

        // Danh sách danh mục Chi
        String[] categories = {"Ăn uống", "Mua sắm", "Di chuyển", "Hóa đơn", "Chi cố định", "Chi phát sinh (Quỹ...)", "Khác"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        final Calendar calendar = Calendar.getInstance();
        final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        if (khoanChi != null) {
            edtTen.setText(khoanChi.getTen());
            edtTien.setText(khoanChi.getTien());
            tvNgay.setText(khoanChi.getNgay());
            btnLuu.setText("CẬP NHẬT");

            // Chọn lại danh mục cũ
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(khoanChi.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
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
                if (khoanChi == null) {
                    if (db.addKhoanChi(ten, tien, ngay, currentUsername, category)) {
                        Toast.makeText(getContext(), "Đã thêm!", Toast.LENGTH_SHORT).show();
                        loadData();
                        dialog.dismiss();
                    }
                } else {
                    if (db.updateKhoanChi(khoanChi.getId(), ten, tien, ngay, category)) {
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

    private void showDialogXacNhanXoa(KhoanChi khoanChi) {
        new AlertDialog.Builder(getContext())
                .setTitle("Cảnh báo")
                .setMessage("Bạn chắc chắn muốn xóa: " + khoanChi.getTen() + "?")
                .setPositiveButton("XÓA", (dialog, which) -> {
                    if (db.deleteKhoanChi(khoanChi.getId())) {
                        Toast.makeText(getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                })
                .setNegativeButton("HỦY", null)
                .show();
    }
}