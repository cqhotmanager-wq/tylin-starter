package com.tylin.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Excel 配置属性
 * 
 * @author tylin
 * @since 1.0.0
 */
@Component
@ConfigurationProperties(prefix = "app.excel")
public class ExcelProperties {
    
    /**
     * 默认Sheet名称
     */
    private String defaultSheetName = "Sheet1";
    
    /**
     * 默认日期格式
     */
    private String defaultDateFormat = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 导入配置
     */
    private Import importConfig = new Import();
    
    /**
     * 导出配置
     */
    private Export exportConfig = new Export();
    
    /**
     * 样式配置
     */
    private Style styleConfig = new Style();
    
    public String getDefaultSheetName() {
        return defaultSheetName;
    }
    
    public void setDefaultSheetName(String defaultSheetName) {
        this.defaultSheetName = defaultSheetName;
    }
    
    public String getDefaultDateFormat() {
        return defaultDateFormat;
    }
    
    public void setDefaultDateFormat(String defaultDateFormat) {
        this.defaultDateFormat = defaultDateFormat;
    }
    
    public Import getImportConfig() {
        return importConfig;
    }
    
    public void setImportConfig(Import importConfig) {
        this.importConfig = importConfig;
    }
    
    public Export getExportConfig() {
        return exportConfig;
    }
    
    public void setExportConfig(Export exportConfig) {
        this.exportConfig = exportConfig;
    }
    
    public Style getStyleConfig() {
        return styleConfig;
    }
    
    public void setStyleConfig(Style styleConfig) {
        this.styleConfig = styleConfig;
    }
    
    /**
     * 导入配置
     */
    public static class Import {
        /**
         * 最大行数
         */
        private int maxRows = 10000;
        
        /**
         * 批次大小
         */
        private int batchSize = 1000;
        
        /**
         * 是否忽略空行
         */
        private boolean ignoreEmptyRow = true;
        
        public int getMaxRows() {
            return maxRows;
        }
        
        public void setMaxRows(int maxRows) {
            this.maxRows = maxRows;
        }
        
        public int getBatchSize() {
            return batchSize;
        }
        
        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
        
        public boolean isIgnoreEmptyRow() {
            return ignoreEmptyRow;
        }
        
        public void setIgnoreEmptyRow(boolean ignoreEmptyRow) {
            this.ignoreEmptyRow = ignoreEmptyRow;
        }
    }
    
    /**
     * 导出配置
     */
    public static class Export {
        /**
         * 是否自动调整列宽
         */
        private boolean autoSizeColumn = true;
        
        /**
         * 是否包含标题行
         */
        private boolean includeHeader = true;
        
        public boolean isAutoSizeColumn() {
            return autoSizeColumn;
        }
        
        public void setAutoSizeColumn(boolean autoSizeColumn) {
            this.autoSizeColumn = autoSizeColumn;
        }
        
        public boolean isIncludeHeader() {
            return includeHeader;
        }
        
        public void setIncludeHeader(boolean includeHeader) {
            this.includeHeader = includeHeader;
        }
    }
    
    /**
     * 样式配置
     */
    public static class Style {
        /**
         * 标题背景色
         */
        private String headerBackgroundColor = "DARK_BLUE";
        
        /**
         * 标题字体颜色
         */
        private String headerFontColor = "WHITE";
        
        /**
         * 标题字体大小
         */
        private int headerFontSize = 12;
        
        /**
         * 数据字体大小
         */
        private int dataFontSize = 11;
        
        public String getHeaderBackgroundColor() {
            return headerBackgroundColor;
        }
        
        public void setHeaderBackgroundColor(String headerBackgroundColor) {
            this.headerBackgroundColor = headerBackgroundColor;
        }
        
        public String getHeaderFontColor() {
            return headerFontColor;
        }
        
        public void setHeaderFontColor(String headerFontColor) {
            this.headerFontColor = headerFontColor;
        }
        
        public int getHeaderFontSize() {
            return headerFontSize;
        }
        
        public void setHeaderFontSize(int headerFontSize) {
            this.headerFontSize = headerFontSize;
        }
        
        public int getDataFontSize() {
            return dataFontSize;
        }
        
        public void setDataFontSize(int dataFontSize) {
            this.dataFontSize = dataFontSize;
        }
    }
}
