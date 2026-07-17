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
import com.mjav.rubberband.dto.ProductResponseDto;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ProductCataloguePdfService {

    private static final Color BRAND_GREEN = new Color(19, 61, 50);
    private static final Color BRAND_RED = new Color(224, 24, 38);
    private static final Color LIGHT_BORDER = new Color(217, 226, 222);

    public byte[] generateCataloguePdf(List<ProductResponseDto> products) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 42, 42);
            PdfWriter.getInstance(document, outputStream);

            document.open();
            addHeader(document);
            addIntro(document);
            addProducts(document, products);
            addFooter(document);
            document.close();

            return outputStream.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Unable to generate product catalogue PDF", exception);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Unable to write product catalogue PDF", exception);
        }
    }

    private void addHeader(Document document) throws DocumentException {
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[] { 1.3f, 1f });

        PdfPCell brandCell = borderlessCell();
        brandCell.addElement(new Paragraph(
                "MJAV Rubber Band Manufacture",
                new Font(Font.HELVETICA, 20, Font.BOLD, BRAND_GREEN)));
        brandCell.addElement(new Paragraph(
                "Wholesale rubber band catalogue for distributors, packaging businesses, and industrial buyers.",
                new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY)));

        PdfPCell titleCell = borderlessCell();
        Paragraph title = new Paragraph("PRODUCT CATALOGUE", new Font(Font.HELVETICA, 18, Font.BOLD, BRAND_RED));
        title.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(title);

        headerTable.addCell(brandCell);
        headerTable.addCell(titleCell);
        document.add(headerTable);
        addSpacer(document, 18);
    }

    private void addIntro(Document document) throws DocumentException {
        Paragraph intro = new Paragraph(
                "Products listed below are intended for wholesale and bulk quantity enquiries. "
                        + "Please contact MJAV for current availability, custom sizes, pricing, and delivery timelines.",
                new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY));
        intro.setSpacingAfter(16);
        document.add(intro);
    }

    private void addProducts(Document document, List<ProductResponseDto> products) throws DocumentException {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 1.5f, 2.2f, 1.4f, 1.4f, 1.6f });

        addTableHeader(table, "Product");
        addTableHeader(table, "Description");
        addTableHeader(table, "Colors");
        addTableHeader(table, "Sizes");
        addTableHeader(table, "Best For");

        for (ProductResponseDto product : products) {
            table.addCell(bodyCell(product.getProductName()));
            table.addCell(bodyCell(product.getDescription()));
            table.addCell(bodyCell(product.getAvailableColors()));
            table.addCell(bodyCell(product.getAvailableSizes()));
            table.addCell(bodyCell(product.getBestFor()));
        }

        document.add(table);
    }

    private void addFooter(Document document) throws DocumentException {
        addSpacer(document, 20);
        Paragraph footer = new Paragraph(
                "MJAV Rubber Band Manufacture - reliable large-volume rubber band supply.",
                new Font(Font.HELVETICA, 9, Font.NORMAL, Color.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    private void addTableHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE)));
        cell.setBackgroundColor(BRAND_GREEN);
        cell.setPadding(8);
        cell.setBorderColor(BRAND_GREEN);
        table.addCell(cell);
    }

    private PdfPCell bodyCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(valueOrDash(text), new Font(Font.HELVETICA, 8, Font.NORMAL)));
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

    private String valueOrDash(String value) {
        if (value == null || value.isBlank()) {
            return "-";
        }

        return value;
    }
}
