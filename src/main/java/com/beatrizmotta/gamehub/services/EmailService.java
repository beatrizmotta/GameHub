package com.beatrizmotta.gamehub.services;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final String redefinePasswordFileName = "password_redefine.html";
    private final String emailVerificationFileName = "email_verification.html";

    @Value("${frontend.url}")
    private String frontendUrl;

    private final JavaMailSender mailSender;
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Value("${spring.mail.username}")
    private String from;

    public void sendVerificationEmail(String email, String verificationToken) {
        String subject = "Email de verificação";
        String path = "/verify";
        sendEmail(emailVerificationFileName, email, verificationToken, subject, path);
    }

    public void sendResetPasswordEmail(String email, String verificationToken) {
        String subject = "Esqueceu a senha";
        String path = "/forgot-password";
        sendEmail(redefinePasswordFileName, email, verificationToken, subject, path);
    }

    private void sendEmail(String templateFileName, String email, String verificationToken, String subject, String path) {
        try {
            String actionUrl = frontendUrl + path + "/" + verificationToken;

            String content = TemplateBuilderService.getTemplateAsString("auth/" +templateFileName).formatted(email, actionUrl);
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}
