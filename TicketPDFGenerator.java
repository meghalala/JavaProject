package com.railway;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TicketPDFGenerator {

    public static void generateTicketPDF(
            String pnr,
            int passengerId,
            String passengerName,
            int trainNo,
            String trainName,
            String source,
            String destination,
            String classType,
            String seatNo,
            String travelDate,
            String departure,
            String arrival,
            double fare,
            String status,
            String paymentMethod
    ) {
        try {
            String fileName = "Ticket_" + pnr + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            
            document.open();
            
            // Title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("INDIAN RAILWAYS TICKET", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            
            // Create table for ticket details
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            
            Font labelFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font valueFont = new Font(Font.FontFamily.HELVETICA, 12);
            
            // Add ticket details
            addTableRow(table, "PNR Number:", pnr, labelFont, valueFont);
            addTableRow(table, "Passenger ID:", String.valueOf(passengerId), labelFont, valueFont);
            addTableRow(table, "Passenger Name:", passengerName, labelFont, valueFont);
            addTableRow(table, "Train No/Name:", trainNo + " - " + trainName, labelFont, valueFont);
            addTableRow(table, "Source/Destination:", source + " -> " + destination, labelFont, valueFont);
            addTableRow(table, "Class Type:", classType, labelFont, valueFont);
            addTableRow(table, "Seat Number:", seatNo.isEmpty() ? "Not Assigned" : seatNo, labelFont, valueFont);
            addTableRow(table, "Travel Date:", travelDate, labelFont, valueFont);
            addTableRow(table, "Departure Time:", departure, labelFont, valueFont);
            addTableRow(table, "Arrival Time:", arrival, labelFont, valueFont);
            addTableRow(table, "Fare:", "Rs" + fare, labelFont, valueFont);
            addTableRow(table, "Booking Status:", status, labelFont, valueFont);
            addTableRow(table, "Payment Method:", paymentMethod, labelFont, valueFont);
            
            document.add(table);
            
            // Add generation timestamp
            document.add(new Paragraph(" "));
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            Paragraph timestamp = new Paragraph("Ticket Generated On: " + dtf.format(now), valueFont);
            timestamp.setAlignment(Element.ALIGN_CENTER);
            document.add(timestamp);
            
            document.close();
            System.out.println("PDF ticket saved as: " + fileName);
            
        } catch (Exception e) {
            System.out.println("Error generating PDF ticket: " + e.getMessage());
        }
    }
    
    private static void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}