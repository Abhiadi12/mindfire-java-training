package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.employee.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    /**
     * Writes and sends the welcome email.
     *
     * @param to        the email address
     * @param firstName the person's first name
     * @param password  the password, before hashing
     */
    @Override
    public void sendPassword(String to, String firstName, String password) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("no-reply@example.com");
        mail.setTo(to);
        mail.setSubject("Your leave system login");
        mail.setText("Hello " + firstName + ",\n\nYour password is: " + password);
        mailSender.send(mail);
    }
}
