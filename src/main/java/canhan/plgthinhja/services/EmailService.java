package canhan.plgthinhja.services;

import canhan.plgthinhja.entities.Invoice;
import canhan.plgthinhja.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender emailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            emailSender.send(message);
            log.info("✅ Email text gửi thành công tới: {}", to);
        } catch (Exception e) {
            log.error("❌ Lỗi gửi email text tới: {} - {}", to, e.getMessage(), e);
            throw new RuntimeException("Lỗi gửi email: " + e.getMessage(), e);
        }
    }

    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            if (senderEmail != null && to != null && subject != null && htmlContent != null) {
                helper.setFrom(senderEmail);
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(htmlContent, true); // true = HTML
                emailSender.send(message);
                log.info("✅ Email HTML gửi thành công tới: {} - Tiêu đề: {}", to, subject);
            }
        } catch (MessagingException e) {
            log.error("❌ Lỗi gửi email HTML tới: {} - {}", to, e.getMessage(), e);
            throw new RuntimeException("Lỗi gửi email HTML: " + e.getMessage(), e);
        }
    }

    @Async
    public void sendInvoiceEmailAsync(User user, Invoice invoice) {
        sendInvoiceEmail(user, invoice);
    }

    public void sendInvoiceEmail(User user, Invoice invoice) {
        if (user == null || user.getEmail() == null) {
            log.warn("⚠️ [ASYNC] Không thể gửi email - User hoặc email không hợp lệ");
            return;
        }

        log.info("⏳ [ASYNC] Đang gửi email hóa đơn cho: {}", user.getEmail());
        try {
            String subject = "HUTECH BookStore - Hóa đơn thanh toán #" + invoice.getId();

            // Xây dựng nội dung email HTML
            StringBuilder emailContent = new StringBuilder();
            emailContent.append("<html><head>");
            emailContent.append("<meta charset='UTF-8'>");
            emailContent.append("<style>");
            emailContent.append("body { font-family: Arial, sans-serif; }");
            emailContent.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
            emailContent.append(".header { background-color: #f8f9fa; padding: 20px; border-radius: 5px; }");
            emailContent.append(".order-info { margin: 20px 0; }");
            emailContent.append("table { width: 100%; border-collapse: collapse; }");
            emailContent.append("th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }");
            emailContent.append("th { background-color: #007bff; color: white; }");
            emailContent.append(".total { font-size: 18px; font-weight: bold; color: #28a745; }");
            emailContent.append(
                    ".footer { margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; }");
            emailContent.append("</style></head><body>");

            emailContent.append("<div class='container'>");
            emailContent.append("<div class='header'>");
            emailContent.append("<h1>HUTECH BookStore</h1>");
            emailContent.append("<p>Cảm ơn bạn đã mua hàng!</p>");
            emailContent.append("</div>");

            emailContent.append("<div class='order-info'>");
            emailContent.append("<h2>Thông tin đơn hàng</h2>");
            emailContent.append("<p><strong>Mã hóa đơn:</strong> #").append(invoice.getId()).append("</p>");
            emailContent.append("<p><strong>Ngày đặt:</strong> ")
                    .append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(invoice.getInvoiceDate()))
                    .append("</p>");
            emailContent.append("<p><strong>Tên khách hàng:</strong> ").append(user.getUsername()).append("</p>");
            emailContent.append("<p><strong>Email:</strong> ").append(user.getEmail()).append("</p>");
            emailContent.append("</div>");

            emailContent.append("<div class='order-info'>");
            emailContent.append("<h3>Chi tiết sản phẩm</h3>");
            emailContent.append("<table>");
            emailContent.append("<tr><th>Tên sách</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr>");

            for (var itemInvoice : invoice.getItemInvoices()) {
                double lineTotal = itemInvoice.getBook().getPrice() * itemInvoice.getQuantity();
                emailContent.append("<tr>");
                emailContent.append("<td>").append(itemInvoice.getBook().getTitle()).append("</td>");
                emailContent.append("<td>").append(itemInvoice.getQuantity()).append("</td>");
                emailContent.append("<td>").append(String.format("%,.0f VNĐ", itemInvoice.getBook().getPrice()))
                        .append("</td>");
                emailContent.append("<td>").append(String.format("%,.0f VNĐ", lineTotal)).append("</td>");
                emailContent.append("</tr>");
            }

            emailContent.append("</table>");
            emailContent.append("</div>");

            emailContent.append("<div style='text-align: right; margin-top: 20px;'>");
            emailContent.append("<h3 class='total'>Tổng cộng: ").append(String.format("%,.0f VNĐ", invoice.getPrice()))
                    .append("</h3>");
            emailContent.append("</div>");

            emailContent.append("<div class='footer'>");
            emailContent.append("<p>Trạng thái đơn hàng: <strong style='color: #ff9800;'>Đang xử lý</strong></p>");
            emailContent.append("<p>Cảm ơn bạn đã tin tưởng HUTECH BookStore!</p>");
            emailContent.append("<p>Nếu có bất kỳ câu hỏi, vui lòng liên hệ: support@hutechbookstore.com</p>");
            emailContent.append("</div>");

            emailContent.append("</div></body></html>");

            // Gửi email với định dạng HTML
            sendHtmlEmail(user.getEmail(), subject, emailContent.toString());
            log.info("✅ Email hóa đơn đã gửi thành công tới: {} - Mã hóa đơn: #{}", user.getEmail(), invoice.getId());
        } catch (Exception e) {
            log.error("❌ Lỗi gửi email hóa đơn tới: {} - {}", user.getEmail(), e.getMessage(), e);
        }
    }
}