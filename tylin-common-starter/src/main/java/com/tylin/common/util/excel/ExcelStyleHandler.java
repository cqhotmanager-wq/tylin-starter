package com.tylin.common.util.excel;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

/**
 * Excel 样式处理器
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelStyleHandler implements SheetWriteHandler {
    
    @Override
    public void beforeSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        // 创建Sheet前的处理
    }
    
    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        // 创建Sheet后的处理
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = writeWorkbookHolder.getWorkbook();
        
        // 设置标题行样式
        setHeaderStyle(sheet, workbook);
        
        // 设置数据行样式
        setDataStyle(sheet, workbook);
        
        // 自动调整列宽
        autoSizeColumns(sheet);
    }
    
    /**
     * 设置标题行样式
     * 
     * @param sheet Sheet
     * @param workbook Workbook
     */
    private void setHeaderStyle(Sheet sheet, Workbook workbook) {
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            return;
        }
        
        // 创建标题样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        
        // 设置字体
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        
        // 设置背景色
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // 设置边框
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        // 设置对齐方式
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        // 应用样式
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null) {
                cell.setCellStyle(headerStyle);
            }
        }
    }
    
    /**
     * 设置数据行样式
     * 
     * @param sheet Sheet
     * @param workbook Workbook
     */
    private void setDataStyle(Sheet sheet, Workbook workbook) {
        // 创建数据样式
        CellStyle dataStyle = workbook.createCellStyle();
        Font dataFont = workbook.createFont();
        
        // 设置字体
        dataFont.setFontHeightInPoints((short) 11);
        
        // 设置边框
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);
        
        // 设置对齐方式
        dataStyle.setAlignment(HorizontalAlignment.LEFT);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        // 应用样式
        dataStyle.setFont(dataFont);
        
        // 为所有数据行应用样式
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null) {
                        cell.setCellStyle(dataStyle);
                    }
                }
            }
        }
    }
    
    /**
     * 自动调整列宽
     * 
     * @param sheet Sheet
     */
    private void autoSizeColumns(Sheet sheet) {
        if (sheet.getLastRowNum() == 0) {
            return;
        }
        
        Row firstRow = sheet.getRow(0);
        if (firstRow == null) {
            return;
        }
        
        for (int i = 0; i < firstRow.getLastCellNum(); i++) {
            try {
                sheet.autoSizeColumn(i);
                // 设置最小和最大列宽
                int currentWidth = sheet.getColumnWidth(i);
                int minWidth = 2000; // 最小宽度
                int maxWidth = 8000; // 最大宽度
                
                if (currentWidth < minWidth) {
                    sheet.setColumnWidth(i, minWidth);
                } else if (currentWidth > maxWidth) {
                    sheet.setColumnWidth(i, maxWidth);
                }
            } catch (Exception e) {
                // 忽略自动调整列宽失败的情况
            }
        }
    }
}
