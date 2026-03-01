package com.stocks.stock_news.service;

import com.stocks.stock_news.dto.ai.AiStockReport;
import com.stocks.stock_news.dto.ai.ArticleAnalysis;
import com.stocks.stock_news.entity.Article;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PdfService {

    private static final PDRectangle PAGE_SIZE = PDRectangle.LETTER;
    private static final float PAGE_WIDTH = PAGE_SIZE.getWidth();
    private static final float PAGE_HEIGHT = PAGE_SIZE.getHeight();
    private static final float MARGIN_LEFT = 52f;
    private static final float MARGIN_RIGHT = 52f;
    private static final float MARGIN_TOP = 56f;
    private static final float MARGIN_BOTTOM = 52f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT;

    private static final float TITLE_SIZE = 18f;
    private static final float SUBTITLE_SIZE = 11f;
    private static final float SECTION_SIZE = 13f;
    private static final float BODY_SIZE = 11f;
    private static final float SMALL_SIZE = 9f;
    private static final float LINE_PADDING = 4f;

    private static final PDType1Font FONT_TITLE = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDType1Font FONT_SECTION = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDType1Font FONT_BODY = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font FONT_BODY_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public File createDailyReportPdf(LocalDate reportDate,
                                     List<AiStockReport> reports,
                                     Map<String, List<Article>> sourceArticlesBySymbol) {
        try {
            Path reportsDir = Path.of("reports");
            Files.createDirectories(reportsDir);

            Path outputPath = reportsDir.resolve("stock-news-report-" + reportDate + ".pdf");

            try (PDDocument document = new PDDocument()) {
                RenderCursor cursor = new RenderCursor(document);
                List<AiStockReport> safeReports = reports == null ? List.of() : reports.stream()
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparing(r -> normalize(r.getCompany())))
                        .toList();

                drawCoverPage(cursor, reportDate, safeReports);

                if (safeReports.isEmpty()) {
                    drawSectionHeading(cursor, "No Reports Generated");
                    drawParagraph(cursor,
                            "No analyzable company reports were available for this run window.",
                            FONT_BODY,
                            BODY_SIZE,
                            0f,
                            12f);
                } else {
                    for (AiStockReport report : safeReports) {
                        List<Article> sourceArticles = findSourceArticles(report, sourceArticlesBySymbol);
                        drawCompanyPage(cursor, report, sourceArticles);
                    }
                }

                cursor.finish();
                document.save(outputPath.toFile());
            }

            return outputPath.toFile();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate PDF report", e);
        }
    }

    private void drawCoverPage(RenderCursor cursor, LocalDate reportDate, List<AiStockReport> reports) throws IOException {
        cursor.newPage();
        drawCenteredLine(cursor, "Daily Portfolio Stock News Report", FONT_TITLE, TITLE_SIZE);
        drawSpacer(cursor, 8f);
        drawCenteredLine(cursor, "Date: " + reportDate, FONT_BODY, SUBTITLE_SIZE);
        drawCenteredLine(cursor, "Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                FONT_BODY, SUBTITLE_SIZE);
        drawSpacer(cursor, 18f);
        drawHorizontalRule(cursor);
        drawSpacer(cursor, 10f);
        drawSectionHeading(cursor, "Summary");
        drawParagraph(cursor, "Total Companies Covered: " + reports.size(), FONT_BODY, BODY_SIZE, 0f, 6f);
        drawParagraph(cursor, "This report consolidates AI analysis for each portfolio company using the latest fetched news.",
                FONT_BODY, BODY_SIZE, 0f, 10f);
        drawSectionHeading(cursor, "Companies");
        if (reports.isEmpty()) {
            drawParagraph(cursor, "- None", FONT_BODY, BODY_SIZE, 8f, 6f);
        } else {
            for (AiStockReport report : reports) {
                String company = normalize(report.getCompany());
                String industry = normalize(report.getIndustry());
                drawParagraph(cursor, "- " + company + " (" + industry + ")", FONT_BODY, BODY_SIZE, 8f, 4f);
            }
        }
    }

    private void drawCompanyPage(RenderCursor cursor, AiStockReport report, List<Article> sourceArticles) throws IOException {
        cursor.newPage();

        String company = normalize(report.getCompany());
        String industry = normalize(report.getIndustry());
        String confidence = normalize(report.getConfidenceLevel());

        drawTextLine(cursor, "Company Report: " + company, FONT_TITLE, 16f, 0f);
        drawTextLine(cursor, "Industry: " + industry + "    Confidence: " + confidence, FONT_BODY, BODY_SIZE, 0f);
        drawSpacer(cursor, 4f);
        drawHorizontalRule(cursor);
        drawSpacer(cursor, 8f);

        drawSectionHeading(cursor, "Overall Sentiment");
        drawParagraph(cursor, normalize(report.getOverallSentimentAssessment()), FONT_BODY, BODY_SIZE, 0f, 10f);

        drawSectionHeading(cursor, "Investment Outlook");
        drawParagraph(cursor, normalize(report.getInvestmentOutlook()), FONT_BODY, BODY_SIZE, 0f, 10f);

        drawSectionHeading(cursor, "Key Positive Signals");
        drawBulletList(cursor, report.getKeyPositiveSignals(), 10f);

        drawSectionHeading(cursor, "Key Risks");
        drawBulletList(cursor, report.getKeyRisks(), 10f);

        drawSectionHeading(cursor, "Source Articles");
        drawSourceArticles(cursor, sourceArticles);

        drawSectionHeading(cursor, "Article-Level Analysis");
        List<ArticleAnalysis> analyses = report.getArticleAnalysis();
        if (analyses == null || analyses.isEmpty()) {
            drawParagraph(cursor, "- No article-level analysis returned.", FONT_BODY, BODY_SIZE, 8f, 6f);
            return;
        }

        int articleIndex = 1;
        for (ArticleAnalysis analysis : analyses) {
            if (analysis == null) {
                continue;
            }

            drawTextLine(cursor, "Article " + articleIndex++ + ": " + normalize(analysis.getTitle()),
                    FONT_BODY_BOLD, 12f, 0f);
            drawParagraph(cursor, "Summary: " + normalize(analysis.getSummary()), FONT_BODY, BODY_SIZE, 10f, 4f);
            drawParagraph(cursor, "Sentiment: " + normalize(analysis.getSentimentInterpretation()),
                    FONT_BODY, BODY_SIZE, 10f, 4f);
            drawTextLine(cursor, "Risk Flags:", FONT_BODY_BOLD, BODY_SIZE, 10f);
            drawBulletList(cursor, analysis.getRiskFlags(), 8f, 18f);
        }
    }

    private List<Article> findSourceArticles(AiStockReport report, Map<String, List<Article>> sourceArticlesBySymbol) {
        if (report == null || sourceArticlesBySymbol == null || sourceArticlesBySymbol.isEmpty()) {
            return List.of();
        }

        String company = normalize(report.getCompany());
        if (sourceArticlesBySymbol.containsKey(company)) {
            return sourceArticlesBySymbol.get(company);
        }

        String upper = company.toUpperCase();
        if (sourceArticlesBySymbol.containsKey(upper)) {
            return sourceArticlesBySymbol.get(upper);
        }

        return List.of();
    }

    private void drawSourceArticles(RenderCursor cursor, List<Article> sourceArticles) throws IOException {
        if (sourceArticles == null || sourceArticles.isEmpty()) {
            drawParagraph(cursor, "- No source links available for this company in the current run window.",
                    FONT_BODY, BODY_SIZE, 10f, 10f);
            return;
        }

        int index = 1;
        for (Article article : sourceArticles) {
            if (article == null) {
                continue;
            }

            drawParagraph(cursor, index++ + ". " + normalize(article.getTitle()), FONT_BODY_BOLD, BODY_SIZE, 10f, 1f);
            drawParagraph(cursor, "Published: " + normalize(article.getPublishedAt()), FONT_BODY, BODY_SIZE, 18f, 1f);
            drawParagraph(cursor, "URL: " + normalize(article.getUrl()), FONT_BODY, BODY_SIZE, 18f, 5f);
        }
        drawSpacer(cursor, 5f);
    }

    private void drawSectionHeading(RenderCursor cursor, String text) throws IOException {
        drawTextLine(cursor, text, FONT_SECTION, SECTION_SIZE, 0f);
        drawSpacer(cursor, 2f);
    }

    private void drawBulletList(RenderCursor cursor, List<String> items, float afterSpace) throws IOException {
        drawBulletList(cursor, items, afterSpace, afterSpace);
    }

    private void drawBulletList(RenderCursor cursor, List<String> items, float itemIndent, float afterSpace) throws IOException {
        if (items == null || items.isEmpty()) {
            drawParagraph(cursor, "- None", FONT_BODY, BODY_SIZE, itemIndent, afterSpace);
            return;
        }

        for (String item : items) {
            drawParagraph(cursor, "- " + normalize(item), FONT_BODY, BODY_SIZE, itemIndent, 3f);
        }
        drawSpacer(cursor, Math.max(0f, afterSpace - 3f));
    }

    private void drawParagraph(RenderCursor cursor, String text, PDType1Font font, float fontSize,
                               float indent, float afterSpace) throws IOException {
        List<String> lines = wrapText(normalize(text), font, fontSize, CONTENT_WIDTH - indent);
        for (String line : lines) {
            drawTextLine(cursor, line, font, fontSize, indent);
        }
        drawSpacer(cursor, afterSpace);
    }

    private void drawTextLine(RenderCursor cursor, String text, PDType1Font font, float fontSize, float indent) throws IOException {
        float lineHeight = fontSize + LINE_PADDING;
        cursor.ensureSpace(lineHeight);

        cursor.stream.beginText();
        cursor.stream.setFont(font, fontSize);
        cursor.stream.newLineAtOffset(MARGIN_LEFT + indent, cursor.y);
        cursor.stream.showText(safeAscii(text));
        cursor.stream.endText();

        cursor.y -= lineHeight;
    }

    private void drawCenteredLine(RenderCursor cursor, String text, PDType1Font font, float fontSize) throws IOException {
        float lineHeight = fontSize + LINE_PADDING;
        cursor.ensureSpace(lineHeight);
        String safe = safeAscii(text);
        float textWidth = textWidth(safe, font, fontSize);
        float x = MARGIN_LEFT + Math.max(0f, (CONTENT_WIDTH - textWidth) / 2f);

        cursor.stream.beginText();
        cursor.stream.setFont(font, fontSize);
        cursor.stream.newLineAtOffset(x, cursor.y);
        cursor.stream.showText(safe);
        cursor.stream.endText();

        cursor.y -= lineHeight;
    }

    private void drawHorizontalRule(RenderCursor cursor) throws IOException {
        cursor.ensureSpace(8f);
        cursor.stream.setLineWidth(0.8f);
        cursor.stream.moveTo(MARGIN_LEFT, cursor.y);
        cursor.stream.lineTo(PAGE_WIDTH - MARGIN_RIGHT, cursor.y);
        cursor.stream.stroke();
        cursor.y -= 8f;
    }

    private void drawSpacer(RenderCursor cursor, float height) throws IOException {
        if (height <= 0f) {
            return;
        }
        cursor.ensureSpace(height);
        cursor.y -= height;
    }

    private List<String> wrapText(String text, PDType1Font font, float fontSize, float maxWidth) throws IOException {
        String normalized = normalize(text);
        if (normalized.isBlank()) {
            return List.of("N/A");
        }

        List<String> lines = new java.util.ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        for (String word : normalized.split("\\s+")) {
            String candidate = currentLine.isEmpty() ? word : currentLine + " " + word;
            if (textWidth(candidate, font, fontSize) <= maxWidth) {
                currentLine.setLength(0);
                currentLine.append(candidate);
                continue;
            }

            if (!currentLine.isEmpty()) {
                lines.add(currentLine.toString());
                currentLine.setLength(0);
            }

            if (textWidth(word, font, fontSize) <= maxWidth) {
                currentLine.append(word);
            } else {
                lines.addAll(splitLongWord(word, font, fontSize, maxWidth));
            }
        }

        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }

        return lines.isEmpty() ? List.of("N/A") : lines;
    }

    private List<String> splitLongWord(String word, PDType1Font font, float fontSize, float maxWidth) throws IOException {
        List<String> chunks = new java.util.ArrayList<>();
        StringBuilder part = new StringBuilder();

        for (char c : word.toCharArray()) {
            String candidate = part.toString() + c;
            if (textWidth(candidate, font, fontSize) <= maxWidth) {
                part.append(c);
                continue;
            }

            if (!part.isEmpty()) {
                chunks.add(part.toString());
                part.setLength(0);
            }
            part.append(c);
        }

        if (!part.isEmpty()) {
            chunks.add(part.toString());
        }
        return chunks;
    }

    private float textWidth(String text, PDType1Font font, float fontSize) throws IOException {
        return font.getStringWidth(safeAscii(text)) / 1000f * fontSize;
    }

    private String normalize(String value) {
        String ascii = safeAscii(Objects.toString(value, ""));
        String compact = ascii.replaceAll("\\s+", " ").trim();
        return compact.isEmpty() ? "N/A" : compact;
    }

    private String safeAscii(String line) {
        String value = Objects.toString(line, "");
        return value.replaceAll("[^\\x20-\\x7E]", " ");
    }

    private static final class RenderCursor {
        private final PDDocument document;
        private PDPage page;
        private PDPageContentStream stream;
        private float y;
        private int pageNumber;

        private RenderCursor(PDDocument document) {
            this.document = document;
        }

        private void newPage() throws IOException {
            closeCurrentPage();
            this.page = new PDPage(PAGE_SIZE);
            this.document.addPage(page);
            this.stream = new PDPageContentStream(document, page);
            this.y = PAGE_HEIGHT - MARGIN_TOP;
            this.pageNumber++;
        }

        private void ensureSpace(float requiredHeight) throws IOException {
            if (stream == null) {
                newPage();
                return;
            }

            if (y - requiredHeight < MARGIN_BOTTOM) {
                newPage();
            }
        }

        private void finish() throws IOException {
            closeCurrentPage();
        }

        private void closeCurrentPage() throws IOException {
            if (stream == null) {
                return;
            }

            String footer = "Page " + pageNumber;
            float footerY = MARGIN_BOTTOM - 24f;
            float footerWidth = FONT_BODY.getStringWidth(footer) / 1000f * SMALL_SIZE;
            float footerX = MARGIN_LEFT + (CONTENT_WIDTH - footerWidth) / 2f;

            stream.beginText();
            stream.setFont(FONT_BODY, SMALL_SIZE);
            stream.newLineAtOffset(footerX, footerY);
            stream.showText(footer);
            stream.endText();

            stream.close();
            stream = null;
        }
    }
}
