package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.employee.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    /**
     * Writes and sends the welcome email in an {@code email-} thread. The caller doesn't wait, so
     * nobody could catch an exception from here. It is logged instead, without the address.
     *
     * @param employeeId the employee id, for the log
     * @param to         the email address
     * @param firstName  the person's first name
     * @param password   the password, before hashing
     */
    @Async("emailExecutor")
    @Override
    public void sendPassword(Long employeeId, String to, String firstName, String password) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("no-reply@example.com");
        mail.setTo(to);
        mail.setSubject("Your leave system login");
        mail.setText("Hello " + firstName + ",\n\nYour password is: " + password);
        try {
            mailSender.send(mail);
            log.info("Password email sent to employee {}", employeeId);
        } catch (MailException ex) {
            log.error("Password email to employee {} could not be sent: {}", employeeId, ex.getClass().getSimpleName());
        }
    }
}
