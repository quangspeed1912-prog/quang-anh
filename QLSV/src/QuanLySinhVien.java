/*
 * ĐỒ ÁN QUẢN LÝ SINH VIÊN - Java Swing + SQL Server (1 file duy nhất)
 * Đã gồm cả script cơ sở dữ liệu (class DBSetup).
 * Cách chạy: thêm mssql-jdbc.jar vào Libraries, chạy class QuanLySinhVien,
 * bấm "Tạo CSDL" ở màn hình đăng nhập (nhập tài khoản sa) để tạo database,
 * sau đó đăng nhập: admin / 123456
 */
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class QuanLySinhVien {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}

/** Kết nối CSDL + các hàm tiện ích dùng chung. */
class DB {
    // Sửa lại nếu SQL Server của bạn dùng host/cổng khác
    // (SQL Express: "jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;encrypt=true;trustServerCertificate=true;")
    private static final String HOST =
        "jdbc:sqlserver://localhost:1433;encrypt=true;trustServerCertificate=true;";

    public static String user = "admin";
    public static String pass = "123456";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(HOST + "databaseName=QuanLySinhVienDB;", user, pass);
    }

    /** Kết nối vào master bằng tài khoản quản trị để tạo CSDL. */
    public static Connection getMaster(String u, String p) throws SQLException {
        return DriverManager.getConnection(HOST + "databaseName=master;", u, p);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

/** Form 1: Đăng nhập (xác thực bằng chính tài khoản SQL Server). */
class DBSetup {
    /** Script cơ sở dữ liệu của bạn, giữ nguyên nội dung. */
    static final String SCRIPT = String.join("\n",
        "CREATE DATABASE QuanLySinhVienDB;",
        "GO",
        "",
        "-- Sử dụng cơ sở dữ liệu vừa tạo",
        "USE QuanLySinhVienDB;",
        "GO",
        "",
        "-- 1. Tạo bảng SinhVien",
        "CREATE TABLE SinhVien (",
        "    MaSV VARCHAR(10) PRIMARY KEY,",
        "    HoTen NVARCHAR(100) NOT NULL,",
        "    NgaySinh DATE,",
        "    GioiTinh NVARCHAR(10),",
        "    Email VARCHAR(100)",
        ");",
        "GO",
        "",
        "-- 2. Tạo bảng MonHoc",
        "CREATE TABLE MonHoc (",
        "    MaMH VARCHAR(10) PRIMARY KEY,",
        "    TenMH NVARCHAR(100) NOT NULL,",
        "    SoTinChi INT CHECK (SoTinChi > 0)",
        ");",
        "GO",
        "",
        "-- 3. Tạo bảng Diem (Có thiết lập khóa ngoại và ràng buộc toàn vẹn)",
        "CREATE TABLE Diem (",
        "    MaSV VARCHAR(10),",
        "    MaMH VARCHAR(10),",
        "    DiemQuaTrinh FLOAT CHECK (DiemQuaTrinh >= 0 AND DiemQuaTrinh <= 10),",
        "    DiemThi FLOAT CHECK (DiemThi >= 0 AND DiemThi <= 10),",
        "    ",
        "    -- Thiết lập Khóa chính gồm cặp (MaSV, MaMH) để một sinh viên không bị trùng điểm cùng một môn",
        "    PRIMARY KEY (MaSV, MaMH),",
        "    ",
        "    -- Thiết lập Ràng buộc Khóa ngoại liên kết với bảng SinhVien",
        "    FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV) ",
        "        ON DELETE CASCADE ",
        "        ON UPDATE CASCADE,",
        "        ",
        "    -- Thiết lập Ràng buộc Khóa ngoại liên kết với bảng MonHoc",
        "    FOREIGN KEY (MaMH) REFERENCES MonHoc(MaMH) ",
        "        ON DELETE CASCADE ",
        "        ON UPDATE CASCADE",
        ");",
        "GO",
        "",
        "USE QuanLySinhVienDB;",
        "GO",
        "",
        "-- 1. Thêm dữ liệu mẫu vào bảng SinhVien",
        "INSERT INTO SinhVien (MaSV, HoTen, NgaySinh, GioiTinh, Email) VALUES",
        "('SV001', N'Nguyễn Văn An', '2005-03-12', N'Nam', 'an.nv@gmail.com'),",
        "('SV002', N'Trần Thị Bình', '2005-07-25', N'Nữ', 'binh.tt@gmail.com'),",
        "('SV003', N'Lê Hoàng Cường', '2005-01-15', N'Nam', 'cuong.lh@gmail.com'),",
        "('SV004', N'Phạm Thị Dung', '2005-11-02', N'Nữ', 'dung.pt@gmail.com'),",
        "('SV005', N'Hoàng Văn Em', '2005-05-20', N'Nam', 'em.hv@gmail.com');",
        "GO",
        "",
        "-- 2. Thêm dữ liệu mẫu vào bảng MonHoc",
        "INSERT INTO MonHoc (MaMH, TenMH, SoTinChi) VALUES",
        "('JAVA01', N'Lập trình Java căn bản', 3),",
        "('CSDL01', N'Cơ sở dữ liệu SQL Server', 3),",
        "('HTMLCSS', N'Lập trình Web Frontend', 2),",
        "('OOP01', N'Lập trình hướng đối tượng C++', 3);",
        "GO",
        "",
        "-- 3. Thêm dữ liệu mẫu vào bảng Diem (Liên kết SinhVien và MonHoc)",
        "INSERT INTO Diem (MaSV, MaMH, DiemQuaTrinh, DiemThi) VALUES",
        "('SV001', 'JAVA01', 8.5, 9.0),",
        "('SV001', 'CSDL01', 7.0, 8.0),",
        "('SV002', 'JAVA01', 9.0, 9.5),",
        "('SV002', 'HTMLCSS', 8.0, 8.5),",
        "('SV003', 'CSDL01', 6.5, 7.0),",
        "('SV003', 'OOP01', 5.5, 6.0),",
        "('SV004', 'HTMLCSS', 9.5, 9.0),",
        "('SV005', 'JAVA01', 4.0, 5.0);",
        "GO",
        "",
        "SELECT ",
        "    sv.MaSV, ",
        "    sv.HoTen, ",
        "    mh.TenMH, ",
        "    d.DiemQuaTrinh, ",
        "    d.DiemThi, ",
        "    (d.DiemQuaTrinh * 0.3 + d.DiemThi * 0.7) AS DiemTongKet",
        "FROM Diem d",
        "JOIN SinhVien sv ON d.MaSV = sv.MaSV",
        "JOIN MonHoc mh ON d.MaMH = mh.MaMH;",
        "",
        "USE master;",
        "GO",
        "-- Tạo login mới với mật khẩu '123456'",
        "CREATE LOGIN admin WITH PASSWORD = '123456';",
        "GO",
        "-- Gán quyền cho database QuanLySinhVienDB",
        "USE QuanLySinhVienDB;",
        "GO",
        "CREATE USER admin FOR LOGIN admin;",
        "ALTER ROLE db_owner ADD MEMBER admin;",
        "GO");

    static void run(Component parent) {
        JTextField u = new JTextField("sa");
        JPasswordField p = new JPasswordField();
        Object[] msg = {"Tài khoản quản trị SQL Server (có quyền tạo database và login, ví dụ sa):", u,
                        "Mật khẩu:", p};
        if (JOptionPane.showConfirmDialog(parent, msg, "Tạo cơ sở dữ liệu",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try (Connection c = DB.getMaster(u.getText().trim(), new String(p.getPassword()));
             Statement st = c.createStatement()) {

            try (ResultSet rs = st.executeQuery("SELECT DB_ID('QuanLySinhVienDB')")) {
                rs.next();
                if (rs.getObject(1) != null) {
                    if (!DB.confirm(parent, "Cơ sở dữ liệu QuanLySinhVienDB đã tồn tại.\n"
                            + "Xóa và tạo lại? (toàn bộ dữ liệu cũ sẽ mất)")) return;
                    st.execute("ALTER DATABASE QuanLySinhVienDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE");
                    st.execute("DROP DATABASE QuanLySinhVienDB");
                }
            }

            StringBuilder errors = new StringBuilder();
            StringBuilder batch = new StringBuilder();
            for (String line : (SCRIPT + "\nGO").split("\\R")) {
                if (line.trim().equalsIgnoreCase("GO")) {
                    exec(st, batch.toString(), errors);
                    batch.setLength(0);
                } else {
                    batch.append(line).append('\n');
                }
            }
            if (errors.length() == 0) {
                DB.info(parent, "Tạo cơ sở dữ liệu thành công!\nĐăng nhập bằng admin / 123456.");
            } else {
                DB.error(parent, "Đã chạy script nhưng có lỗi:\n" + errors);
            }
        } catch (SQLException ex) {
            DB.error(parent, "Không kết nối được SQL Server:\n" + ex.getMessage());
        }
    }

    private static void exec(Statement st, String sql, StringBuilder errors) {
        boolean coLenh = false;
        for (String l : sql.split("\\R")) {
            String t = l.trim();
            if (!t.isEmpty() && !t.startsWith("--")) { coLenh = true; break; }
        }
        if (!coLenh) return;
        try {
            st.execute(sql);
        } catch (SQLException ex) {
            String m = ex.getMessage();
            if (m != null && m.contains("already exists")) return; // ví dụ login admin đã có từ trước
            errors.append("- ").append(m).append('\n');
            if (m != null && m.toLowerCase().contains("password")) {
                errors.append("  (Mật khẩu 123456 bị chính sách mật khẩu từ chối: thêm ")
                      .append(", CHECK_POLICY = OFF vào lệnh CREATE LOGIN)\n");
            }
        }
    }
}

class LoginForm extends JFrame {
    private final JTextField txtUser = new JTextField("admin");
    private final JPasswordField txtPass = new JPasswordField("123456");

    public LoginForm() {
        super("Đăng nhập hệ thống");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(430, 220);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        form.add(new JLabel("Tài khoản:"));
        form.add(txtUser);
        form.add(new JLabel("Mật khẩu:"));
        form.add(txtPass);

        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnSetup = new JButton("Tạo CSDL");
        JButton btnExit = new JButton("Thoát");
        JPanel btns = new JPanel();
        btns.add(btnLogin);
        btns.add(btnSetup);
        btns.add(btnExit);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> login());
        btnSetup.addActionListener(e -> DBSetup.run(this));
        btnExit.addActionListener(e -> System.exit(0));
        txtPass.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void login() {
        DB.user = txtUser.getText().trim();
        DB.pass = new String(txtPass.getPassword());
        try (java.sql.Connection c = DB.get()) {
            new MainForm().setVisible(true);
            dispose();
        } catch (Exception ex) {
            DB.error(this, "Đăng nhập thất bại hoặc không kết nối được SQL Server:\n" + ex.getMessage());
        }
    }

}

/** Form 2: Giao diện chính, mở các form chức năng. */
class MainForm extends JFrame {
    private static final long serialVersionUID = 1L;

	public MainForm() {
        super("Hệ thống quản lý sinh viên");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 360);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JButton btnSV = new JButton("Quản lý Sinh viên");
        JButton btnMH = new JButton("Quản lý Môn học");
        JButton btnDiem = new JButton("Quản lý Điểm");
        JButton btnThoat = new JButton("Đăng xuất");

        JPanel center = new JPanel(new GridLayout(4, 1, 10, 12));
        center.setBorder(BorderFactory.createEmptyBorder(10, 80, 20, 80));
        center.add(btnSV);
        center.add(btnMH);
        center.add(btnDiem);
        center.add(btnThoat);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(new JLabel("Đăng nhập với: " + DB.user, SwingConstants.CENTER), BorderLayout.SOUTH);

        btnSV.addActionListener(e -> new SinhVienForm().setVisible(true));
        btnMH.addActionListener(e -> new MonHocForm().setVisible(true));
        btnDiem.addActionListener(e -> new DiemForm().setVisible(true));
        btnThoat.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
    }
}

/** Form 3: Quản lý sinh viên (Thêm / Sửa / Xóa / Tìm kiếm). */
class SinhVienForm extends JFrame {
    private static final long serialVersionUID = 1L;
	private final JTextField txtMa = new JTextField();
    private final JTextField txtTen = new JTextField();
    private final JTextField txtNgay = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtTim = new JTextField(20);
    private final JComboBox<String> cboGT = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Email"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public SinhVienForm() {
        super("Quản lý sinh viên");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 580);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        form.add(new JLabel("Mã SV:"));                 form.add(txtMa);
        form.add(new JLabel("Họ tên:"));                form.add(txtTen);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); form.add(txtNgay);
        form.add(new JLabel("Giới tính:"));             form.add(cboGT);
        form.add(new JLabel("Email:"));                 form.add(txtEmail);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        JPanel btns = new JPanel();
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JButton btnTim = new JButton("Tìm kiếm");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Tìm theo mã / họ tên:"));
        search.add(txtTim);
        search.add(btnTim);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        btnThem.addActionListener(_ -> them());
        btnSua.addActionListener(_ -> sua());
        btnXoa.addActionListener(_ -> xoa());
        btnMoi.addActionListener(_ -> { lamMoi(); load(""); });
        btnTim.addActionListener(e -> load(txtTim.getText().trim()));
        txtTim.addActionListener(e -> load(txtTim.getText().trim()));
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiDongChon();
        });

        load("");
    }

    private void load(String kw) {
        model.setRowCount(0);
        String sql = "SELECT MaSV, HoTen, NgaySinh, GioiTinh, Email FROM SinhVien "
                   + "WHERE MaSV LIKE ? OR HoTen LIKE ? ORDER BY MaSV";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2),
                            rs.getDate(3), rs.getString(4), rs.getString(5)});
                }
            }
        } catch (SQLException ex) {
            DB.error(this, "Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void hienThiDongChon() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        Object d = model.getValueAt(r, 2);
        txtNgay.setText(d == null ? "" : d.toString());
        cboGT.setSelectedItem(model.getValueAt(r, 3));
        Object em = model.getValueAt(r, 4);
        txtEmail.setText(em == null ? "" : em.toString());
        txtMa.setEditable(false); // không cho sửa khóa chính
    }

    private void lamMoi() {
        txtMa.setText(""); txtTen.setText(""); txtNgay.setText(""); txtEmail.setText("");
        cboGT.setSelectedIndex(0);
        txtMa.setEditable(true);
        tbl.clearSelection();
    }

    /** Kiểm tra dữ liệu nhập; trả về false nếu không hợp lệ. */
    private boolean hopLe() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            DB.error(this, "Mã SV và Họ tên không được để trống!");
            return false;
        }
        if (!txtNgay.getText().trim().isEmpty()) {
            try { java.sql.Date.valueOf(txtNgay.getText().trim()); }
            catch (IllegalArgumentException ex) {
                DB.error(this, "Ngày sinh phải có dạng yyyy-MM-dd (ví dụ 2005-03-12).");
                return false;
            }
        }
        return true;
    }

    private java.sql.Date ngay() {
        String s = txtNgay.getText().trim();
        return s.isEmpty() ? null : java.sql.Date.valueOf(s);
    }

    private void them() {
        if (!hopLe()) return;
        String sql = "INSERT INTO SinhVien (MaSV, HoTen, NgaySinh, GioiTinh, Email) VALUES (?,?,?,?,?)";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setDate(3, ngay());
            ps.setString(4, (String) cboGT.getSelectedItem());
            ps.setString(5, txtEmail.getText().trim());
            ps.executeUpdate();
            DB.info(this, "Thêm sinh viên thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Không thêm được (có thể trùng mã SV): " + ex.getMessage());
        }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một sinh viên trong bảng để sửa."); return; }
        if (!hopLe()) return;
        String sql = "UPDATE SinhVien SET HoTen=?, NgaySinh=?, GioiTinh=?, Email=? WHERE MaSV=?";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setDate(2, ngay());
            ps.setString(3, (String) cboGT.getSelectedItem());
            ps.setString(4, txtEmail.getText().trim());
            ps.setString(5, txtMa.getText().trim());
            ps.executeUpdate();
            DB.info(this, "Cập nhật thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi cập nhật: " + ex.getMessage());
        }
    }

    private void xoa() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một sinh viên trong bảng để xóa."); return; }
        if (!DB.confirm(this, "Xóa sinh viên " + txtMa.getText() + "?\n(Điểm của sinh viên này cũng sẽ bị xóa theo)")) return;
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM SinhVien WHERE MaSV=?")) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            DB.info(this, "Đã xóa!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi xóa: " + ex.getMessage());
        }
    }
}

/** Form 4: Quản lý môn học (Thêm / Sửa / Xóa / Tìm kiếm). */
class MonHocForm extends JFrame {
    private final JTextField txtMa = new JTextField();
    private final JTextField txtTen = new JTextField();
    private final JTextField txtTinChi = new JTextField();
    private final JTextField txtTim = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã môn", "Tên môn", "Số tín chỉ"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public MonHocForm() {
        super("Quản lý môn học");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        form.add(new JLabel("Mã môn:"));    form.add(txtMa);
        form.add(new JLabel("Tên môn:"));   form.add(txtTen);
        form.add(new JLabel("Số tín chỉ:")); form.add(txtTinChi);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        JPanel btns = new JPanel();
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JButton btnTim = new JButton("Tìm kiếm");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Tìm theo mã / tên môn:"));
        search.add(txtTim);
        search.add(btnTim);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { lamMoi(); load(""); });
        btnTim.addActionListener(e -> load(txtTim.getText().trim()));
        txtTim.addActionListener(e -> load(txtTim.getText().trim()));
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiDongChon();
        });

        load("");
    }

    private void load(String kw) {
        model.setRowCount(0);
        String sql = "SELECT MaMH, TenMH, SoTinChi FROM MonHoc WHERE MaMH LIKE ? OR TenMH LIKE ? ORDER BY MaMH";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3)});
                }
            }
        } catch (SQLException ex) {
            DB.error(this, "Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void hienThiDongChon() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtTinChi.setText(String.valueOf(model.getValueAt(r, 2)));
        txtMa.setEditable(false);
    }

    private void lamMoi() {
        txtMa.setText(""); txtTen.setText(""); txtTinChi.setText("");
        txtMa.setEditable(true);
        tbl.clearSelection();
    }

    /** Trả về số tín chỉ hợp lệ, hoặc -1 nếu dữ liệu sai. */
    private int kiemTra() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            DB.error(this, "Mã môn và Tên môn không được để trống!");
            return -1;
        }
        try {
            int tc = Integer.parseInt(txtTinChi.getText().trim());
            if (tc <= 0) throw new NumberFormatException();
            return tc;
        } catch (NumberFormatException ex) {
            DB.error(this, "Số tín chỉ phải là số nguyên lớn hơn 0.");
            return -1;
        }
    }

    private void them() {
        int tc = kiemTra();
        if (tc < 0) return;
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("INSERT INTO MonHoc (MaMH, TenMH, SoTinChi) VALUES (?,?,?)")) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setInt(3, tc);
            ps.executeUpdate();
            DB.info(this, "Thêm môn học thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Không thêm được (có thể trùng mã môn): " + ex.getMessage());
        }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một môn học trong bảng để sửa."); return; }
        int tc = kiemTra();
        if (tc < 0) return;
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("UPDATE MonHoc SET TenMH=?, SoTinChi=? WHERE MaMH=?")) {
            ps.setString(1, txtTen.getText().trim());
            ps.setInt(2, tc);
            ps.setString(3, txtMa.getText().trim());
            ps.executeUpdate();
            DB.info(this, "Cập nhật thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi cập nhật: " + ex.getMessage());
        }
    }

    private void xoa() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một môn học trong bảng để xóa."); return; }
        if (!DB.confirm(this, "Xóa môn " + txtMa.getText() + "?\n(Điểm của môn này cũng sẽ bị xóa theo)")) return;
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM MonHoc WHERE MaMH=?")) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            DB.info(this, "Đã xóa!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi xóa: " + ex.getMessage());
        }
    }
}

/** Form 5: Quản lý điểm (Thêm / Sửa / Xóa / Tìm kiếm), liên kết SinhVien - MonHoc. */
class DiemForm extends JFrame {
    private final JComboBox<String> cboSV = new JComboBox<>();
    private final JComboBox<String> cboMH = new JComboBox<>();
    private final JTextField txtQT = new JTextField();
    private final JTextField txtThi = new JTextField();
    private final JTextField txtTim = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Mã môn", "Tên môn", "Điểm QT", "Điểm thi", "Tổng kết"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public DiemForm() {
        super("Quản lý điểm");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 580);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin điểm (Tổng kết = 30% QT + 70% thi)"));
        form.add(new JLabel("Sinh viên:"));       form.add(cboSV);
        form.add(new JLabel("Môn học:"));         form.add(cboMH);
        form.add(new JLabel("Điểm quá trình:"));  form.add(txtQT);
        form.add(new JLabel("Điểm thi:"));        form.add(txtThi);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        JPanel btns = new JPanel();
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JButton btnTim = new JButton("Tìm kiếm");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Tìm theo mã SV / họ tên / tên môn:"));
        search.add(txtTim);
        search.add(btnTim);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { loadCombo(); lamMoi(); load(""); });
        btnTim.addActionListener(e -> load(txtTim.getText().trim()));
        txtTim.addActionListener(e -> load(txtTim.getText().trim()));
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiDongChon();
        });

        loadCombo();
        load("");
    }

    private void loadCombo() {
        cboSV.removeAllItems();
        cboMH.removeAllItems();
        try (Connection c = DB.get(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT MaSV, HoTen FROM SinhVien ORDER BY MaSV")) {
                while (rs.next()) cboSV.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
            try (ResultSet rs = st.executeQuery("SELECT MaMH, TenMH FROM MonHoc ORDER BY MaMH")) {
                while (rs.next()) cboMH.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
        } catch (SQLException ex) {
            DB.error(this, "Lỗi tải danh sách: " + ex.getMessage());
        }
    }

    private static String maTuCombo(JComboBox<String> cbo) {
        Object o = cbo.getSelectedItem();
        return o == null ? null : o.toString().split(" - ")[0];
    }

    private static void chonTheoMa(JComboBox<String> cbo, String ma) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).startsWith(ma + " - ")) { cbo.setSelectedIndex(i); return; }
        }
    }

    private void load(String kw) {
        model.setRowCount(0);
        String sql = "SELECT sv.MaSV, sv.HoTen, mh.MaMH, mh.TenMH, d.DiemQuaTrinh, d.DiemThi, "
                   + "ROUND(d.DiemQuaTrinh*0.3 + d.DiemThi*0.7, 2) AS TongKet "
                   + "FROM Diem d JOIN SinhVien sv ON d.MaSV = sv.MaSV JOIN MonHoc mh ON d.MaMH = mh.MaMH "
                   + "WHERE sv.MaSV LIKE ? OR sv.HoTen LIKE ? OR mh.TenMH LIKE ? ORDER BY sv.MaSV, mh.MaMH";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + kw + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getDouble(5), rs.getDouble(6), rs.getDouble(7)});
                }
            }
        } catch (SQLException ex) {
            DB.error(this, "Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void hienThiDongChon() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        chonTheoMa(cboSV, String.valueOf(model.getValueAt(r, 0)));
        chonTheoMa(cboMH, String.valueOf(model.getValueAt(r, 2)));
        txtQT.setText(String.valueOf(model.getValueAt(r, 4)));
        txtThi.setText(String.valueOf(model.getValueAt(r, 5)));
        cboSV.setEnabled(false); // khóa chính (MaSV, MaMH) không cho đổi
        cboMH.setEnabled(false);
    }

    private void lamMoi() {
        txtQT.setText(""); txtThi.setText("");
        cboSV.setEnabled(true); cboMH.setEnabled(true);
        tbl.clearSelection();
    }

    /** Trả về {điểm QT, điểm thi} hoặc null nếu không hợp lệ. */
    private double[] kiemTra() {
        if (maTuCombo(cboSV) == null || maTuCombo(cboMH) == null) {
            DB.error(this, "Hãy chọn sinh viên và môn học (cần có dữ liệu ở 2 form kia trước).");
            return null;
        }
        try {
            double qt = Double.parseDouble(txtQT.getText().trim().replace(',', '.'));
            double thi = Double.parseDouble(txtThi.getText().trim().replace(',', '.'));
            if (qt < 0 || qt > 10 || thi < 0 || thi > 10) throw new NumberFormatException();
            return new double[]{qt, thi};
        } catch (NumberFormatException ex) {
            DB.error(this, "Điểm phải là số trong khoảng 0 đến 10.");
            return null;
        }
    }

    private void them() {
        double[] d = kiemTra();
        if (d == null) return;
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("INSERT INTO Diem (MaSV, MaMH, DiemQuaTrinh, DiemThi) VALUES (?,?,?,?)")) {
            ps.setString(1, maTuCombo(cboSV));
            ps.setString(2, maTuCombo(cboMH));
            ps.setDouble(3, d[0]);
            ps.setDouble(4, d[1]);
            ps.executeUpdate();
            DB.info(this, "Thêm điểm thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Không thêm được (sinh viên đã có điểm môn này?): " + ex.getMessage());
        }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một dòng điểm trong bảng để sửa."); return; }
        double[] d = kiemTra();
        if (d == null) return;
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("UPDATE Diem SET DiemQuaTrinh=?, DiemThi=? WHERE MaSV=? AND MaMH=?")) {
            ps.setDouble(1, d[0]);
            ps.setDouble(2, d[1]);
            ps.setString(3, maTuCombo(cboSV));
            ps.setString(4, maTuCombo(cboMH));
            ps.executeUpdate();
            DB.info(this, "Cập nhật thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi cập nhật: " + ex.getMessage());
        }
    }

    private void xoa() {
        if (tbl.getSelectedRow() < 0) { DB.error(this, "Hãy chọn một dòng điểm trong bảng để xóa."); return; }
        if (!DB.confirm(this, "Xóa điểm môn " + maTuCombo(cboMH) + " của sinh viên " + maTuCombo(cboSV) + "?")) return;
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Diem WHERE MaSV=? AND MaMH=?")) {
            ps.setString(1, maTuCombo(cboSV));
            ps.setString(2, maTuCombo(cboMH));
            ps.executeUpdate();
            DB.info(this, "Đã xóa!");
            lamMoi(); load("");
        } catch (SQLException ex) {
            DB.error(this, "Lỗi xóa: " + ex.getMessage());
        }
    }
}
