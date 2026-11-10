package io.github.lightweighteditor;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;

import java.lang.Exception;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.sax.ToXMLContentHandler;

import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.StyledDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.rtf.RTFEditorKit;


/***
 * FileIO class is soley responsible for file input and output.
 * Has methods to read files and output data as a String or output Strings to files.
 * Does not deal with any UI based interactions.
 */
public class FileIO {

    public FileIO(){}


    /***
     * Base method. Returns a plain text String if source code or plain txt file is opened.
     * Returns String with HTML formatting if odt or rtf file is opened.
     * @param file
     * @return
     * @throws Exception
     */

    public String getTextFromFile(File file) throws Exception {
        String text = null;
        String fileName = file.getName().toLowerCase();

        if (fileName.endsWith(".odt")){
            text = odtToHTML(file);

        }

        else if (fileName.endsWith(".rtf")) {
            text = rtfToHTML(file);

        } else {
            text = openTextOrSourceCode(file);
        }

        return text;
    }

    /**
     * Reads plain text or source code files (unformatted text).
     * Returns a String.
     */
    public String openTextOrSourceCode(File file) throws IOException {

        StringBuilder content = new StringBuilder();
        String line;

        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)){
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");}
        }
        return content.toString();
    }



    /**
     * Reads ODT file and converts to an HTML string to be used by Web view to display file.
     * Will display correct formating including headings, spacing, bold/italic/underline.
     * Will not be able to properly format images, tables, font colours however (either have to run LibreOffice
     * headless, or used paid library (such as GroupDocs).
     * @param file
     * @return
     * @throws Exception
     */
    public String odtToHTML(File file) throws Exception{
        try (InputStream in = Files.newInputStream(file.toPath())){
            AutoDetectParser parser = new AutoDetectParser();
            Metadata metaData = new Metadata();

            ToXMLContentHandler body = new ToXMLContentHandler();
            ParseContext parseContext = new ParseContext();
            TesseractOCRConfig ocr = new TesseractOCRConfig();
            ocr.setSkipOcr(true); //ignore images/only extract text
            parseContext.set(TesseractOCRConfig.class, ocr);

            parser.parse(in, body, metaData, parseContext);
            StringBuilder sb = new StringBuilder();
            sb.append("<!doctype html><html><head><meta charset='utf-8'></head><body>"); //format as html
            sb.append(body.toString());
            sb.append("</body></html>");

            return sb.toString(); // return html string

        }
    }

    /**
     * Reads RTF file and converts to an HTML string to be used by Web view to display file.
     * Will display correct formating including headings, spacing, bold/italic/underline.
     * Will not be able to properly format images, tables, font colours however (either have to run LibreOffice
     * headless, or used paid library (such as GroupDocs).
     * @param file
     * @return
     * @throws Exception
     */
    public String rtfToHTML(File file) throws Exception{
        StyledDocument styledDocument = new DefaultStyledDocument();
        try (InputStream in = Files.newInputStream(file.toPath())){
            new RTFEditorKit().read(in, styledDocument, 0);

        }
        StringWriter stringWriter = new StringWriter();
        new HTMLEditorKit().write(stringWriter, styledDocument, 0, styledDocument.getLength());
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset='utf-8'></head><body>"); //format as html
        html.append(stringWriter.toString());
        html.append("</body></html>");
        return html.toString(); // return html string
    }


    /***
     * Saves text or sorce code files.
     * @param file
     * @param text
     * @throws IOException
     */

    public void saveToFile(File file, String text) throws IOException {

        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write(text);
        }
    }


    /***
     * Exports A File to PDF Format and saves.
     * @param file
     * @param text
     * @throws IOException
     * @throws DocumentException
     */


    public void saveToPDF(File file, String text) throws IOException, DocumentException {

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();
        document.add(new Paragraph(text));
        document.close();


    }

}






