package com.techlabs.apdcl.Utils.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.Background;
import com.itextpdf.layout.properties.Property;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.techlabs.apdcl.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Common layout for the analysis report PDFs: header band, info block, styled data table and a
 * "Page x of y" footer. The Document must be created with immediateFlush = false so the footer
 * can be written on every page after the table is laid out.
 */
public final class ReportPdfTemplate {

    private static final DeviceRgb NAVY = new DeviceRgb(0x18, 0x38, 0x83);
    private static final DeviceRgb TEXT = new DeviceRgb(0x22, 0x2B, 0x3A);
    private static final DeviceRgb MUTED = new DeviceRgb(0x6B, 0x76, 0x87);
    private static final DeviceRgb RULE = new DeviceRgb(0xD9, 0xDE, 0xE7);
    private static final DeviceRgb ZEBRA = new DeviceRgb(0xF5, 0xF7, 0xFB);
    private static final DeviceRgb INFO_BG = new DeviceRgb(0xEF, 0xF3, 0xFA);

    private ReportPdfTemplate() {
    }

    public static void write(Context context, Document document, String title, String[][] info, Table dataTable) throws IOException {
        PdfDocument pdf = document.getPdfDocument();
        // Fonts were sized for A4 landscape; the A0 reports scale up so the text stays readable
        float s = Math.max(1f, pdf.getDefaultPageSize().getWidth() / 842f);
        PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        document.setMargins(32 * s, 28 * s, 44 * s, 28 * s);

        // Header: logo, caption and report title over a navy rule
        Table header = new Table(UnitValue.createPercentArray(new float[]{12, 88})).useAllAvailableWidth();
        Image logo = logo(context);
        if (logo != null) {
            logo.setWidth(54 * s);
            header.addCell(new Cell().add(logo).setBorder(Border.NO_BORDER).setPadding(0).setVerticalAlignment(VerticalAlignment.MIDDLE));
        } else {
            header.addCell(new Cell().setBorder(Border.NO_BORDER));
        }
        header.addCell(new Cell().setBorder(Border.NO_BORDER).setPaddingLeft(8 * s).setVerticalAlignment(VerticalAlignment.MIDDLE)
                .add(new Paragraph("NETWORK ANALYSIS REPORT").setFont(bold).setFontSize(7.5f * s).setFontColor(MUTED).setCharacterSpacing(0.8f * s).setMargin(0))
                .add(new Paragraph(title).setFont(bold).setFontSize(17 * s).setFontColor(NAVY).setMargin(0)));
        header.setBorderBottom(new SolidBorder(NAVY, 2 * s)).setPaddingBottom(6 * s).setMarginBottom(10 * s);
        document.add(header);

        // Info block: label / value pairs, two per row
        if (info != null && info.length > 0) {
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{14, 36, 14, 36})).useAllAvailableWidth()
                    .setBackgroundColor(INFO_BG).setMarginBottom(10 * s);
            for (String[] row : info) {
                infoTable.addCell(new Cell().setBorder(Border.NO_BORDER).setPadding(4 * s).setPaddingLeft(8 * s)
                        .add(new Paragraph(row[0].toUpperCase(Locale.getDefault())).setFont(bold).setFontSize(7 * s).setFontColor(MUTED).setCharacterSpacing(0.4f * s)));
                infoTable.addCell(new Cell().setBorder(Border.NO_BORDER).setPadding(4 * s)
                        .add(new Paragraph(row[1] == null ? "-" : row[1]).setFont(bold).setFontSize(8.5f * s).setFontColor(TEXT)));
            }
            if (info.length % 2 == 1) {
                infoTable.addCell(new Cell(1, 2).setBorder(Border.NO_BORDER));
            }
            document.add(infoTable);
        }

        styleTable(dataTable, regular, bold, s);
        document.add(dataTable);

        // Footer on every page: rule, title + generated time on the left, page number on the right
        String generated = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        int pages = pdf.getNumberOfPages();
        for (int i = 1; i <= pages; i++) {
            Rectangle page = pdf.getPage(i).getPageSize();
            float left = page.getLeft() + document.getLeftMargin();
            float right = page.getRight() - document.getRightMargin();
            float y = page.getBottom() + 30 * s;
            PdfCanvas canvas = new PdfCanvas(pdf.getPage(i));
            canvas.setStrokeColor(RULE).setLineWidth(0.6f * s).moveTo(left, y).lineTo(right, y).stroke();
            canvas.release();
            document.showTextAligned(new Paragraph(title + "   |   Generated " + generated).setFont(regular).setFontSize(7 * s).setFontColor(MUTED),
                    left, y - 5 * s, i, TextAlignment.LEFT, VerticalAlignment.TOP, 0);
            document.showTextAligned(new Paragraph("Page " + i + " of " + pages).setFont(bold).setFontSize(7 * s).setFontColor(NAVY),
                    right, y - 5 * s, i, TextAlignment.RIGHT, VerticalAlignment.TOP, 0);
        }
    }

    private static void styleTable(Table table, PdfFont regular, PdfFont bold, float s) {
        // The old code chained setBackgroundColor/setFontColor/setFontSize onto addHeaderCell, which styled the whole table
        table.deleteOwnProperty(Property.BACKGROUND);
        table.deleteOwnProperty(Property.FONT_COLOR);
        table.deleteOwnProperty(Property.FONT_SIZE);
        table.deleteOwnProperty(Property.PADDING_LEFT);
        table.useAllAvailableWidth();
        table.setFont(regular).setFontSize(7.5f * s).setFontColor(TEXT);

        Table head = table.getHeader();
        if (head != null) {
            for (int r = 0; r < head.getNumberOfRows(); r++) {
                for (int c = 0; c < head.getNumberOfColumns(); c++) {
                    Cell cell = head.getCell(r, c);
                    if (cell == null) continue;
                    cell.setBackgroundColor(NAVY).setFontColor(ColorConstants.WHITE).setFont(bold).setFontSize(7.5f * s)
                            .setBorder(new SolidBorder(NAVY, 0.5f * s)).setPadding(4 * s).setVerticalAlignment(VerticalAlignment.MIDDLE);
                }
            }
        }

        for (int r = 0; r < table.getNumberOfRows(); r++) {
            for (int c = 0; c < table.getNumberOfColumns(); c++) {
                Cell cell = table.getCell(r, c);
                if (cell == null) continue;
                Background background = cell.getOwnProperty(Property.BACKGROUND);
                Color color = background != null ? background.getColor() : null;
                // Keep the highlight colours sent by the server; plain cells get zebra rows
                if (color == null || ColorConstants.WHITE.equals(color)) {
                    cell.setBackgroundColor(r % 2 == 1 ? ZEBRA : ColorConstants.WHITE);
                } else if (ColorConstants.RED.equals(color)) {
                    cell.setFontColor(ColorConstants.WHITE); // black text was hard to read on red highlight cells
                }
                cell.setBorder(new SolidBorder(RULE, 0.5f * s)).setPadding(3.5f * s).setVerticalAlignment(VerticalAlignment.MIDDLE);
            }
        }
    }

    private static Image logo(Context context) {
        try {
            Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ttpl_logo);
            if (!(drawable instanceof BitmapDrawable)) return null;
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            return new Image(ImageDataFactory.create(stream.toByteArray()));
        } catch (Exception e) {
            return null;
        }
    }
}
