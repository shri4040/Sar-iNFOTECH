package sar.hrservice.job.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {
	
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

	private JavaMailSender mailSender;

	private String fromEmail;

	private String adminEmail;

	public EmailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String fromEmail,
			@Value("${admin.email}") String adminEmail) {
		this.mailSender = mailSender;
		this.fromEmail = fromEmail;
		this.adminEmail = adminEmail;
	}

	public void sendJobApplicationEmail(String toEmail, String jobTitle) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setTo(toEmail);
			helper.setSubject("Thank You for Applying - " + jobTitle);
			helper.setFrom(fromEmail);

			// Email content with HTML formatting
			String emailContent = "<div style='font-family: Arial, sans-serif; padding: 10px; border: 1px solid #ddd; border-radius: 8px;'>"
					+ "<h2 style='color: #4CAF50;'>Thank You for Applying!</h2>" + "<p>Dear Applicant,</p>"
					+ "<p>We appreciate your interest in the <b>" + jobTitle + "</b> position. "
					+ "Your application has been received, and our team will review it shortly.</p>"
					+ "<p>If you are shortlisted, we will reach out to you for further discussions.</p>"
					+ "<p>Meanwhile, feel free to explore more opportunities on our website.</p>" + "<br>"
					+ "<p style='font-weight: bold;'>Best Regards,<br>HR Team</p>" + "</div>";

			helper.setText(emailContent, true); // true = HTML content

			mailSender.send(message);
			System.out.println("✅ Email sent successfully to " + toEmail);
		} catch (MessagingException e) {
			System.err.println("❌ Failed to send email: " + e.getMessage());
		}
	}

	 public void sendInquiryEmail(String name, String email, String phone, String subject, String description) {
	        try {
	            SimpleMailMessage message = new SimpleMailMessage();
	            message.setFrom(fromEmail);
	            message.setTo(adminEmail);
	            message.setSubject("New Enquiry from " + name);
	            message.setText("Full Name: " + name + "\nEmail: " + email + "\nPhone: " + phone +
	                    "\nSubject: " + subject + "\nDescription:\n" + description);

	            mailSender.send(message);
	            logger.info("Email sent successfully to {}", adminEmail);
	        } catch (MailException e) {
	            logger.error("Error sending email: {}", e.getMessage(), e);
	            throw new RuntimeException("Failed to send email", e);
	        }
	    }
	 
	 public void sendSimpleMail(String to, String subject, String body) {
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setFrom("your@email.com"); // replace with your verified sender
	        message.setTo(to);
	        message.setSubject(subject);
	        message.setText(body);
	        mailSender.send(message);
	    }
	 
	 public void sendOtpEmail(String to, String otp) {
		    String subject = "Password Reset OTP";
		    String body = "Your OTP for password reset is: " + otp + "\nIt is valid for 10 minutes.";

		    sendSimpleMail(to, subject, body);
		}

}
