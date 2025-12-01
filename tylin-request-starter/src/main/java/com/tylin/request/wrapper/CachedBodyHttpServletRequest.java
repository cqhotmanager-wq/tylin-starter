package com.tylin.request.wrapper;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StreamUtils;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 可缓存请求体的 HttpServletRequest 包装类
 * 解决请求体只能读取一次的问题
 * 
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {


    @Getter
    private final byte[] cachedBody;

    private final int maxBodySize;
    
    /**
     * 构造函数
     * 
     * @param request 原始请求
     * @param maxBodySize 最大请求体大小（字节），超过此大小将抛出异常
     * @throws IOException 读取请求体失败时抛出
     */
    public CachedBodyHttpServletRequest(HttpServletRequest request, int maxBodySize) throws IOException {
        super(request);
        this.maxBodySize = maxBodySize;
        this.cachedBody = readRequestBody(request);
    }
    
    /**
     * 构造函数（使用默认最大大小 10MB）
     * 
     * @param request 原始请求
     * @throws IOException 读取请求体失败时抛出
     */
    public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
        this(request, 10 * 1024 * 1024); // 默认 10MB
    }
    
    /**
     * 读取请求体
     * 
     * @param request 原始请求
     * @return 请求体字节数组
     * @throws IOException 读取失败时抛出
     */
    private byte[] readRequestBody(HttpServletRequest request) throws IOException {
        try {
            byte[] body = StreamUtils.copyToByteArray(request.getInputStream());
            
            // 检查请求体大小
            if (body.length > maxBodySize) {
                log.warn("请求体过大: {} bytes，最大允许: {} bytes", body.length, maxBodySize);
                throw new IOException("请求体过大，超过最大限制: " + maxBodySize + " bytes");
            }
            
            return body;
        } catch (IOException e) {
            log.error("读取请求体失败", e);
            throw e;
        }
    }

    /**
     * 获取缓存的请求体字符串
     * 
     * @param charset 字符编码
     * @return 请求体字符串
     */
    public String getCachedBodyString(String charset) {
        try {
            return new String(cachedBody, charset);
        } catch (Exception e) {
            log.error("转换请求体字符串失败", e);
            return new String(cachedBody);
        }
    }
    
    /**
     * 获取缓存的请求体字符串（使用请求的字符编码）
     * 
     * @return 请求体字符串
     */
    public String getCachedBodyString() {
        String charset = getCharacterEncoding();
        if (charset == null) {
            charset = "UTF-8";
        }
        return getCachedBodyString(charset);
    }
    
    @Override
    public ServletInputStream getInputStream() throws IOException {
        return new CachedBodyServletInputStream(cachedBody);
    }
    
    @Override
    public BufferedReader getReader() throws IOException {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(cachedBody);
        return new BufferedReader(new InputStreamReader(byteArrayInputStream, getCharacterEncoding()));
    }
    
    /**
     * 自定义 ServletInputStream 实现
     */
    private static class CachedBodyServletInputStream extends ServletInputStream {
        
        private final ByteArrayInputStream buffer;
        
        public CachedBodyServletInputStream(byte[] contents) {
            this.buffer = new ByteArrayInputStream(contents);
        }
        
        @Override
        public int read() throws IOException {
            return buffer.read();
        }
        
        @Override
        public boolean isFinished() {
            return buffer.available() == 0;
        }
        
        @Override
        public boolean isReady() {
            return true;
        }
        
        @Override
        public void setReadListener(ReadListener listener) {
            throw new UnsupportedOperationException();
        }
    }
}

