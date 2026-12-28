package com.ecommerce.notificationservice.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * Service responsible for sending transactional emails via Gmail SMTP using JavaMailSender.
 * Compatible with Spring Boot 3.x and Java 17 (Jakarta EE).
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    /**
     * Sends an HTML email using JavaMailSender and Jakarta Mail MimeMessage.
     *
     * @param toRecipient recipient email address
     * @param subject     email subject line
     * @param htmlBody    formatted HTML content
     */
    public void sendHtmlEmail(String toRecipient, String subject, String htmlBody) {
        if (mailSender == null || senderEmail == null || senderEmail.isBlank()) {
            logger.warn("⚠️ Email service bypassed: MAIL_USERNAME or JavaMailSender is not configured. Email to {} not sent.", toRecipient);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            // UTF-8 multipart helper
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(senderEmail);
            helper.setTo(toRecipient);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = HTML content

            mailSender.send(message);
            logger.info("📧 Email sent successfully | To: {} | Subject: '{}'", toRecipient, subject);

        } catch (MessagingException e) {
            logger.error("❌ Failed to send email to {}: {}", toRecipient, e.getMessage(), e);
        } catch (Exception e) {
            logger.error("❌ Unexpected error while sending email to {}: {}", toRecipient, e.getMessage(), e);
        }
    }

    /**
     * 1. Seller Account Approved
     */
    public void sendSellerApprovalEmail(String sellerEmail, String sellerName, String businessName) {
        String subject = "🎉 Congratulations! Your Seller Account has been Approved";
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #2e7d32;">Welcome to our Marketplace!</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>Great news! Your seller registration for <strong>%s</strong> has been reviewed and <strong style="color: #2e7d32;">APPROVED</strong> by the platform administrator.</p>
                <p>You can now log in to your seller portal, list your products, and begin selling.</p>
                <div style="margin: 25px 0;">
                    <a href="http://localhost:8080/api/auth/login" style="background-color: #2e7d32; color: #ffffff; padding: 12px 24px; text-decoration: none; border-radius: 4px; display: inline-block;">Go to Seller Login</a>
                </div>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">If you have any questions, reply to this email or contact support.</p>
            </div>
            """.formatted(sellerName, businessName);

        sendHtmlEmail(sellerEmail, subject, content);
    }

    /**
     * 2. Seller Account Rejected
     */
    public void sendSellerRejectionEmail(String sellerEmail, String sellerName, String reason) {
        String subject = "Update regarding your Seller Registration";
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #c62828;">Seller Registration Update</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>Thank you for your interest in joining our marketplace. After reviewing your application, our moderation team was unable to approve your seller account at this time.</p>
                <div style="background-color: #ffebee; border-left: 4px solid #c62828; padding: 12px; margin: 15px 0;">
                    <strong>Reason for Decision:</strong>
                    <p style="margin: 5px 0 0 0;">%s</p>
                </div>
                <p>If you believe this decision was made in error or if you have corrected the details, you are welcome to submit a new application.</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">Marketplace Seller Operations Team</p>
            </div>
            """.formatted(sellerName, (reason != null && !reason.isBlank()) ? reason : "Information did not satisfy verification criteria.");

        sendHtmlEmail(sellerEmail, subject, content);
    }

    /**
     * 3. Product Approved
     */
    public void sendProductApprovalEmail(String sellerEmail, String productName, Long productId) {
        String subject = "✅ Your Product is Now Live on the Store!";
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #1565c0;">Product Approved & Published</h2>
                <p>Hello,</p>
                <p>Your product <strong>%s</strong> (ID: %d) has passed our quality guidelines and was approved by the admin.</p>
                <p>It is now live in the store catalog and available for customers to order!</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">Thank you for selling with us!</p>
            </div>
            """.formatted(productName, productId);

        sendHtmlEmail(sellerEmail, subject, content);
    }

    /**
     * 4. Product Rejected
     */
    public void sendProductRejectionEmail(String sellerEmail, String productName, Long productId, String reason) {
        String subject = "❌ Product Listing Rejected: " + productName;
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #c62828;">Product Review Feedback</h2>
                <p>Hello,</p>
                <p>Your product listing for <strong>%s</strong> (ID: %d) could not be approved for our public catalog.</p>
                <div style="background-color: #fff3e0; border-left: 4px solid #ef6c00; padding: 12px; margin: 15px 0;">
                    <strong>Reviewer Feedback:</strong>
                    <p style="margin: 5px 0 0 0;">%s</p>
                </div>
                <p>Please update the product details and re-submit it for approval.</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">Marketplace Catalog Team</p>
            </div>
            """.formatted(productName, productId, (reason != null && !reason.isBlank()) ? reason : "Does not meet listing standards.");

        sendHtmlEmail(sellerEmail, subject, content);
    }

    /**
     * 5. Order Confirmation
     */
    public void sendOrderConfirmationEmail(String customerEmail, Long orderId, Double amount, String message) {
        String subject = "📦 Order Confirmation - #" + orderId;
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #2e7d32;">Thank You For Your Order!</h2>
                <p>Hello,</p>
                <p>Your order <strong>#%d</strong> has been confirmed and is now being processed.</p>
                <table style="width: 100%%; border-collapse: collapse; margin: 20px 0;">
                    <tr style="background-color: #f5f5f5;">
                        <th style="padding: 10px; text-align: left; border: 1px solid #ddd;">Order ID</th>
                        <td style="padding: 10px; border: 1px solid #ddd;">#%d</td>
                    </tr>
                    <tr>
                        <th style="padding: 10px; text-align: left; border: 1px solid #ddd;">Total Amount</th>
                        <td style="padding: 10px; border: 1px solid #ddd;">$%.2f</td>
                    </tr>
                    <tr style="background-color: #f5f5f5;">
                        <th style="padding: 10px; text-align: left; border: 1px solid #ddd;">Status</th>
                        <td style="padding: 10px; border: 1px solid #ddd; color: #2e7d32; font-weight: bold;">CONFIRMED</td>
                    </tr>
                </table>
                <p>%s</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">You will receive another update when your package ships.</p>
            </div>
            """.formatted(orderId, orderId, (amount != null ? amount : 0.0), (message != null ? message : ""));

        sendHtmlEmail(customerEmail, subject, content);
    }

    /**
     * 6. Payment Success
     */
    public void sendPaymentSuccessEmail(String customerEmail, Long orderId, Double amount, String transactionId) {
        String subject = "💳 Payment Receipt for Order #" + orderId;
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #2e7d32;">Payment Received</h2>
                <p>Hello,</p>
                <p>We successfully received your payment for order <strong>#%d</strong>.</p>
                <div style="background-color: #e8f5e9; padding: 15px; border-radius: 6px; margin: 15px 0;">
                    <p style="margin: 4px 0;"><strong>Amount Paid:</strong> $%.2f</p>
                    <p style="margin: 4px 0;"><strong>Transaction ID:</strong> %s</p>
                    <p style="margin: 4px 0;"><strong>Payment Status:</strong> SUCCESS</p>
                </div>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">This serves as your official payment receipt.</p>
            </div>
            """.formatted(orderId, (amount != null ? amount : 0.0), (transactionId != null ? transactionId : "TXN-" + System.currentTimeMillis()));

        sendHtmlEmail(customerEmail, subject, content);
    }

    /**
     * 7. Payment Failure
     */
    public void sendPaymentFailureEmail(String customerEmail, Long orderId, Double amount, String failureReason) {
        String subject = "⚠️ Payment Failed for Order #" + orderId;
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #c62828;">Payment Could Not Be Processed</h2>
                <p>Hello,</p>
                <p>We were unable to process your payment of <strong>$%.2f</strong> for order <strong>#%d</strong>.</p>
                <div style="background-color: #ffebee; border-left: 4px solid #c62828; padding: 12px; margin: 15px 0;">
                    <strong>Details:</strong> %s
                </div>
                <p>Your items have been safely returned to inventory and you were not charged. Please try again with a different payment method.</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">If you have any questions, our support team is here to help.</p>
            </div>
            """.formatted((amount != null ? amount : 0.0), orderId, (failureReason != null ? failureReason : "Transaction declined by issuing institution."));

        sendHtmlEmail(customerEmail, subject, content);
    }

    /**
     * 8. Forgot Password
     */
    public void sendForgotPasswordEmail(String recipientEmail, String resetTokenOrLink) {
        String subject = "🔒 Password Reset Request";
        String content = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #1976d2;">Reset Your Password</h2>
                <p>Hello,</p>
                <p>We received a request to reset your password. Use the token or link below to set a new password:</p>
                <div style="background-color: #f5f5f5; padding: 15px; border-radius: 6px; font-family: monospace; font-size: 16px; text-align: center; margin: 20px 0;">
                    %s
                </div>
                <p style="color: #d32f2f; font-size: 13px;">This reset code will expire in 15 minutes. If you did not make this request, you can safely ignore this email.</p>
                <hr style="border: none; border-top: 1px solid #eeeeee; margin: 20px 0;" />
                <p style="color: #777; font-size: 12px;">Security & Account Protection Team</p>
            </div>
            """.formatted(resetTokenOrLink);

        sendHtmlEmail(recipientEmail, subject, content);
    }
}
