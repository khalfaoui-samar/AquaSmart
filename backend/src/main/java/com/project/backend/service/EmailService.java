package com.project.backend.service;

import com.project.backend.entites.Notification;
import com.project.backend.entites.User;
import com.project.backend.repository.NotificationRepository;
import com.project.backend.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${spring.mail.username:noreply@smartirrigation.com}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private void saveNotification(String email, String message, String type) {
        userRepository.findByEmail(email).ifPresent(user -> {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setMessage(message);
            notification.setType(type);
            notification.setLu(false);
            notification.setDateEnvoi(new Date());
            notificationRepository.save(notification);
        });
    }

    public void sendOtpEmail(String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Votre code de vérification");
        String text = "Votre code de vérification pour la réinitialisation de votre mot de passe est : " + otp +
                "\nCe code expirera dans 10 minutes.";
        message.setText(text);
        mailSender.send(message);

        saveNotification(to, "Code de vérification envoyé : " + otp, "OTP_VERIFICATION");
    }

    public void sendPlanningPropositionEmail(
            String to,
            String nomPlante,
            String frequence,
            int dureeMinutes,
            float quantiteEau,
            String acceptUrl,
            String rejectUrl) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(" Plan d'arrosage pour votre " + nomPlante);

            String safeNomPlante = nomPlante != null ? nomPlante : "votre plante";
            String safeFrequence = frequence != null ? frequence : "non spécifiée";

            // Générer le planning hebdomadaire
            String planningHtml = generateWeeklyPlanHtml(safeFrequence, dureeMinutes, quantiteEau);

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#16a34a;\"> Plan d'arrosage proposé</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">Voici le plan d'arrosage détaillé par semaine pour votre plante <b style=\"color:#16a34a;\">" + escapeHtml(safeNomPlante) + "</b> :</p>"
                    + "<div style=\"background:#f0fdf4;border:2px solid #16a34a;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<h3 style=\"margin:0 0 12px 0;color:#16a34a;\"> Planning hebdomadaire</h3>"
                    + planningHtml
                    + "</div>"
                    + "<div style=\"background:#fef3c7;border:2px solid #f59e0b;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;color:#92400e;font-size:16px;\">"
                    + "<b> AVERTISSEMENT IMPORTANT :</b><br><br>"
                    + "<b>Si vous n'acceptez pas ce plan, vous DEVEZ obligatoirement passer en mode MANUEL depuis l'application, "
                    + "sinon l'arrosage de votre plante ne fonctionnera PAS correctement !</b>"
                    + "</p>"
                    + "</div>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<a href=\"" + escapeHtmlAttribute(acceptUrl) + "\" "
                    + "style=\"display:inline-block;background:#16a34a;color:#ffffff;text-decoration:none;"
                    + "padding:14px 32px;border-radius:8px;font-weight:700;font-size:16px;margin:0 8px;\">"
                    + " Accepter le plan</a>"
                    + "<a href=\"" + escapeHtmlAttribute(rejectUrl) + "\" "
                    + "style=\"display:inline-block;background:#dc2626;color:#ffffff;text-decoration:none;"
                    + "padding:14px 32px;border-radius:8px;font-weight:700;font-size:16px;margin:0 8px;\">"
                    + " Passer en mode manuel</a>"
                    + "</div>"
                    + "<p style=\"margin:16px 0 0 0;font-size:12px;color:#6b7280;\">"
                    + "Si les boutons ne fonctionnent pas :<br/>"
                    + "Accepter : <span style=\"word-break:break-all\">" + escapeHtml(acceptUrl) + "</span><br/>"
                    + "Mode manuel : <span style=\"word-break:break-all\">" + escapeHtml(rejectUrl) + "</span>"
                    + "</p>"
                    + "<p style=\"margin:24px 0 0 0;font-size:12px;color:#6b7280;text-align:center;\">"
                    + " Smart Irrigation System - Gestion intelligente de l'arrosage"
                    + "</p>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Proposition de plan d'arrosage pour " + nomPlante, "PROPOSITION_PLAN");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de planning", e);
        }
    }

    private String generateWeeklyPlanHtml(String frequence, int dureeMinutes, float quantiteEau) {
        StringBuilder html = new StringBuilder();
        html.append("<table style=\"width:100%;border-collapse:collapse;margin-top:12px;\">");
        html.append("<tr style=\"background:#16a34a;color:white;\">");
        html.append("<th style=\"padding:12px;text-align:left;border:1px solid #16a34a;\">Jour</th>");
        html.append("<th style=\"padding:12px;text-align:center;border:1px solid #16a34a;\">Arrosage</th>");
        html.append("<th style=\"padding:12px;text-align:center;border:1px solid #16a34a;\">Durée</th>");
        html.append("<th style=\"padding:12px;text-align:center;border:1px solid #16a34a;\">Quantité</th>");
        html.append("</tr>");

        String[] jours = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
        boolean[] arrosageJours;

        // Définir les jours d'arrosage selon la fréquence
        switch (frequence.toUpperCase()) {
            case "QUOTIDIEN":
                arrosageJours = new boolean[]{true, true, true, true, true, true, true};
                break;
            case "BIQUOTIDIEN":
                arrosageJours = new boolean[]{true, false, true, false, true, false, true};
                break;
            case "TRIQUOTIDIEN":
                arrosageJours = new boolean[]{true, false, false, true, false, false, true};
                break;
            default:
                arrosageJours = new boolean[]{true, true, true, true, true, false, false};
        }

        for (int i = 0; i < jours.length; i++) {
            boolean arrose = arrosageJours[i];
            String bgColor = i % 2 == 0 ? "#f0fdf4" : "#ffffff";
            html.append("<tr style=\"background:" + bgColor + ";\">");
            html.append("<td style=\"padding:10px;border:1px solid #bbf7d0;\"><b>" + jours[i] + "</b></td>");
            if (arrose) {
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;color:#16a34a;\"> OUI</td>");
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;\">" + dureeMinutes + " min</td>");
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;\">" + String.format("%.1f", quantiteEau) + " L</td>");
            } else {
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;color:#9ca3af;\">-</td>");
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;color:#9ca3af;\">-</td>");
                html.append("<td style=\"padding:10px;text-align:center;border:1px solid #bbf7d0;color:#9ca3af;\">-</td>");
            }
            html.append("</tr>");
        }

        html.append("</table>");
        html.append("<p style=\"margin-top:12px;font-size:14px;color:#4b5563;\">");
        html.append("<b>Fréquence :</b> " + frequence + " | ");
        html.append("<b>Total semaine :</b> " + calculateTotalWater(arrosageJours, quantiteEau) + " litres");
        html.append("</p>");

        return html.toString();
    }

    private String calculateTotalWater(boolean[] arrosageJours, float quantiteEau) {
        int count = 0;
        for (boolean b : arrosageJours) {
            if (b) count++;
        }
        return String.format("%.1f", count * quantiteEau);
    }

    public void sendDrySoilAlert(String to, String nomPlante, int humiditeActuelle) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("⚠️ Alerte : Humidité faible pour votre " + (nomPlante != null ? nomPlante : "plante"));

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#dc2626;\">⚠️ Alerte Humidité Faible</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">Le système a détecté que l’humidité du sol de votre plante <b style=\"color:#16a34a;\">" 
                    + escapeHtml(nomPlante != null ? nomPlante : "plante") + "</b> est inférieure au seuil recommandé.</p>"
                    + "<div style=\"background:#fee2e2;border:2px solid #dc2626;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:18px;text-align:center;\">"
                    + "Humidité actuelle : <b style=\"color:#dc2626;font-size:24px;\">" + humiditeActuelle + "%</b>"
                    + "</p>"
                    + "</div>"
                    + "<p style=\"margin:0 0 16px 0\">Veuillez arroser votre plante manuellement ou activer la pompe depuis l’application.</p>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Alerte Humidité Faible : " + humiditeActuelle + "% pour " + nomPlante, "ALERTE_HUMIDITE");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'alerte d'humidité", e);
        }
    }

    public void sendWaterLevelAlert(String to) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("⚠️ Alerte : Niveau d'eau du réservoir faible");

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#dc2626;\">⚠️ Niveau d'eau critique</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">Le système d’arrosage intelligent a détecté que le niveau d’eau du réservoir est presque vide.</p>"
                    + "<div style=\"background:#fff7ed;border:2px solid #f97316;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;color:#9a3412;\">"
                    + "Veuillez remplir le réservoir afin d’assurer le bon fonctionnement de l’arrosage automatique et éviter l’arrêt de la pompe."
                    + "</p>"
                    + "</div>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Alerte : Niveau d'eau du réservoir critique", "ALERTE_RESERVOIR");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'alerte de niveau d'eau", e);
        }
    }

    public void sendWateringTriggeredEmail(String to, String nomPlante, int dureeMinutes) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("💧 Arrosage déclenché pour votre " + nomPlante);

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#16a34a;\">💧 Arrosage en cours</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">C'est l'heure prévue pour l'arrosage de votre <b style=\"color:#16a34a;\">" + escapeHtml(nomPlante) + "</b>.</p>"
                    + "<div style=\"background:#f0fdf4;border:2px solid #16a34a;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;text-align:center;\">"
                    + "L'arrosage a été <b>déclenché automatiquement</b> pour une durée de <b>" + dureeMinutes + " minutes</b>."
                    + "</p>"
                    + "</div>"
                    + "<p style=\"margin:0 0 16px 0\">Si vous souhaitez arrêter l'arrosage avant la fin, vous pouvez accéder à l'application mobile pour fermer la pompe.</p>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Arrosage automatique déclenché pour " + nomPlante + " (" + dureeMinutes + " min)", "ARROSAGE_DECLENCHE");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email d'arrosage déclenché", e);
        }
    }

    public void sendSoilWetNoWateringEmail(String to, String nomPlante, int humidite) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("🌿 Arrosage non nécessaire pour votre " + nomPlante);

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#2563eb;\">🌿 Sol déjà humide</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">C'est l'heure prévue pour l'arrosage de votre <b style=\"color:#16a34a;\">" + escapeHtml(nomPlante) + "</b>.</p>"
                    + "<div style=\"background:#eff6ff;border:2px solid #2563eb;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;text-align:center;\">"
                    + "L'arrosage n'a <b>pas été déclenché</b> car le sol est déjà suffisamment humide (<b>" + humidite + "%</b>)."
                    + "</p>"
                    + "</div>"
                    + "<p style=\"margin:0 0 16px 0\">Si vous souhaitez tout de même arroser, vous pouvez le faire manuellement depuis l'application mobile.</p>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Arrosage ignoré pour " + nomPlante + " (Sol déjà humide : " + humidite + "%)", "ARROSAGE_IGNORE_HUMIDITE");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de sol humide", e);
        }
    }

    public void sendLowWaterLevelNoWateringEmail(String to, String nomPlante) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("⚠️ Impossible d'arroser votre " + nomPlante + " : Réservoir vide");

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#ea580c;\">⚠️ Réservoir d'eau insuffisant</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">C'est l'heure prévue pour l'arrosage de votre <b style=\"color:#16a34a;\">" + escapeHtml(nomPlante) + "</b>.</p>"
                    + "<div style=\"background:#fff7ed;border:2px solid #ea580c;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;color:#9a3412;text-align:center;\">"
                    + "L'arrosage n'a <b>pas pu être déclenché</b> car le niveau d'eau dans le réservoir est trop faible."
                    + "</p>"
                    + "</div>"
                    + "<p style=\"margin:0 0 16px 0\">Veuillez remplir le réservoir pour permettre au système de fonctionner correctement.</p>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "Arrosage impossible pour " + nomPlante + " (Niveau d'eau réservoir faible)", "ARROSAGE_IMPOSSIBLE_EAU");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de réservoir vide", e);
        }
    }

    public void sendPumpStartedEmail(String to, String triggeredBy) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("💧 AquaSmart : L'arrosage a commencé");

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#16a34a;\">💧 Arrosage en cours</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">La pompe d'arrosage a été activée.</p>"
                    + "<div style=\"background:#f0fdf4;border:2px solid #16a34a;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;text-align:center;\">"
                    + "L'arrosage a <b>commencé</b> (déclenché par : <b>" + escapeHtml(triggeredBy) + "</b>)."
                    + "</p>"
                    + "</div>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "L'arrosage a commencé (par " + triggeredBy + ")", "POMPE_ACTIVED");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de démarrage de la pompe", e);
        }
    }

    public void sendPumpStoppedEmail(String to, String stoppedBy) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("🛑 AquaSmart : L'arrosage est arrêté");

            String html = ""
                    + "<div style=\"font-family:Arial,sans-serif;line-height:1.5;color:#1f2937;max-width:600px;\">"
                    + "<h2 style=\"margin:0 0 16px 0;color:#dc2626;\">🛑 Arrosage arrêté</h2>"
                    + "<p style=\"margin:0 0 16px 0\">Bonjour,</p>"
                    + "<p style=\"margin:0 0 16px 0\">La pompe d'arrosage a été désactivée.</p>"
                    + "<div style=\"background:#fee2e2;border:2px solid #dc2626;border-radius:12px;padding:20px;margin:16px 0;\">"
                    + "<p style=\"margin:0;font-size:16px;text-align:center;\">"
                    + "L'arrosage est <b>arrêté</b> (action par : <b>" + escapeHtml(stoppedBy) + "</b>)."
                    + "</p>"
                    + "</div>"
                    + "<div style=\"text-align:center;margin:24px 0;\">"
                    + "<p style=\"margin:0;color:#6b7280;font-style:italic;\">Cordialement,<br>AquaSmart</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(html, true);
            mailSender.send(mimeMessage);

            saveNotification(to, "L'arrosage est arrêté (par " + stoppedBy + ")", "POMPE_DESACTIVED");
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email d'arrêt de la pompe", e);
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String escapeHtmlAttribute(String value) {
        return escapeHtml(value);
    }
}
