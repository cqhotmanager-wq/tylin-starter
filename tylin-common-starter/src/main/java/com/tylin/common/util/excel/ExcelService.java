package com.tylin.common.util.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.tylin.common.annotation.ExcelColumn;
import com.tylin.common.annotation.ExcelExport;
import com.tylin.common.annotation.ExcelImport;
import com.tylin.common.exception.excel.ExcelException;
import com.tylin.common.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Excel 服务类
 * 提供更高级的 Excel 处理功能
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelService {
    
    private static final String DEFAULT_SHEET_NAME = "Sheet1";
    private static final int DEFAULT_BATCH_SIZE = 1000;
    
    /**
     * 批量导入 Excel 数据
     * 
     * @param file Excel文件
     * @param clazz 数据类型
     * @param batchProcessor 批量处理器
     * @param <T> 数据类型
     */
    public static <T> void importBatch(MultipartFile file, Class<T> clazz, 
                                     Consumer<List<T>> batchProcessor) {
        importBatch(file, clazz, batchProcessor, DEFAULT_BATCH_SIZE);
    }
    
    /**
     * 批量导入 Excel 数据
     * 
     * @param file Excel文件
     * @param clazz 数据类型
     * @param batchProcessor 批量处理器
     * @param batchSize 批次大小
     * @param <T> 数据类型
     */
    public static <T> void importBatch(MultipartFile file, Class<T> clazz, 
                                     Consumer<List<T>> batchProcessor, int batchSize) {
        try {
            EasyExcel.read(file.getInputStream(), clazz, new ReadListener<T>() {
                private List<T> cachedDataList = ListUtils.newArrayListWithExpectedSize(batchSize);
                
                @Override
                public void invoke(T data, AnalysisContext context) {
                    cachedDataList.add(data);
                    if (cachedDataList.size() >= batchSize) {
                        batchProcessor.accept(cachedDataList);
                        cachedDataList = ListUtils.newArrayListWithExpectedSize(batchSize);
                    }
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    if (!cachedDataList.isEmpty()) {
                        batchProcessor.accept(cachedDataList);
                    }
                }
            }).sheet().doRead();
        } catch (IOException e) {
            throw new ExcelException("批量导入Excel失败", e);
        }
    }
    
    /**
     * 导入 Excel 数据并转换
     * 
     * @param file Excel文件
     * @param clazz 数据类型
     * @param converter 数据转换器
     * @param <T> 原始数据类型
     * @param <R> 目标数据类型
     * @return 转换后的数据列表
     */
    public static <T, R> List<R> importAndConvert(MultipartFile file, Class<T> clazz, 
                                                 Function<T, R> converter) {
        List<R> resultList = new ArrayList<>();
        
        try {
            EasyExcel.read(file.getInputStream(), clazz, new ReadListener<T>() {
                @Override
                public void invoke(T data, AnalysisContext context) {
                    R convertedData = converter.apply(data);
                    if (convertedData != null) {
                        resultList.add(convertedData);
                    }
                }
                
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 处理完成
                }
            }).sheet().doRead();
        } catch (IOException e) {
            throw new ExcelException("导入并转换Excel失败", e);
        }
        
        return resultList;
    }
    
    /**
     * 导出 Excel 数据到响应流（带样式）
     * 
     * @param response HTTP响应
     * @param data 数据列表
     * @param clazz 数据类型
     * @param fileName 文件名
     * @param <T> 数据类型
     */
    public static <T> void exportWithStyle(HttpServletResponse response, List<T> data, 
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
                    .registerWriteHandler(new ExcelStyleHandler())
                    .doWrite(data);
        } catch (IOException e) {
            throw new ExcelException("导出Excel失败", e);
        }
    }
    
    /**
     * 导出多个 Sheet 的 Excel
     * 
     * @param response HTTP响应
     * @param sheetDataMap Sheet数据映射
     * @param fileName 文件名
     */
    public static void exportMultiSheet(HttpServletResponse response, 
                                      Map<String, List<?>> sheetDataMap, String fileName) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
            
            com.alibaba.excel.ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();
            
            int sheetIndex = 0;
            for (Map.Entry<String, List<?>> entry : sheetDataMap.entrySet()) {
                String sheetName = entry.getKey();
                List<?> data = entry.getValue();
                
                if (data.isEmpty()) {
                    continue;
                }
                
                Class<?> clazz = data.get(0).getClass();
                
                com.alibaba.excel.write.metadata.WriteSheet writeSheet = EasyExcel.writerSheet(sheetIndex, sheetName)
                        .head(clazz)
                        .build();
                
                excelWriter.write(data, writeSheet);
                sheetIndex++;
            }
            
            excelWriter.finish();
        } catch (IOException e) {
            throw new ExcelException("导出多Sheet Excel失败", e);
        }
    }
    
    /**
     * 验证 Excel 文件格式
     * 
     * @param file Excel文件
     * @return 是否有效
     */
    public static boolean validateFileFormat(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            return false;
        }
        
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return "xlsx".equals(extension) || "xls".equals(extension);
    }
    
    /**
     * 获取 Excel 文件信息
     * 
     * @param file Excel文件
     * @return 文件信息
     */
    public static ExcelFileInfo getFileInfo(MultipartFile file) {
        ExcelFileInfo fileInfo = new ExcelFileInfo();
        fileInfo.setFileName(file.getOriginalFilename());
        fileInfo.setFileSize(file.getSize());
        fileInfo.setContentType(file.getContentType());
        fileInfo.setValidFormat(validateFileFormat(file));
        
        if (StringUtils.isNotEmpty(file.getOriginalFilename())) {
            String extension = file.getOriginalFilename()
                    .substring(file.getOriginalFilename().lastIndexOf(".") + 1)
                    .toLowerCase();
            fileInfo.setFileExtension(extension);
        }
        
        return fileInfo;
    }
    
    /**
     * 创建 Excel 导入模板
     * 
     * @param clazz 数据类型
     * @param fileName 文件名
     * @param <T> 数据类型
     * @return Excel模板字节数组
     */
    public static <T> byte[] createImportTemplate(Class<T> clazz, String fileName) {
        try {
            String sheetName = DEFAULT_SHEET_NAME; // 使用默认Sheet名称
            
            // 创建模板数据（包含示例数据）
            List<T> templateData = createTemplateData(clazz);
            
            // 使用 ByteArrayOutputStream 来获取字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            EasyExcel.write(outputStream, clazz)
                    .sheet(sheetName)
                    .doWrite(templateData);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new ExcelException("创建Excel导入模板失败", e);
        }
    }
    
    /**
     * 创建模板数据
     * 
     * @param clazz 数据类型
     * @param <T> 数据类型
     * @return 模板数据
     */
    private static <T> List<T> createTemplateData(Class<T> clazz) {
        List<T> templateData = new ArrayList<>();
        
        try {
            T instance = clazz.getDeclaredConstructor().newInstance();
            Field[] fields = clazz.getDeclaredFields();
            
            for (Field field : fields) {
                ExcelColumn columnAnnotation = field.getAnnotation(ExcelColumn.class);
                if (columnAnnotation == null || columnAnnotation.ignore()) {
                    continue;
                }
                
                field.setAccessible(true);
                
                // 设置示例数据
                Object sampleValue = getSampleValue(field.getType(), columnAnnotation);
                field.set(instance, sampleValue);
            }
            
            templateData.add(instance);
        } catch (Exception e) {
            // 如果创建示例数据失败，返回空列表
        }
        
        return templateData;
    }
    
    /**
     * 获取示例值
     * 
     * @param fieldType 字段类型
     * @param columnAnnotation 列注解
     * @return 示例值
     */
    private static Object getSampleValue(Class<?> fieldType, ExcelColumn columnAnnotation) {
        if (fieldType == String.class) {
            return "示例数据";
        } else if (fieldType == Integer.class || fieldType == int.class) {
            return 100;
        } else if (fieldType == Long.class || fieldType == long.class) {
            return 1000L;
        } else if (fieldType == Double.class || fieldType == double.class) {
            return 99.99;
        } else if (fieldType == Boolean.class || fieldType == boolean.class) {
            return true;
        } else if (fieldType == java.util.Date.class) {
            return new java.util.Date();
        } else if (fieldType == java.time.LocalDate.class) {
            return java.time.LocalDate.now();
        } else if (fieldType == java.time.LocalDateTime.class) {
            return java.time.LocalDateTime.now();
        }
        
        return null;
    }
}
