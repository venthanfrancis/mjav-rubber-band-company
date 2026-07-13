package com.mjav.rubberband.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mjav.rubberband.dto.InvoiceLineItemResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final Color BRAND_GREEN = new Color(19, 61, 50);
    private static final Color BRAND_RED = new Color(224, 24, 38);
    private static final Color LIGHT_BORDER = new Color(217, 226, 222);

    public byte[] generateInvoicePdf(InvoiceResponseDto invoice) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 42, 42);
            PdfWriter.getInstance(document, outputStream);

            document.open();
            addHeader(document, invoice);
            addInvoiceDetails(document, invoice);
            addLineItems(document, invoice);
            addFooter(document);
            document.close();

            return outputStream.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Unable to generate invoice PDF", exception);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Unable to write invoice PDF", exception);
        }
    }

    private void addHeader(Document document, InvoiceResponseDto invoice) throws DocumentException {
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[] { 1.2f, 1f });

        PdfPCell companyCell = borderlessCell();
        Paragraph brand = new Paragraph("MJAV Rubber Bands", new Font(Font.HELVETICA, 20, Font.BOLD, BRAND_GREEN));
        companyCell.addElement(brand);
        companyCell.addElement(new Paragraph(
                "Wholesale rubber band supply for distributors, packaging businesses, and industrial buyers.",
                new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY)));

        PdfPCell invoiceCell = borderlessCell();
        invoiceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph title = new Paragraph("INVOICE", new Font(Font.HELVETICA, 22, Font.BOLD, BRAND_RED));
        title.setAlignment(Element.ALIGN_RIGHT);
        Paragraph number = new Paragraph(invoice.getInvoiceNumber(), new Font(Font.HELVETICA, 11, Font.BOLD));
        number.setAlignment(Element.ALIGN_RIGHT);
        invoiceCell.addElement(title);
        invoiceCell.addElement(number);

        headerTable.addCell(companyCell);
        headerTable.addCell(invoiceCell);
        document.add(headerTable);
        addSpacer(document, 18);
    }

    private void addInvoiceDetails(Document document, InvoiceResponseDto invoice) throws DocumentException {
        PdfPTable detailsTable = new PdfPTable(4);
        detailsTable.setWidthPercentage(100);
        detailsTable.setWidths(new float[] { 1f, 1f, 1f, 1f });

        detailsTable.addCell(detailCell("Customer ID", invoice.getCustomerId().toString()));
        detailsTable.addCell(detailCell("Order ID", invoice.getOrderId().toString()));
        detailsTable.addCell(detailCell("Invoice Date", invoice.getInvoiceDate().format(DATE_FORMATTER)));
        detailsTable.addCell(detailCell("Due Date", invoice.getDueDate().format(DATE_FORMATTER)));

        document.add(detailsTable);
        addSpacer(document, 18);
    }

    private void addLineItems(Document document, InvoiceResponseDto invoice) throws DocumentException {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 2.1f, 1f, 1f, 1.1f, 1.1f });

        addTableHeader(table, "Product");
        addTableHeader(table, "Color / Size");
        addTableHeader(table, "Quantity");
        addTableHeader(table, "Unit Price");
        addTableHeader(table, "Line Total");

        for (InvoiceLineItemResponseDto item : invoice.getLineItems()) {
            table.addCell(bodyCell(item.getProductName()));
            table.addCell(bodyCell(item.getColor() + " / " + item.getSize()));
            table.addCell(bodyCell(item.getQuantity()));
            table.addCell(bodyCell(formatMoney(item.getUnitPrice(), invoice.getCurrency())));
            table.addCell(bodyCell(formatMoney(item.getLineTotal(), invoice.getCurrency())));
        }

        document.add(table);
        addSpacer(document, 16);

        Paragraph total = new Paragraph(
                "Total: " + formatMoney(invoice.getTotalAmount(), invoice.getCurrency()),
                new Font(Font.HELVETICA, 14, Font.BOLD, BRAND_GREEN));
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        if (invoice.getNotes() != null && !invoice.getNotes().isBlank()) {
            addSpacer(document, 12);
            Paragraph notesHeading = new Paragraph("Notes", new Font(Font.HELVETICA, 11, Font.BOLD, BRAND_GREEN));
            Paragraph notes = new Paragraph(invoice.getNotes(), new Font(Font.HELVETICA, 10, Font.NORMAL));
            document.add(notesHeading);
            document.add(notes);
        }
    }

    private void addFooter(Document document) throws DocumentException {
        addSpacer(document, 22);
        Paragraph footer = new Paragraph(
                "Thank you for choosing MJAV. Please contact the MJAV team for payment or delivery questions.",
                new Font(Font.HELVETICA, 9, Font.NORMAL, Color.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    private PdfPCell detailCell(String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(10);
        cell.setBorderColor(LIGHT_BORDER);
        cell.addElement(new Paragraph(label, new Font(Font.HELVETICA, 8, Font.BOLD, Color.GRAY)));
        cell.addElement(new Paragraph(value, new Font(Font.HELVETICA, 10, Font.BOLD, BRAND_GREEN)));
        return cell;
    }

    private void addTableHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
        cell.setBackgroundColor(BRAND_GREEN);
        cell.setPadding(8);
        cell.setBorderColor(BRAND_GREEN);
        table.addCell(cell);
    }

    private PdfPCell bodyCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 9, Font.NORMAL)));
        cell.setPadding(8);
        cell.setBorderColor(LIGHT_BORDER);
        return cell;
    }

    private PdfPCell borderlessCell() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.NO_BORDER);
        return cell;
    }

    private void addSpacer(Document document, int height) throws DocumentException {
        Paragraph spacer = new Paragraph(" ");
        spacer.setSpacingAfter(height);
        document.add(spacer);
    }

    private String formatMoney(BigDecimal amount, String currency) {
        return currency + " " + amount.toPlainString();
    }
}
