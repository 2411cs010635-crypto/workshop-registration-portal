package com.workshop.portal.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.workshop.portal.entity.Attendance;
import com.workshop.portal.entity.Certificate;
import com.workshop.portal.entity.Registration;
import com.workshop.portal.repository.AttendanceRepository;
import com.workshop.portal.repository.CertificateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Value("${certificate.storage.path}")
    private String storagePath;

    public Certificate generateCertificate(Long registrationId) {
        Registration registration = registrationService.getRegistrationById(registrationId);

        if (registration.getStatus() != Registration.RegistrationStatus.CONFIRMED) {
            throw new RuntimeException("Cannot issue certificate: registration/payment not confirmed");
        }

        Attendance attendance = attendanceRepository.findByRegistrationId(registrationId)
                .orElseThrow(() -> new RuntimeException("Cannot issue certificate: attendance not marked"));

        if (!attendance.isPresent()) {
            throw new RuntimeException("Cannot issue certificate: student was marked absent");
        }

        certificateRepository.findByRegistrationId(registrationId).ifPresent(c -> {
            throw new RuntimeException("Certificate already issued for this registration");
        });

        String code = "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        try {
            File dir = new File(storagePath);
            if (!dir.exists()) dir.mkdirs();

            String fileName = "certificate_" + registrationId + "_" + code + ".pdf";
            String filePath = storagePath + File.separator + fileName;

            generatePdf(filePath, code, registration);

            Certificate certificate = new Certificate();
            certificate.setRegistration(registration);
            certificate.setCertificateCode(code);
            certificate.setFilePath(filePath);

            return certificateRepository.save(certificate);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate certificate PDF: " + e.getMessage(), e);
        }
    }

    private void generatePdf(String filePath, String code, Registration registration) throws Exception {
        Document document = new Document(PageSize.A4.rotate(), 50, 50, 50, 50);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 28, Font.BOLD, BaseColor.DARK_GRAY);
        Font subFont = new Font(Font.FontFamily.HELVETICA, 16, Font.NORMAL, BaseColor.BLACK);
        Font nameFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLDITALIC, new BaseColor(30, 60, 120));
        Font smallFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.GRAY);

        Paragraph title = new Paragraph("Certificate of Participation", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(30);
        document.add(title);

        Paragraph presentedTo = new Paragraph("This certificate is proudly presented to", subFont);
        presentedTo.setAlignment(Element.ALIGN_CENTER);
        document.add(presentedTo);

        Paragraph name = new Paragraph(registration.getStudent().getName(), nameFont);
        name.setAlignment(Element.ALIGN_CENTER);
        name.setSpacingBefore(15);
        name.setSpacingAfter(15);
        document.add(name);

        String dateStr = registration.getWorkshop().getWorkshopDate() != null
                ? registration.getWorkshop().getWorkshopDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                : "";

        Paragraph body = new Paragraph(
                "for successfully participating in the workshop \"" + registration.getWorkshop().getTitle() +
                        "\" held on " + dateStr + ".",
                subFont);
        body.setAlignment(Element.ALIGN_CENTER);
        body.setSpacingAfter(40);
        document.add(body);

        Paragraph codeP = new Paragraph("Certificate Code: " + code, smallFont);
        codeP.setAlignment(Element.ALIGN_CENTER);
        document.add(codeP);

        document.close();
    }

    public Certificate getByRegistration(Long registrationId) {
        return certificateRepository.findByRegistrationId(registrationId)
                .orElseThrow(() -> new RuntimeException("No certificate found for registration id: " + registrationId));
    }

    public Resource loadCertificateFile(Long registrationId) {
        Certificate certificate = getByRegistration(registrationId);
        return new FileSystemResource(certificate.getFilePath());
    }
}
