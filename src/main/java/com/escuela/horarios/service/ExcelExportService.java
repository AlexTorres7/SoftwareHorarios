package com.escuela.horarios.service;

import com.escuela.horarios.model.MaestroMateria;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Genera un archivo Excel con la relación maestro-materia-disponibilidad.
 * Columnas: Maestro | Licenciatura | Materia | Horas por contrato | Horas asignadas | Disponibilidad horario
 */
public class ExcelExportService {

    private static final DateTimeFormatter HORA_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public void exportarMaestroMaterias(Path ruta) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Horarios");

        // Encabezados
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Maestro", "Licenciatura", "Materia", "Horas por contrato", "Horas asignadas", "Disponibilidad horario"};
        CellStyle headerStyle = crearStyleEncabezado(workbook);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Datos: cada fila = una relación maestro-materia
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<MaestroMateria> relaciones = em.createQuery(
                    "SELECT mm FROM MaestroMateria mm ORDER BY mm.maestro.nombre, mm.materia.nombre",
                    MaestroMateria.class)
                    .getResultList();

            int rowNum = 1;
            for (MaestroMateria mm : relaciones) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(mm.getMaestro().getNombre());
                row.createCell(1).setCellValue(mm.getMateria().getLicenciatura().getNombre());
                row.createCell(2).setCellValue(mm.getMateria().getNombre());
                row.createCell(3).setCellValue(mm.getMaestro().getHorasContrato());
                row.createCell(4).setCellValue(mm.getMaestro().getHorasAsignadas());
                row.createCell(5).setCellValue(formatearDisponibilidad(mm.getMaestro()));
            }
        } finally {
            em.close();
        }

        // Ajustar ancho de columnas
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Escribir archivo
        try (FileOutputStream fos = new FileOutputStream(ruta.toFile())) {
            workbook.write(fos);
        }
        workbook.close();
    }

    private String formatearDisponibilidad(com.escuela.horarios.model.Maestro maestro) {
        if (maestro.getDisponibilidad().isEmpty()) {
            return "(sin definir)";
        }
        return maestro.getDisponibilidad().stream()
                .map(slot -> traducirDia(slot.getDia()) + " "
                        + slot.getHoraInicio().format(HORA_FORMAT) + "-"
                        + slot.getHoraFin().format(HORA_FORMAT))
                .collect(Collectors.joining("; "));
    }

    private String traducirDia(DayOfWeek dia) {
        switch (dia) {
            case MONDAY: return "Lunes";
            case TUESDAY: return "Martes";
            case WEDNESDAY: return "Miércoles";
            case THURSDAY: return "Jueves";
            case FRIDAY: return "Viernes";
            case SATURDAY: return "Sábado";
            case SUNDAY: return "Domingo";
            default: return dia.toString();
        }
    }

    private CellStyle crearStyleEncabezado(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
}
