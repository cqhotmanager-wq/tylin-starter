package com.tylin.common.util.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.tylin.common.annotation.ExcelColumn;
import com.tylin.common.annotation.ExcelExport;
import com.tylin.common.annotation.ExcelImport;
import com.tylin.common.exception.excel.ExcelException;
import com.tylin.common.exception.excel.ExcelImportException;
import com.tylin.common.util.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Excel 工具类
 * 提供 Excel 导入导出功能
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelUtils {
    
    private static final String DEFAULT_SHEET_NAME = "Sheet1";
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 导出 Excel 到响应流
     * 
     * @param response HTTP响应
     * @param data 数据列表
     * @param clazz 数据类型
     * @param fileName 文件名
     * @param <T> 数据类型
     */
    public static <T> void exportToResponse(HttpServletResponse response, List<T> data, 
                                          Class<T> clazz, String fileName) {
        try {
            ExcelExport exportAnnotation = clazz.getAnnotation(ExcelExport.class);
            String sheetName = exportAnnotation != null ? exportAnnotation.sheetName() : DEFAULT_SHEET_NAME;
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
            
            EasyExcel.write(response.getOutputStream(), clazz)
                    .sheet(sheetName)
                    .doWrite(data);
        } catch (IOException e) {
            throw new ExcelException("导出Excel失败", e);
        }
    }
    
    /**
     * 导出 Excel 到字节数组
     * 
     * @param data 数据列表
     * @param clazz 数据类型
     * @param fileName 文件名
     * @param <T> 数据类型
     * @return Excel文件字节数组
     */
    public static <T> byte[] exportToBytes(List<T> data, Class<T> clazz, String fileName) {
        try {
            ExcelExport exportAnnotation = clazz.getAnnotation(ExcelExport.class);
            String sheetName = exportAnnotation != null ? exportAnnotation.sheetName() : DEFAULT_SHEET_NAME;
            
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            EasyExcel.write(outputStream, clazz)
                    .sheet(sheetName)
                    .doWrite(data);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new ExcelException("导出Excel失败", e);
        }
    }
    
    /**
     * 从 MultipartFile 导入 Excel
     * 
     * @param file Excel文件
     * @param clazz 数据类型
     * @param <T> 数据类型
     * @return 导入的数据列表
     */
    public static <T> List<T> importFromFile(MultipartFile file, Class<T> clazz) {
        try {
            List<T> dataList = new ArrayList<>();
            
            EasyExcel.read(file.getInputStream(), clazz, new ReadListener<T>() {
                private List<T> cachedDataList = ListUtils.newArrayListWithExpectedSize(100);
                
                @Override
                public void invoke(T data, AnalysisContext context) {
                    cachedDataList.add(data);
                    if (cachedDataList.size() >= 100) {
                        dataList.addAll(cachedDataList);
                        cachedDataList = ListUtils.newArrayListWithExpectedSize(100);
                    }
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    dataList.addAll(cachedDataList);
                }
            }).sheet().doRead();
            
            return dataList;
        } catch (IOException e) {
            throw new ExcelException("导入Excel失败", e);
        }
    }
    
    /**
     * 从 InputStream 导入 Excel
     * 
     * @param inputStream Excel文件流
     * @param clazz 数据类型
     * @param <T> 数据类型
     * @return 导入的数据列表
     */
    public static <T> List<T> importFromStream(InputStream inputStream, Class<T> clazz) {
        try {
            List<T> dataList = new ArrayList<>();
            
            EasyExcel.read(inputStream, clazz, new ReadListener<T>() {
                private List<T> cachedDataList = ListUtils.newArrayListWithExpectedSize(100);
                
                @Override
                public void invoke(T data, AnalysisContext context) {
                    cachedDataList.add(data);
                    if (cachedDataList.size() >= 100) {
                        dataList.addAll(cachedDataList);
                        cachedDataList = ListUtils.newArrayListWithExpectedSize(100);
                    }
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    dataList.addAll(cachedDataList);
                }
            }).sheet().doRead();
            
            return dataList;
        } catch (Exception e) {
            throw new ExcelException("导入Excel失败", e);
        }
    }
    
    /**
     * 创建 Excel 模板
     * 
     * @param clazz 数据类型
     * @param fileName 文件名
     * @param <T> 数据类型
     * @return Excel模板字节数组
     */
    public static <T> byte[] createTemplate(Class<T> clazz, String fileName) {
        try {
            ExcelExport exportAnnotation = clazz.getAnnotation(ExcelExport.class);
            String sheetName = exportAnnotation != null ? exportAnnotation.sheetName() : DEFAULT_SHEET_NAME;
            
            // 创建只有标题行的模板
            List<T> emptyList = new ArrayList<>();
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            EasyExcel.write(outputStream, clazz)
                    .sheet(sheetName)
                    .doWrite(emptyList);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new ExcelException("创建Excel模板失败", e);
        }
    }
    
    /**
     * 验证 Excel 数据
     * 
     * @param data 数据列表
     * @param clazz 数据类型
     * @param <T> 数据类型
     * @return 验证结果
     */
    public static <T> ExcelValidationResult validateData(List<T> data, Class<T> clazz) {
        ExcelValidationResult result = new ExcelValidationResult();
        List<String> errors = new ArrayList<>();
        
        ExcelImport importAnnotation = clazz.getAnnotation(ExcelImport.class);
        int maxRows = importAnnotation != null ? importAnnotation.maxRows() : 10000;
        
        if (data.size() > maxRows) {
            errors.add(String.format("数据行数超过限制，最大允许%d行", maxRows));
        }
        
        for (int i = 0; i < data.size(); i++) {
            T item = data.get(i);
            int rowIndex = i + 2; // Excel行号从1开始，加上标题行
            
            try {
                validateRow(item, clazz, rowIndex);
            } catch (ExcelImportException e) {
                errors.add(e.getMessage());
            }
        }
        
        result.setValid(errors.isEmpty());
        result.setErrors(errors);
        
        return result;
    }
    
    /**
     * 验证单行数据
     * 
     * @param item 数据项
     * @param clazz 数据类型
     * @param rowIndex 行索引
     * @param <T> 数据类型
     */
    private static <T> void validateRow(T item, Class<T> clazz, int rowIndex) {
        Field[] fields = clazz.getDeclaredFields();
        
        for (Field field : fields) {
            ExcelColumn columnAnnotation = field.getAnnotation(ExcelColumn.class);
            if (columnAnnotation == null || columnAnnotation.ignore()) {
                continue;
            }
            
            field.setAccessible(true);
            
            try {
                Object value = field.get(item);
                String columnName = StringUtils.isNotEmpty(columnAnnotation.name()) ? 
                    columnAnnotation.name() : field.getName();
                
                // 必填验证
                if (columnAnnotation.required() && isEmpty(value)) {
                    throw new ExcelImportException(
                        String.format("列[%s]不能为空", columnName), rowIndex, columnName);
                }
                
                // 长度验证
                if (columnAnnotation.maxLength() > 0 && value != null) {
                    String strValue = value.toString();
                    if (strValue.length() > columnAnnotation.maxLength()) {
                        throw new ExcelImportException(
                            String.format("列[%s]长度不能超过%d个字符", columnName, columnAnnotation.maxLength()), 
                            rowIndex, columnName);
                    }
                }
                
            } catch (IllegalAccessException e) {
                throw new ExcelImportException("字段访问失败", rowIndex);
            }
        }
    }
    
    /**
     * 判断值是否为空
     * 
     * @param value 值
     * @return 是否为空
     */
    private static boolean isEmpty(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String) {
            return ((String) value).trim().isEmpty();
        }
        return false;
    }
    
    /**
     * 获取 Excel 列信息
     * 
     * @param clazz 数据类型
     * @param <T> 数据类型
     * @return 列信息列表
     */
    public static <T> List<ExcelColumnInfo> getColumnInfos(Class<T> clazz) {
        List<ExcelColumnInfo> columnInfos = new ArrayList<>();
        Field[] fields = clazz.getDeclaredFields();
        
        for (Field field : fields) {
            ExcelColumn columnAnnotation = field.getAnnotation(ExcelColumn.class);
            if (columnAnnotation == null || columnAnnotation.ignore()) {
                continue;
            }
            
            ExcelColumnInfo columnInfo = new ExcelColumnInfo();
            columnInfo.setFieldName(field.getName());
            columnInfo.setColumnName(StringUtils.isNotEmpty(columnAnnotation.name()) ? 
                columnAnnotation.name() : field.getName());
            columnInfo.setIndex(columnAnnotation.index());
            columnInfo.setRequired(columnAnnotation.required());
            columnInfo.setMaxLength(columnAnnotation.maxLength());
            columnInfo.setDateFormat(columnAnnotation.dateFormat());
            columnInfo.setNumberFormat(columnAnnotation.numberFormat());
            columnInfo.setDescription(columnAnnotation.description());
            columnInfo.setFieldType(field.getType());
            
            columnInfos.add(columnInfo);
        }
        
        // 按索引排序
        return columnInfos.stream()
                .sorted(Comparator.comparingInt(ExcelColumnInfo::getIndex))
                .collect(Collectors.toList());
    }
}
