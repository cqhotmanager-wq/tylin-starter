package com.tylin.common.util.excel;

/**
 * Excel 文件信息
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelFileInfo {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private long fileSize;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 文件扩展名
     */
    private String fileExtension;
    
    /**
     * 是否为有效格式
     */
    private boolean validFormat;
    
    public ExcelFileInfo() {
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public String getFileExtension() {
        return fileExtension;
    }
    
    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }
    
    public boolean isValidFormat() {
        return validFormat;
    }
    
    public void setValidFormat(boolean validFormat) {
        this.validFormat = validFormat;
    }
    
    /**
     * 获取文件大小（MB）
     * 
     * @return 文件大小（MB）
     */
    public double getFileSizeMB() {
        return fileSize / (1024.0 * 1024.0);
    }
    
    /**
     * 获取文件大小（KB）
     * 
     * @return 文件大小（KB）
     */
    public double getFileSizeKB() {
        return fileSize / 1024.0;
    }
    
    /**
     * 获取格式化的文件大小
     * 
     * @return 格式化的文件大小
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.2f KB", getFileSizeKB());
        } else {
            return String.format("%.2f MB", getFileSizeMB());
        }
    }
    
    @Override
    public String toString() {
        return "ExcelFileInfo{" +
                "fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", contentType='" + contentType + '\'' +
                ", fileExtension='" + fileExtension + '\'' +
                ", validFormat=" + validFormat +
                '}';
    }
}
