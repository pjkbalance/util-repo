package com.balance.util;

import com.balance.annotation.ExcelData;
import com.balance.annotation.ExcelSheet;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class ExcelUtils {
    private static final Logger log = LoggerFactory.getLogger(ExcelUtils.class);
    private static final Map<String, CellStyle> dateCellStyleCache = new HashMap<>();
    private static final Map<String, CellStyle> numberCellStyleCache = new HashMap<>();

    public static <T> void exportExcel(Collection<T> data, Class<T> clazz, String filePath) {
        exportExcel(data, clazz, filePath, ZoneId.systemDefault());
    }

    public static <T> void exportExcel(Collection<T> data, Class<T> clazz, String filePath, ZoneId zoneId) {
        if (!clazz.isAnnotationPresent(ExcelSheet.class)) {
            throw new RuntimeException("Missing @ExcelSheet annotation on class: " + clazz.getName());
        }
        if (CollectionUtils.isEmpty(data)) {
            log.warn("Cannot generate excel since data is empty");
            return;
        }
        if (StringUtils.isBlank(filePath)) {
            log.warn("Cannot generate excel since filePath is empty");
            return;
        }

        ExcelSheet excelSheet = clazz.getAnnotation(ExcelSheet.class);
        String sheetName = StringUtils.getIfBlank(excelSheet.sheetName(), excelSheet::value);
        if (StringUtils.isBlank(sheetName)) {
            log.warn("Cannot generate excel since sheetName is empty");
            return;
        }

        Map<Integer, Field> colMapping = new TreeMap<>();
        Map<Integer, ExcelData> colMeta = new TreeMap<>();
        for (Field field : clazz.getDeclaredFields()) {
            ExcelData excelData = field.getAnnotation(ExcelData.class);
            if (excelData != null) {
                colMapping.put(excelData.value(), field);
                colMeta.put(excelData.value(), excelData);
                field.setAccessible(true);
            }
        }

        File excelFile = new File(filePath);
        FileUtils.mkdir(excelFile.getParent());
        try (Workbook workbook = excelFile.exists()
                ? new XSSFWorkbook(Files.newInputStream(excelFile.toPath()))
                : new XSSFWorkbook();
             FileOutputStream outputStream = new FileOutputStream(filePath)) {

            if (!excelFile.exists()) log.info("Created new excel file at {}", filePath);

            int sheetIndex = workbook.getSheetIndex(sheetName);
            if (sheetIndex >= 0) workbook.removeSheetAt(sheetIndex);

            Sheet sheet = workbook.createSheet(sheetName);
            int rowIndex = 0;

            // Header
            if (excelSheet.needTitle()) {
                int colIndex = 0;
                Row headerRow = sheet.createRow(rowIndex++);
                if (excelSheet.needIndex()) headerRow.createCell(colIndex++).setCellValue("Index");
                for (Map.Entry<Integer, ExcelData> entry : colMeta.entrySet()) {
                    headerRow.createCell(colIndex++).setCellValue(entry.getValue().titleName());
                }
            }

            // Body
            int seq = 1;
            for (T item : data) {
                Row row = sheet.createRow(rowIndex++);
                int colIndex = 0;

                if (excelSheet.needIndex()) row.createCell(colIndex++).setCellValue(seq++);

                for (Map.Entry<Integer, Field> entry : colMapping.entrySet()) {
                    Field field = entry.getValue();
                    ExcelData excelData = colMeta.get(entry.getKey());
                    Object value = field.get(item);
                    Cell cell = row.createCell(colIndex++);
                    if (value != null) {
                        setCellValue(workbook, cell, value, excelData.format(), zoneId);
                    }
                }
            }

            // Auto-size columns
            int totalCols = colMapping.size() + (excelSheet.needIndex() ? 1 : 0);
            for (int i = 0; i < totalCols; i++) sheet.autoSizeColumn(i);

            log.info("Writing excel file to {}", filePath);
            workbook.write(outputStream);

        } catch (Exception e) {
            log.error("Error generating excel", e);
            throw new RuntimeException("Cannot generate excel at " + filePath, e);
        }
    }

    private static void setCellValue(Workbook workbook, Cell cell, Object value, String format, ZoneId zoneId) {
        if (value instanceof Date) {
            CellStyle style = getDateCellStyle(workbook, format, false);
            cell.setCellValue((Date) value);
            cell.setCellStyle(style);
        } else if (value instanceof LocalDate) {
            CellStyle style = getDateCellStyle(workbook, format, false);
            cell.setCellValue((LocalDate) value);
            cell.setCellStyle(style);
        } else if (value instanceof LocalDateTime) {
            CellStyle style = getDateCellStyle(workbook, format, true);
            LocalDateTime ldt = (LocalDateTime) value;
            cell.setCellValue(Date.from(ldt.atZone(zoneId).toInstant()));
            cell.setCellStyle(style);
        } else if (value instanceof Number) {
            double num = ((Number) value).doubleValue();
            CellStyle style = getNumberCellStyle(workbook, format, num % 1 == 0);
            cell.setCellValue(num);
            cell.setCellStyle(style);
        } else if (value.toString().startsWith("=")) {
            cell.setCellFormula(value.toString().substring(1));
        } else {
            cell.setCellValue(value.toString().trim());
        }
    }

    private static CellStyle getDateCellStyle(Workbook workbook, String format, boolean dateTime) {
        String key = workbook.hashCode() + "|date|" + format + "|" + dateTime;
        if (dateCellStyleCache.containsKey(key)) return dateCellStyleCache.get(key);

        CreationHelper helper = workbook.getCreationHelper();
        CellStyle style = workbook.createCellStyle();
        String pattern = format != null && !format.isBlank() ? format : dateTime ? "yyyy-MM-dd HH:mm:ss" : "yyyy-MM-dd";
        style.setDataFormat(helper.createDataFormat().getFormat(pattern));

        dateCellStyleCache.put(key, style);
        return style;
    }

    private static CellStyle getNumberCellStyle(Workbook workbook, String format, boolean withoutDecimal) {
        String key = workbook.hashCode() + "|number|" + format + "|" + withoutDecimal;
        if (numberCellStyleCache.containsKey(key)) return numberCellStyleCache.get(key);

        CreationHelper helper = workbook.getCreationHelper();
        CellStyle style = workbook.createCellStyle();
        if (format != null && !format.isBlank()) style.setDataFormat(helper.createDataFormat().getFormat(format));
        else style.setDataFormat(helper.createDataFormat().getFormat(withoutDecimal ? "#,##0" : "#,##0.00"));

        numberCellStyleCache.put(key, style);
        return style;
    }


    public static <T> List<T> importExcel(String filePath, Class<T> clazz) {
        return importExcel(filePath, clazz, ZoneId.of("UTC"));
    }

    public static <T> List<T> importExcel(String filePath, Class<T> clazz, ZoneId zoneId) {
        if (!clazz.isAnnotationPresent(ExcelSheet.class)) {
            throw new RuntimeException("Missing @ExcelSheet annotation on class: " + clazz.getName());
        }

        File file = new File(filePath);
        if (!file.exists()) throw new RuntimeException("Excel file does not exist: " + filePath);

        Map<Integer, Field> colMapping = new TreeMap<>();
        for (Field field : clazz.getDeclaredFields()) {
            ExcelData excelData = field.getAnnotation(ExcelData.class);
            if (excelData != null) {
                colMapping.put(excelData.value(), field);
                field.setAccessible(true);
            }
        }

        ExcelSheet sheetAnno = clazz.getAnnotation(ExcelSheet.class);
        String sheetName = sheetAnno.sheetName().isEmpty() ? sheetAnno.value() : sheetAnno.sheetName();
        List<T> result = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(Files.newInputStream(file.toPath()))) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName);

            int firstRow = sheetAnno.needTitle() ? 1 : 0;
            int colOffset = sheetAnno.needIndex() ? 1 : 0;

            for (int r = firstRow; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                T obj = clazz.getDeclaredConstructor().newInstance();

                for (Map.Entry<Integer, Field> entry : colMapping.entrySet()) {
                    int colIndex = entry.getKey() + colOffset;
                    Field field = entry.getValue();
                    Cell cell = row.getCell(colIndex);
                    if (cell == null) continue;

                    Object value = getCellValue(cell, field.getType(), zoneId);
                    field.set(obj, value);
                }
                result.add(obj);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to import excel: " + filePath, e);
        }
        return result;
    }

    private static Object getCellValue(Cell cell, Class<?> fieldType, ZoneId zoneId) {
        switch (cell.getCellType()) {
            case STRING:
                String str = cell.getStringCellValue().trim();
                if (fieldType == String.class) return str;
                if (fieldType == Integer.class || fieldType == int.class) return Integer.parseInt(str);
                if (fieldType == Long.class || fieldType == long.class) return Long.parseLong(str);
                if (fieldType == Double.class || fieldType == double.class) return Double.parseDouble(str);
                if (fieldType == LocalDate.class) return LocalDate.parse(str);
                if (fieldType == LocalDateTime.class) return LocalDateTime.parse(str);
                break;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    if (fieldType == LocalDate.class) return DateUtils.toUTC(date.toInstant().atZone(zoneId).toLocalDate(), zoneId);
                    if (fieldType == LocalDateTime.class) return DateUtils.toUTC(date.toInstant().atZone(zoneId).toLocalDateTime(), zoneId);
                    if (fieldType == Date.class) return date;
                } else {
                    double num = cell.getNumericCellValue();
                    if (fieldType == Integer.class || fieldType == int.class) return (int) num;
                    if (fieldType == Long.class || fieldType == long.class) return (long) num;
                    if (fieldType == Double.class || fieldType == double.class) return num;
                    if (fieldType == String.class) return String.valueOf(num);
                }
                break;
            case BOOLEAN:
                boolean b = cell.getBooleanCellValue();
                if (fieldType == Boolean.class || fieldType == boolean.class) return b;
                if (fieldType == String.class) return String.valueOf(b);
                break;
            case FORMULA:
                return "=" + cell.getCellFormula();
            case BLANK:
            default:
                return null;
        }
        return null;
    }
}
