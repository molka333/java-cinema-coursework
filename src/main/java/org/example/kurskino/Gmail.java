package org.example.kurskino;

import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class Gmail {
                                //кому отправить, заголовок, текст
    public static void sendEmail(String recipient, String subject, String content) {
        final String username = "kinoteatrpudz@gmail.com"; // Ваш email
        final String password = "raak ikah vrei qnxu";        // Ваш пароль

        // Установка свойств для подключения к SMTP серверу
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com"); // Замените на ваш SMTP сервер
        props.put("mail.smtp.port", "587"); // Обычно 587 для TLS

        // Получение сеанса для отправки сообщения
        Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        try {
            // Создание сообщения
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            message.setSubject(subject);
            message.setText(content);

            // Отправка сообщения
            Transport.send(message);

            System.out.println("Сообщение успешно отправлено!");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
