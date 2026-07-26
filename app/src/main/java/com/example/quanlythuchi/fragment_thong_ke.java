package com.example.quanlythuchi; // <--- KIỂM TRA TÊN PACKAGE

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class fragment_thong_ke extends Fragment {

    TextView tvTongThu, tvTongChi, tvSoDu, tvThoiGian;
    FloatingActionButton fab;
    PieChart pieChart;
    BarChart barChart;
    ImageView imgMore;
    DatabaseHelper db;

    String currentMonth = "";
    String currentYear = "";
    String currentUsername = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_thong_ke, container, false);

        // 1. Ánh xạ View
        tvTongThu = view.findViewById(R.id.tvTongThu);
        tvTongChi = view.findViewById(R.id.tvTongChi);
        tvSoDu = view.findViewById(R.id.tvSoDu);
        tvThoiGian = view.findViewById(R.id.tvThoiGianHienTai);
        fab = view.findViewById(R.id.fab_thong_ke);
        pieChart = view.findViewById(R.id.pieChart);
        barChart = view.findViewById(R.id.barChart);
        imgMore = view.findViewById(R.id.imgMore);

        db = new DatabaseHelper(getContext());

        // 2. Khởi tạo biểu đồ
        setupPieChart();

        // 3. LẤY USERNAME TỪ BỘ NHỚ
        SharedPreferences prefs = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", "");

        // 3. Load dữ liệu tháng hiện tại
        loadThongKeHienTai();

        // 4. Sự kiện nút Lọc thời gian
        fab.setOnClickListener(v -> showDialogChonThoiGian());

        // 5. Sự kiện nút Menu (Chốt sổ / Đăng xuất)
        imgMore.setOnClickListener(v -> showPopupMenu(v));

        return view;
    }

    private void loadThongKeHienTai() {
        Calendar cal = Calendar.getInstance();
        int thang = cal.get(Calendar.MONTH) + 1;
        int nam = cal.get(Calendar.YEAR);
        tinhToanVaHienThi(String.valueOf(thang), String.valueOf(nam));
    }

    // --- XỬ LÝ MENU GÓC PHẢI ---
    private void showPopupMenu(View view) {
        PopupMenu popup = new PopupMenu(getContext(), view);
        // Đảm bảo bạn đã tạo file res/menu/menu_logout.xml
        popup.getMenuInflater().inflate(R.menu.menu_logout, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            // 1. CHỐT SỔ
            if (item.getItemId() == R.id.menu_chot_so) {
                if (currentMonth.isEmpty()) {
                    Toast.makeText(getContext(), "Vui lòng chọn 1 tháng cụ thể để chốt!", Toast.LENGTH_LONG).show();
                } else {
                    showChotSoDialog();
                }
                return true;
            }
            // 2. ĐĂNG XUẤT
            else if (item.getItemId() == R.id.menu_dang_xuat) {
                xulyDangXuat();
                return true;
            }
            return false;
        });
        popup.show();
    }

    // --- HÀM XỬ LÝ ĐĂNG XUẤT ---
    private void xulyDangXuat() {
        new AlertDialog.Builder(getContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("CÓ", (dialog, which) -> {
                    // 1. Đăng xuất Firebase (QUAN TRỌNG)
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

                    // 2. Xóa các SharedPreferences
                    SharedPreferences userPrefs = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                    userPrefs.edit().clear().apply();

                    SharedPreferences appPrefs = getActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    appPrefs.edit().clear().apply();

                    // 3. Chuyển về màn hình Login & Xóa lịch sử Activity
                    Intent intent = new Intent(getContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish();
                })
                .setNegativeButton("KHÔNG", null)
                .show();
    }

    // --- HÀM XỬ LÝ CHỐT SỔ ---
    private void showChotSoDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Chốt sổ tháng " + currentMonth + "/" + currentYear)
                .setMessage("Hành động này sẽ:\n1. Lưu Tổng kết vào Lịch sử.\n2. XÓA SẠCH chi tiết thu/chi của tháng này.\n\nBạn có chắc không?")
                .setPositiveButton("ĐỒNG Ý", (dialog, which) -> {
                    // Gọi hàm chốt sổ kèm Username
                    db.chotSoThang(currentMonth, currentYear, currentUsername);
                    Toast.makeText(getContext(), "Đã chốt sổ thành công!", Toast.LENGTH_SHORT).show();

                    // Load lại để thấy dữ liệu đã được reset
                    tinhToanVaHienThi(currentMonth, currentYear);
                })
                .setNegativeButton("HỦY", null)
                .show();
    }

    // --- VẼ BIỂU ĐỒ CỘT (SO SÁNH 12 THÁNG) ---
    private void setupBarChart(String year) {
        long[] data = db.getMonthlyExpenseByYear(year, currentUsername);
        ArrayList<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, data[i]));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Chi tiêu hàng tháng");
        dataSet.setColor(Color.parseColor("#D32F2F")); // Màu đỏ cho chi tiêu
        dataSet.setDrawValues(false); // Ẩn các con số trên đầu cột để tránh trùng lặp

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        // Cấu hình trục X
        String[] labels = {"T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8", "T9", "T10", "T11", "T12"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(12); // Ép hiển thị đầy đủ 12 tháng

        // Cấu hình trục Y (bên trái)
        barChart.getAxisLeft().setDrawGridLines(true);
        barChart.getAxisLeft().setAxisMinimum(0f); // Bắt đầu từ 0
        barChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 1000000) {
                    return (value / 1000000) + "Tr"; // Ví dụ: 5,000,000 -> 5Tr
                } else if (value >= 1000) {
                    return (value / 1000) + "k";   // Ví dụ: 100,000 -> 100k
                }
                return String.valueOf((int)value);
            }
        });

        barChart.getAxisRight().setEnabled(false); // Ẩn trục bên phải cho đẹp
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    // --- TÍNH TOÁN & HIỂN THỊ ---
    private void tinhToanVaHienThi(String thang, String nam) {
        currentMonth = thang;
        currentYear = nam;

        // Lấy số liệu của đúng User này
        long tongThu = db.getTongThu(thang, nam, currentUsername);
        long tongChi = db.getTongChi(thang, nam, currentUsername);
        long soDu = tongThu - tongChi;

        DecimalFormat formatter = new DecimalFormat("#,###");
        tvTongThu.setText(formatter.format(tongThu) + " VND");
        tvTongChi.setText(formatter.format(tongChi) + " VND");
        tvSoDu.setText(formatter.format(soDu) + " VND");

        if (thang.isEmpty()) {
            tvThoiGian.setText("Thống kê: Cả Năm " + nam);
        } else {
            tvThoiGian.setText("Thống kê: Tháng " + thang + "/" + nam);
        }

        drawPieChartTongQuat(tongThu, tongChi, soDu);
        setupBarChart(nam); // Cập nhật biểu đồ cột theo năm
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);

        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setCenterText("Tài Chính");
        pieChart.setCenterTextSize(18f);

        // Ẩn Legend (Chú thích)
        pieChart.getLegend().setEnabled(false);

        // Hiệu ứng xoay
        pieChart.animateY(1400);
    }

    // --- VẼ BIỂU ĐỒ TRÒN ---
    private void drawPieChartTongQuat(long tongThu, long tongChi, long soDu) {
        ArrayList<PieEntry> entries = new ArrayList<>();

        if (tongChi > 0) entries.add(new PieEntry(tongChi, "Tổng Chi"));
        if (soDu > 0) entries.add(new PieEntry(soDu, "Số Dư"));

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("Chưa có dữ liệu để vẽ");
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        ArrayList<Integer> colors = new ArrayList<>();
        if (tongChi > 0) colors.add(Color.parseColor("#D32F2F")); // Đỏ
        if (soDu > 0) colors.add(Color.parseColor("#009688"));    // Xanh Teal

        dataSet.setColors(colors);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));

        PieData data = new PieData(dataSet);
        pieChart.setData(data);

        // Cập nhật lại biểu đồ
        pieChart.invalidate();
    }

    private void showDialogChonThoiGian() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_chon_thong_ke, null);
        builder.setView(view);
        final AlertDialog dialog = builder.create();

        final EditText edtThang = view.findViewById(R.id.edtThangTK);
        final EditText edtNam = view.findViewById(R.id.edtNamTK);
        Button btnXem = view.findViewById(R.id.btnXemTK);

        edtNam.setText(String.valueOf(Calendar.getInstance().get(Calendar.YEAR)));

        btnXem.setOnClickListener(v -> {
            String t = edtThang.getText().toString();
            String n = edtNam.getText().toString();
            if (n.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập Năm!", Toast.LENGTH_SHORT).show();
            } else {
                tinhToanVaHienThi(t, n);
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}