package com.finance.service;

import com.finance.model.Expense;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Service for generating expense reports in CSV and PDF formats.
 */
@Service
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

    private final ExpenseService expenseService;

    public ReportService(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    /**
     * Generate a CSV report of all expenses for a user.
     * Returns raw CSV bytes.
     */
    public byte[] generateCsvReport(String userId) {
        logger.info("Generating CSV report for user: {}", userId);

        List<Expense> expenses = expenseService.getAllExpenses(userId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

            // Header row
            String[] header = {"Title", "Amount", "Category", "Date", "Notes", "Recurring"};
            writer.writeNext(header);

            // Data rows
            for (Expense expense : expenses) {
                String[] row = {
                        expense.getTitle(),
                        String.valueOf(expense.getAmount()),
                        expense.getCategory(),
                        expense.getDate() != null ? expense.getDate().toString() : "",
                        expense.getNotes() != null ? expense.getNotes() : "",
                        String.valueOf(expense.isRecurring())
                };
                writer.writeNext(row);
            }

            writer.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating CSV report: {}", e.getMessage());
            throw new RuntimeException("Failed to generate CSV report", e);
        }
    }

    /**
     * Generate a PDF report of all expenses for a user.
     * Returns raw PDF bytes with formatted table.
     */
    public byte[] generatePdfReport(String userId) {
        logger.info("Generating PDF report for user: {}", userId);

        List<Expense> expenses = expenseService.getAllExpenses(userId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter pdfWriter = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(pdfWriter);
            Document document = new Document(pdfDoc);

            // Title
            Paragraph title = new Paragraph("Smart Finance Tracker - Expense Report")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.DARK_GRAY);
            document.add(title);

            // Subtitle with total
            double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
            Paragraph subtitle = new Paragraph(
                    String.format("Total Expenses: $%.2f | Total Records: %d", total, expenses.size()))
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.GRAY);
            document.add(subtitle);
            document.add(new Paragraph("\n"));

            // Table
            float[] columnWidths = {3, 2, 2, 2, 3, 1.5f};
            Table table = new Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            // Header cells
            String[] headers = {"Title", "Amount", "Category", "Date", "Notes", "Recurring"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setBold().setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(ColorConstants.DARK_GRAY)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }

            // Data rows
            boolean alternate = false;
            for (Expense expense : expenses) {
                com.itextpdf.kernel.colors.Color bgColor = alternate
                        ? new com.itextpdf.kernel.colors.DeviceRgb(240, 240, 240)
                        : ColorConstants.WHITE;

                table.addCell(new Cell().add(new Paragraph(expense.getTitle())).setBackgroundColor(bgColor));
                table.addCell(new Cell().add(new Paragraph(String.format("$%.2f", expense.getAmount())))
                        .setTextAlignment(TextAlignment.RIGHT).setBackgroundColor(bgColor));
                table.addCell(new Cell().add(new Paragraph(expense.getCategory())).setBackgroundColor(bgColor));
                table.addCell(new Cell().add(new Paragraph(
                        expense.getDate() != null ? expense.getDate().toString() : "")).setBackgroundColor(bgColor));
                table.addCell(new Cell().add(new Paragraph(
                        expense.getNotes() != null ? expense.getNotes() : "")).setBackgroundColor(bgColor));
                table.addCell(new Cell().add(new Paragraph(expense.isRecurring() ? "Yes" : "No"))
                        .setTextAlignment(TextAlignment.CENTER).setBackgroundColor(bgColor));

                alternate = !alternate;
            }

            document.add(table);

            // Footer
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Generated by Smart Finance Tracker")
                    .setFontSize(8)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.GRAY));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating PDF report: {}", e.getMessage());
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }
}
