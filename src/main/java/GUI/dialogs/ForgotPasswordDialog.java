package GUI.dialogs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Util.EmailService;
import Entity.NhanVien;

public class ForgotPasswordDialog extends JDialog {
    private JTextField txtEmail, txtOtp;
    private JPasswordField txtNewPassword, txtConfirmPassword;
    private JButton btnSendOtp, btnVerifyAndReset;
    private JPanel pnlStep1, pnlStep2;
    private CardLayout cardLayout;
    private JPanel mainContent;
    
    private String generatedOtp;
    private String targetEmail;
    private NhanVien targetUser;
    private final EmailService emailService = new EmailService();

    public ForgotPasswordDialog(JFrame parent) {
        super(parent, "Khôi phục mật khẩu", true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        
        initStep1();
        initStep2();
        
        add(mainContent);
        cardLayout.show(mainContent, "step1");
    }

    private void initStep1() {
        pnlStep1 = new JPanel(new GridBagLayout());
        pnlStep1.setBorder(new EmptyBorder(30, 30, 30, 30));
        pnlStep1.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        
        JLabel lblTitle = new JLabel("Quên mật khẩu?");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep1.add(lblTitle, gbc);
        
        JLabel lblDesc = new JLabel("<html>Nhập email đã đăng ký với tài khoản nhân viên của bạn để nhận mã OTP.</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(Color.GRAY);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        pnlStep1.add(lblDesc, gbc);
        
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(0, 40));
        txtEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "example@gmail.com");
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0);
        pnlStep1.add(txtEmail, gbc);
        
        btnSendOtp = new JButton("GỬI MÃ OTP");
        btnSendOtp.setBackground(new Color(0, 170, 115));
        btnSendOtp.setForeground(Color.WHITE);
        btnSendOtp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSendOtp.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 3;
        pnlStep1.add(btnSendOtp, gbc);
        
        btnSendOtp.addActionListener(e -> handleSendOtp());
        
        mainContent.add(pnlStep1, "step1");
    }

    private void initStep2() {
        pnlStep2 = new JPanel(new GridBagLayout());
        pnlStep2.setBorder(new EmptyBorder(25, 30, 25, 30));
        pnlStep2.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        
        JLabel lblTitle = new JLabel("Xác thực & Đặt lại");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 15, 0);
        pnlStep2.add(lblTitle, gbc);
        
        txtOtp = new JTextField();
        txtOtp.setPreferredSize(new Dimension(0, 40));
        txtOtp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập mã OTP (6 chữ số)");
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep2.add(txtOtp, gbc);
        
        txtNewPassword = new JPasswordField();
        txtNewPassword.setPreferredSize(new Dimension(0, 40));
        txtNewPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu mới");
        txtNewPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep2.add(txtNewPassword, gbc);
        
        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setPreferredSize(new Dimension(0, 40));
        txtConfirmPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Xác nhận mật khẩu");
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 20, 0);
        pnlStep2.add(txtConfirmPassword, gbc);
        
        btnVerifyAndReset = new JButton("ĐẶT LẠI MẬT KHẨU");
        btnVerifyAndReset.setBackground(new Color(0, 170, 115));
        btnVerifyAndReset.setForeground(Color.WHITE);
        btnVerifyAndReset.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVerifyAndReset.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 4;
        pnlStep2.add(btnVerifyAndReset, gbc);
        
        btnVerifyAndReset.addActionListener(e -> handleResetPassword());
        
        mainContent.add(pnlStep2, "step2");
    }

    private void handleSendOtp() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập email!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnSendOtp.setEnabled(false);
        btnSendOtp.setText("Đang kiểm tra...");

        new SwingWorker<NhanVien, Void>() {
            @Override
            protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getByEmail(email);
            }

            @Override
            protected void done() {
                try {
                    targetUser = get();
                    if (targetUser == null) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Không tìm thấy nhân viên nào liên kết với email này!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        btnSendOtp.setEnabled(true);
                        btnSendOtp.setText("GỬI MÃ OTP");
                    } else {
                        sendEmail(email);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnSendOtp.setEnabled(true);
                    btnSendOtp.setText("GỬI MÃ OTP");
                }
            }
        }.execute();
    }

    private void sendEmail(String email) {
        generatedOtp = String.format("%06d", new Random().nextInt(999999));
        targetEmail = email;
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return emailService.sendOtpEmail(email, generatedOtp);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Mã OTP đã được gửi tới email của bạn. Vui lòng kiểm tra hộp thư!");
                        cardLayout.show(mainContent, "step2");
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Lỗi khi gửi email. Vui lòng kiểm tra cấu hình SMTP!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        btnSendOtp.setEnabled(true);
                        btnSendOtp.setText("GỬI MÃ OTP");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnSendOtp.setEnabled(true);
                }
            }
        }.execute();
    }

    private void handleResetPassword() {
        String otp = txtOtp.getText().trim();
        String pass = new String(txtNewPassword.getPassword());
        String confirm = new String(txtConfirmPassword.getPassword());
        
        if (!otp.equals(generatedOtp)) {
            JOptionPane.showMessageDialog(this, "Mã OTP không chính xác!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (pass.isEmpty() || pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải từ 6 ký tự trở lên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        btnVerifyAndReset.setEnabled(false);
        btnVerifyAndReset.setText("Đang cập nhật...");
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().updatePassword(targetUser.getMaNV(), pass);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Mật khẩu đã được cập nhật thành công! Vui lòng đăng nhập lại.");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Lỗi hệ thống khi cập nhật mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        btnVerifyAndReset.setEnabled(true);
                        btnVerifyAndReset.setText("ĐẶT LẠI MẬT KHẨU");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnVerifyAndReset.setEnabled(true);
                }
            }
        }.execute();
    }
}
