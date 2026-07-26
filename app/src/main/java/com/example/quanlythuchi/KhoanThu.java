package com.example.quanlythuchi; // Sửa package theo máy bạn

public class KhoanThu {
    private int id;
    private String ten;
    private String tien;
    private String ngay;
    private String category;

    public KhoanThu(int id, String ten, String tien, String ngay, String category) {
        this.id = id;
        this.ten = ten;
        this.tien = tien;
        this.ngay = ngay;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getTien() { return tien; }
    public void setTien(String tien) { this.tien = tien; }
    public String getNgay() { return ngay; }
    public void setNgay(String ngay) { this.ngay = ngay; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}