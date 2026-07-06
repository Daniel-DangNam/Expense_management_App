package com.example.quanlythuchi.Adapter; // <--- SỬA TÊN PACKAGE

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.quanlythuchi.KhoanChi;
import com.example.quanlythuchi.R;

import java.text.DecimalFormat;
import java.util.List;

public class KhoanChiAdapter extends BaseAdapter {

    private Context context;
    private int layout;
    private List<KhoanChi> listKhoanChi;

    public KhoanChiAdapter(Context context, int layout, List<KhoanChi> listKhoanChi) {
        this.context = context;
        this.layout = layout;
        this.listKhoanChi = listKhoanChi;
    }

    @Override
    public int getCount() {
        return listKhoanChi.size();
    }

    @Override
    public Object getItem(int position) {
        return listKhoanChi.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position; // Trả về vị trí làm ID giả
    }

    private class ViewHolder {
        TextView tvTen, tvTien, tvNgay;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout, null);

            // Ánh xạ View từ dòng (dong_khoan_chi.xml)
            holder.tvTen = convertView.findViewById(R.id.tvTenKhoanChi);
            holder.tvTien = convertView.findViewById(R.id.tvSoTienChi);
            holder.tvNgay = convertView.findViewById(R.id.tvNgayThangChi);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        KhoanChi chi = listKhoanChi.get(position);

        holder.tvTen.setText(chi.getTen());
        holder.tvNgay.setText(chi.getNgay());

        // Định dạng tiền tệ
        DecimalFormat formatter = new DecimalFormat("#,###");
        try {
            long money = Long.parseLong(chi.getTien());
            holder.tvTien.setText("-" + formatter.format(money) + " đ");
        } catch (Exception e) {
            holder.tvTien.setText(chi.getTien());
        }

        return convertView;
    }
}