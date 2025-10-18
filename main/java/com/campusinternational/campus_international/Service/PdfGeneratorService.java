package com.campusinternational.campus_international.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.xhtmlrenderer.pdf.ITextRenderer;

import com.campusinternational.campus_international.Entity.Recu;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.TypeRecu;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class PdfGeneratorService {

    // ✅ correction ici (majuscule et bon type)
    private final TemplateEngine templateEngine;

    @Value("${app.pdf.storage.path:/uploads/recus/}")
    private String pdfStoragePath;

    /**
     * /**
     * Générer le PDF d'un reçu
     */
    public String genererPdfRecu(Recu recu) throws IOException {
        log.info("Génération du PDF pour le reçu: {}", recu.getReference());

        // Créer le répertoire s'il n'existe pas
        Path storagePath = Paths.get(pdfStoragePath);
        if (!Files.exists(storagePath)) {
            Files.createDirectories(storagePath);
        }

        // Déterminer le template à utiliser
        String templateName = determinerTemplate(recu.getPays(), recu.getTypeRecu());

        // Préparer le contexte Thymeleaf
        Context context = new Context();
        context.setVariable("recu", recu);
        context.setVariable("client", recu.getClient());
        context.setVariable("consultant", recu.getConsultant());
        context.setVariable("dateFormatee", recu.getDateRecu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        context.setVariable("montantFormate", String.format("%.2f", recu.getMontant()));
        context.setVariable("resteFormate", String.format("%.2f", recu.getReste()));

        // Générer le HTML
        String htmlContent = templateEngine.process(templateName, context);

        // Générer le nom du fichier PDF
        String fileName = String.format("recu_%s_%s.pdf",
                recu.getReference().replace("/", "_"),
                System.currentTimeMillis());
        String filePath = pdfStoragePath + fileName;

        // Convertir HTML en PDF
        try (OutputStream outputStream = new FileOutputStream(filePath)) {
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(htmlContent);
            renderer.layout();
            try {
                renderer.createPDF(outputStream);
            } catch (Exception e) {
                throw new IOException("Erreur lors de la génération du PDF", e);
            }
            log.info("PDF généré avec succès: {}", filePath);
        }

        return filePath;
    }

    /**
     * Récupérer le fichier PDF
     */
    public File getPdfFile(String pdfPath) {
        File file = new File(pdfPath);
        if (!file.exists()) {
            throw new RuntimeException("Fichier PDF non trouvé: " + pdfPath);
        }
        return file;
    }

    /**
     * Déterminer le template selon le pays et le type
     */
    private String determinerTemplate(Pays pays, TypeRecu typeRecu) {
        String suffix = (typeRecu == TypeRecu.A_DISTANCE) ? "-distance" : "-sur-place";

        return switch (pays) {
            case FRANCE -> "pdf-templates/recu-france" + suffix;
            case ESPAGNE -> "pdf-templates/recu-espagne" + suffix;
            case UK -> "pdf-templates/recu-uk" + suffix;
            case CHINE -> "pdf-templates/recu-chine" + suffix;
            case CHYPRE -> "pdf-templates/recu-chypre" + suffix;
            case USA -> "pdf-templates/recu-usa";
            default -> "pdf-templates/recu-general" + suffix;
        };
    }
}
