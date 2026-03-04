package com.ecommerce.service;

import com.ecommerce.entity.CustomerOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) { this.mailSender = mailSender; }

    public void sendOrderConfirmation(String toEmail, CustomerOrder order) {
        try {
            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, false);
            helper.setTo(toEmail);
            helper.setSubject("Order Confirmation #" + order.getId());
            helper.setText("Your order has been placed successfully. Total: " + order.getTotalAmount());
            mailSender.send(message);
            log.info("Order confirmation mail sent to {} for order {}", toEmail, order.getId());
        } catch (Exception ex) {
            log.warn("Mail sending failed (simulated fallback): {}", ex.getMessage());
        }
    }
}
