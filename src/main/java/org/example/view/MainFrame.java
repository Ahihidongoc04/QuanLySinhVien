
package org.example.view;

import org.example.dao.StudentDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {

    private final StudentDAO studentDAO = new StudentDAO();

    private JTextField txtMaSV;
    private JTextField txtHoTen;
    private JTextField txtNgaySinh;
    private JTextField txtDiaChi;
    private JTextField txtEmail;
    private JTextField txtSoDienThoai;
    private JTextField txtTimKiem;

    private JComboBox<String> cboGioiTinh;
    private JComboBox<String> cboMaLop;

    private JTable table;
    private DefaultTableModel tableModel;

    private final Color NAVY = new Color(24, 40, 75);
    private final Color BLUE = new Color(43, 110, 190);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(45, 55, 72);

    public MainFrame() {
        setTitle("Quản lý sinh viên");
        setSize(1200, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        taoGiaoDien();
        taiDuLieu();
        ganSuKien();
    }

    // TAO GIAO DIEN
    private void taoGiaoDien() {

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel lblTitle = new JLabel("QUẢN LÝ SINH VIÊN");
        lblTitle.setForeground(WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel lblSubTitle = new JLabel(
                "HỆ THỐNG QUẢN LÝ THÔNG TIN SINH VIÊN"
        );
        lblSubTitle.setForeground(new Color(220, 230, 245));
        lblSubTitle.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);
        titlePanel.add(lblTitle);
        titlePanel.add(lblSubTitle);

        header.add(titlePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // FORM PANEL
        JPanel formPanel = new JPanel(new BorderLayout(10, 15));
        formPanel.setBackground(WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 235)
                ),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        formPanel.setPreferredSize(new Dimension(350, 0));

        JLabel lblForm = new JLabel("THÔNG TIN SINH VIÊN");
        lblForm.setFont(new Font("Arial", Font.BOLD, 17));
        lblForm.setForeground(NAVY);

        formPanel.add(lblForm, BorderLayout.NORTH);

        // CAC TRUONG NHAP LIEU
        JPanel fields = new JPanel(new GridLayout(8, 1, 0, 8));
        fields.setBackground(WHITE);

        txtMaSV = new JTextField();
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField();
        txtDiaChi = new JTextField();
        txtEmail = new JTextField();
        txtSoDienThoai = new JTextField();

        cboGioiTinh = new JComboBox<>(
                new String[]{
                        "-- Chọn giới tính --",
                        "Nam",
                        "Nữ",
                        "Khác"
                }
        );

        cboMaLop = new JComboBox<>();

        addFormField(fields, "Mã sinh viên", txtMaSV);
        addFormField(fields, "Họ và tên", txtHoTen);
        addFormField(fields, "Ngày sinh (yyyy-MM-dd)", txtNgaySinh);
        addFormField(fields, "Giới tính", cboGioiTinh);
        addFormField(fields, "Địa chỉ", txtDiaChi);
        addFormField(fields, "Email", txtEmail);
        addFormField(fields, "Số điện thoại", txtSoDienThoai);
        addFormField(fields, "Mã lớp", cboMaLop);

        formPanel.add(fields, BorderLayout.CENTER);

        // CAC NUT CHUC NANG
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBackground(WHITE);

        JButton btnThem = createButton(
                "THÊM", new Color(39, 150, 90)
        );

        JButton btnSua = createButton("SỬA", BLUE);

        JButton btnXoa = createButton(
                "XÓA", new Color(210, 65, 65)
        );

        JButton btnLamMoi = createButton(
                "LÀM MỚI", new Color(100, 110, 125)
        );

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnLamMoi);

        formPanel.add(buttonPanel, BorderLayout.SOUTH);

        // TABLE PANEL
        JPanel tablePanel = new JPanel(new BorderLayout(10, 12));
        tablePanel.setBackground(WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 235)
                ),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel lblTable = new JLabel("DANH SÁCH SINH VIÊN");
        lblTable.setFont(new Font("Arial", Font.BOLD, 17));
        lblTable.setForeground(NAVY);

        // TIM KIEM
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(WHITE);

        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(200, 35));

        JButton btnTimKiem = createButton("TÌM KIẾM", BLUE);

        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        JPanel tableTop = new JPanel(new BorderLayout(10, 10));
        tableTop.setBackground(WHITE);
        tableTop.add(lblTable, BorderLayout.NORTH);
        tableTop.add(searchPanel, BorderLayout.SOUTH);

        tablePanel.add(tableTop, BorderLayout.NORTH);

        // BANG SINH VIEN
        String[] columns = {
                "Mã SV",
                "Họ và tên",
                "Ngày sinh",
                "Giới tính",
                "Địa chỉ",
                "Email",
                "Số điện thoại",
                "Mã lớp"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(215, 230, 250));
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(230, 235, 240));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(NAVY);
        tableHeader.setForeground(WHITE);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 12));
        tableHeader.setPreferredSize(new Dimension(0, 35));

        int[] widths = {
                85, 150, 100, 85, 180, 170, 120, 80
        };

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // SAP XEP GIAO DIEN
        mainPanel.add(formPanel, BorderLayout.WEST);
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // GAN SU KIEN CAC NUT
        btnThem.addActionListener(e -> themSinhVien());
        btnSua.addActionListener(e -> suaSinhVien());
        btnXoa.addActionListener(e -> xoaSinhVien());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiemSinhVien());

        txtTimKiem.addActionListener(e -> timKiemSinhVien());
    }

    // TAO O NHAP LIEU
    private void addFormField(
            JPanel panel,
            String label,
            JComponent component) {

        JPanel item = new JPanel(new BorderLayout(0, 4));
        item.setBackground(WHITE);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(TEXT);

        component.setFont(new Font("Arial", Font.PLAIN, 13));
        component.setPreferredSize(new Dimension(200, 30));

        item.add(lbl, BorderLayout.NORTH);
        item.add(component, BorderLayout.CENTER);

        panel.add(item);
    }

    // TAO NUT
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // TAI DU LIEU TU DATABASE
    private void taiDuLieu() {
        studentDAO.loadClassCodes(cboMaLop);
        studentDAO.loadStudents(tableModel);
    }

    // THEM SINH VIEN
    private void themSinhVien() {

        if (!kiemTraThongTin()) {
            return;
        }

        boolean success = studentDAO.addStudent(
                txtMaSV.getText().trim(),
                txtHoTen.getText().trim(),
                txtNgaySinh.getText().trim(),
                getGioiTinh(),
                txtDiaChi.getText().trim(),
                txtEmail.getText().trim(),
                txtSoDienThoai.getText().trim(),
                getMaLop()
        );

        if (success) {
            showMessage("Thêm sinh viên thành công!");
            lamMoi();
        } else {
            showMessage(
                    "Không thể thêm sinh viên. Hãy kiểm tra dữ liệu hoặc mã sinh viên đã tồn tại!"
            );
        }
    }

    // SUA SINH VIEN
    private void suaSinhVien() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Vui lòng chọn sinh viên cần sửa!");
            return;
        }

        if (!kiemTraThongTin()) {
            return;
        }

        boolean success = studentDAO.updateStudent(
                txtMaSV.getText().trim(),
                txtHoTen.getText().trim(),
                txtNgaySinh.getText().trim(),
                getGioiTinh(),
                txtDiaChi.getText().trim(),
                txtEmail.getText().trim(),
                txtSoDienThoai.getText().trim(),
                getMaLop()
        );

        if (success) {
            showMessage("Cập nhật sinh viên thành công!");
            lamMoi();
        } else {
            showMessage("Không thể cập nhật sinh viên!");
        }
    }

    // XOA SINH VIEN
    private void xoaSinhVien() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Vui lòng chọn sinh viên cần xóa!");
            return;
        }

        String maSV = tableModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa sinh viên " + maSV + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean success = studentDAO.deleteStudent(maSV);

            if (success) {
                showMessage("Xóa sinh viên thành công!");
                lamMoi();
            } else {
                showMessage(
                        "Không thể xóa sinh viên. Có thể sinh viên đang có kết quả học tập liên quan!"
                );
            }
        }
    }

    // TIM KIEM SINH VIEN
    private void timKiemSinhVien() {

        String maSV = txtTimKiem.getText().trim();

        if (maSV.isEmpty()) {
            studentDAO.loadStudents(tableModel);
        } else {
            studentDAO.searchStudent(maSV, tableModel);
        }
    }

    // LAM MOI FORM
    private void lamMoi() {

        txtMaSV.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtDiaChi.setText("");
        txtEmail.setText("");
        txtSoDienThoai.setText("");
        txtTimKiem.setText("");

        cboGioiTinh.setSelectedIndex(0);
        cboMaLop.setSelectedIndex(0);

        txtMaSV.setEditable(true);

        studentDAO.loadStudents(tableModel);
        table.clearSelection();
    }

    // CHON SINH VIEN TREN BANG
    private void ganSuKien() {

        table.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = table.getSelectedRow();

            if (row >= 0) {

                txtMaSV.setText(getCellValue(row, 0));
                txtHoTen.setText(getCellValue(row, 1));
                txtNgaySinh.setText(getCellValue(row, 2));
                txtDiaChi.setText(getCellValue(row, 4));
                txtEmail.setText(getCellValue(row, 5));
                txtSoDienThoai.setText(getCellValue(row, 6));

                String gioiTinh = getCellValue(row, 3);

                if (gioiTinh.isEmpty()) {
                    cboGioiTinh.setSelectedIndex(0);
                } else {
                    cboGioiTinh.setSelectedItem(gioiTinh);
                }

                String maLop = getCellValue(row, 7);

                if (maLop.isEmpty()) {
                    cboMaLop.setSelectedIndex(0);
                } else {
                    cboMaLop.setSelectedItem(maLop);
                }

                txtMaSV.setEditable(false);
            }
        });
    }

    // KIEM TRA THONG TIN
    private boolean kiemTraThongTin() {

        if (txtMaSV.getText().trim().isEmpty()) {
            showMessage("Vui lòng nhập mã sinh viên!");
            txtMaSV.requestFocus();
            return false;
        }

        if (txtHoTen.getText().trim().isEmpty()) {
            showMessage("Vui lòng nhập họ tên!");
            txtHoTen.requestFocus();
            return false;
        }

        String ngaySinh = txtNgaySinh.getText().trim();

        if (!ngaySinh.isEmpty()) {
            try {
                LocalDate.parse(ngaySinh);
            } catch (DateTimeParseException e) {
                showMessage(
                        "Ngày sinh phải có định dạng yyyy-MM-dd, ví dụ: 2005-01-15"
                );
                txtNgaySinh.requestFocus();
                return false;
            }
        }

        return true;
    }

    // LAY GIOI TINH
    private String getGioiTinh() {

        String value = (String) cboGioiTinh.getSelectedItem();

        if (value == null || value.startsWith("--")) {
            return null;
        }

        return value;
    }

    // LAY MA LOP
    private String getMaLop() {

        String value = (String) cboMaLop.getSelectedItem();

        if (value == null || value.startsWith("--")) {
            return null;
        }

        return value;
    }

    // LAY GIA TRI TU BANG
    private String getCellValue(int row, int column) {

        Object value = tableModel.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    // HIEN THI THONG BAO
    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
