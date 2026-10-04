package com.example.product_identification_app;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.Toast;

import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Sends an email in the background using JavaMail (via the bundled mail.jar).
 *
 * ⚠️  SECURITY NOTE: SMTP credentials are kept here for compatibility with
 *     the existing codebase.  In production, move them to a backend/server
 *     or use a secure secrets manager — never ship plain-text passwords
 *     in a production APK.
 *
 * AsyncTask is deprecated in API 30+.  For new code, prefer
 * java.util.concurrent.ExecutorService + a Handler, but AsyncTask is
 * retained here since the project targets API 33 with minSdk 21.
 */
@SuppressWarnings("deprecation")
public class send extends AsyncTask<Void, Void, Boolean> {

    private final Context context;
    private final String  email;
    private final String  subject;
    private final String  message;

    // FIX: constructor now accepts nullable email; handled in doInBackground
    public send(Context context, String email, String subject, String message) {
        this.context = context;
        this.email   = email;
        this.subject = subject;
        this.message = message;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        // FIX: removed null-risk — email could be null/empty, guard before showing
        if (email != null && !email.isEmpty()) {
            Toast.makeText(context, "Sending order to: " + email, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected Boolean doInBackground(Void... voids) {
        // FIX: guard against null/empty recipient address crashing Transport.send()
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        final String senderUsername = "madhuri.sct@gmail.com";
        // NOTE: App-password; rotate this regularly
        String senderPassword = "qbfpnsybximtxbgp";

        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        // FIX: add connection/read timeouts so the thread does not block indefinitely
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout",           "10000");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderUsername, senderPassword);
            }
        });

        try {
            // FIX: validate recipient address before building the message
            InternetAddress[] recipients = InternetAddress.parse(email.trim());
            if (recipients.length == 0) return false;

            Message mm = new MimeMessage(session);
            mm.setFrom(new InternetAddress(senderUsername));
            mm.setRecipients(Message.RecipientType.TO, recipients);
            mm.setSubject(subject != null ? subject : "Order Notification");
            mm.setText(message  != null ? message : "");

            Transport.send(mm);
            return true;

        } catch (AddressException e) {
            // FIX: was completely swallowed; log it
            e.printStackTrace();
            return false;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onPostExecute(Boolean success) {
        super.onPostExecute(success);
        // FIX: result was never reported back to UI
        if (success) {
            Toast.makeText(context, "Order email sent successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Failed to send order email", Toast.LENGTH_SHORT).show();
        }
    }
}
