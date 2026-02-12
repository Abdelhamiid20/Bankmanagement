package bank.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.awt.Desktop;
import java.awt.Color;

public class PDFGenerator {

    public static void generateTransferReceipt(String fromAcc, String toAcc, double amount, String transactionId) {
        Document document = new Document(PageSize.A6); // Format plus petit, idéal pour un reçu
        try {
            // Création du dossier receipts s'il n0existe pas
            File directory = new File("receipts");
            if (!directory.exists()) directory.mkdir();

            PdfWriter.getInstance(document, new FileOutputStream("receipts/Receipt_" + transactionId + ".pdf"));
            document.open();

            // Style de la police
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            // En-tête
            Paragraph title = new Paragraph("HMITTY BANK", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Transfer Receipt", boldFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitle);

            document.add(new Paragraph("\n")); // Espace

            // Détails de la transaction
            document.add(new Paragraph("Transaction ID: " + transactionId, normalFont));
            document.add(new Paragraph("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), normalFont));
            document.add(new Paragraph("--------------------------------------------------"));

            document.add(new Paragraph("From Account: " + fromAcc, normalFont));
            document.add(new Paragraph("To Account: " + toAcc, normalFont));
            
            Paragraph amountPara = new Paragraph("Amount: " + amount + " DH", boldFont);
            amountPara.setSpacingBefore(10f);
            document.add(amountPara);

            document.add(new Paragraph("\n--------------------------------------------------"));
            
            // Note de bas de page
            Paragraph footer = new Paragraph("Thank you for using our digital services.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }
    public static void openFile(String filePath) {
    try {
        File file = new File(filePath);
        if (file.exists()) {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                System.out.println("Awt Desktop is not supported on this platform.");
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
}