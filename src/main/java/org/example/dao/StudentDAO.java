package org.example.dao;

import org.example.database.DBConnection;

import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class StudentDAO {

    // HIEN THI DANH SACH SINH VIEN
    public void loadStudents(DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT ma_sv, ho_ten, ngay_sinh, gioi_tinh, " +
                "dia_chi, email, so_dien_thoai, ma_lop " +
                "FROM sinhvien ORDER BY ma_sv";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("ma_sv"),
                        rs.getString("ho_ten"),
                        rs.getDate("ngay_sinh"),
                        rs.getString("gioi_tinh"),
                        rs.getString("dia_chi"),
                        rs.getString("email"),
                        rs.getString("so_dien_thoai"),
                        rs.getString("ma_lop")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // TAI DANH SACH MA LOP TU MYSQL
    public void loadClassCodes(JComboBox<String> comboBox) {
        comboBox.removeAllItems();
        comboBox.addItem("-- Chọn mã lớp --");

        String sql = "SELECT ma_lop FROM lop ORDER BY ma_lop";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comboBox.addItem(rs.getString("ma_lop"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // THEM SINH VIEN
    public boolean addStudent(
            String maSV,
            String hoTen,
            String ngaySinh,
            String gioiTinh,
            String diaChi,
            String email,
            String soDienThoai,
            String maLop) {

        String sql = "INSERT INTO sinhvien " +
                "(ma_sv, ho_ten, ngay_sinh, gioi_tinh, dia_chi, email, so_dien_thoai, ma_lop) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSV);
            ps.setString(2, hoTen);

            if (ngaySinh == null || ngaySinh.isBlank()) {
                ps.setNull(3, Types.DATE);
            } else {
                ps.setDate(3, Date.valueOf(ngaySinh));
            }

            ps.setString(4, gioiTinh);
            ps.setString(5, diaChi);
            ps.setString(6, email);
            ps.setString(7, soDienThoai);

            if (maLop == null || maLop.isBlank()) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, maLop);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // SUA SINH VIEN
    public boolean updateStudent(
            String maSV,
            String hoTen,
            String ngaySinh,
            String gioiTinh,
            String diaChi,
            String email,
            String soDienThoai,
            String maLop) {

        String sql = "UPDATE sinhvien SET ho_ten=?, ngay_sinh=?, gioi_tinh=?, " +
                "dia_chi=?, email=?, so_dien_thoai=?, ma_lop=? WHERE ma_sv=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hoTen);

            if (ngaySinh == null || ngaySinh.isBlank()) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(ngaySinh));
            }

            ps.setString(3, gioiTinh);
            ps.setString(4, diaChi);
            ps.setString(5, email);
            ps.setString(6, soDienThoai);

            if (maLop == null || maLop.isBlank()) {
                ps.setNull(7, Types.VARCHAR);
            } else {
                ps.setString(7, maLop);
            }

            ps.setString(8, maSV);

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // XOA SINH VIEN
    public boolean deleteStudent(String maSV) {
        String sql = "DELETE FROM sinhvien WHERE ma_sv=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSV);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // TIM KIEM THEO MA SINH VIEN
    public void searchStudent(String maSV, DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT ma_sv, ho_ten, ngay_sinh, gioi_tinh, " +
                "dia_chi, email, so_dien_thoai, ma_lop " +
                "FROM sinhvien WHERE ma_sv LIKE ? ORDER BY ma_sv";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + maSV + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("ma_sv"),
                            rs.getString("ho_ten"),
                            rs.getDate("ngay_sinh"),
                            rs.getString("gioi_tinh"),
                            rs.getString("dia_chi"),
                            rs.getString("email"),
                            rs.getString("so_dien_thoai"),
                            rs.getString("ma_lop")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
