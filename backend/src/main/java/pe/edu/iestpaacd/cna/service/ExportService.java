package pe.edu.iestpaacd.cna.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import pe.edu.iestpaacd.cna.dto.InscripcionDto;

@Service
public class ExportService {

    private static final String[] COLUMNAS =
            {"Fecha", "DNI", "Apellidos", "Nombres", "Programa", "Colegio", "Celular", "Convocatoria", "Estado"};
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("America/Lima"));

    public byte[] excel(List<InscripcionDto> datos) throws IOException {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Postulantes");
            escribir(hoja.createRow(0), COLUMNAS);
            int n = 1;
            for (InscripcionDto d : datos) escribir(hoja.createRow(n++), fila(d));
            for (int c = 0; c < COLUMNAS.length; c++) hoja.setColumnWidth(c, 22 * 256);
            libro.write(out);
            return out.toByteArray();
        }
    }

    public byte[] pdf(List<InscripcionDto> datos) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 24, 24, 30, 30);
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Postulantes al Centro de Nivelación Académica",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
        doc.add(new Paragraph(" "));
        PdfPTable tabla = new PdfPTable(COLUMNAS.length);
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 8);
        for (String c : COLUMNAS) tabla.addCell(new Phrase(c, negrita));
        for (InscripcionDto d : datos) {
            for (String v : fila(d)) tabla.addCell(new Phrase(v, normal));
        }
        doc.add(tabla);
        doc.close();
        return out.toByteArray();
    }

    private String[] fila(InscripcionDto d) {
        return new String[] {FECHA.format(d.fecha()), d.dni(), d.apellidos(), d.nombres(), d.programa(),
                d.colegio(), d.celular(), d.convocatoria(), d.estado()};
    }

    /** setCellValue guarda texto plano, asi que un valor que empiece con "=" no se ejecuta como formula. */
    private void escribir(Row fila, String[] valores) {
        for (int i = 0; i < valores.length; i++) fila.createCell(i).setCellValue(valores[i]);
    }
}
