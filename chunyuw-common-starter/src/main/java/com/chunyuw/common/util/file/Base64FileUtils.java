package com.chunyuw.common.util.file;

import org.apache.commons.io.IOUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Base64FileUtils {

    /**
     * 将 Base64（可包含 dataURI 头）转换为 MultipartFile 实现
     */
    public static MultipartFile base64ToMultipartFile(String base64) {
        String data = base64;
        String originalFilename = "file";
        String contentType = "application/octet-stream";

        if (base64 != null && base64.contains(",")) {
            String[] parts = base64.split(",", 2);
            String header = parts[0];
            data = parts[1];
            // data:image/png;base64
            int slash = header.indexOf('/');
            int semicolon = header.indexOf(';');
            if (slash > 0 && semicolon > slash) {
                String ext = header.substring(slash + 1, semicolon);
                contentType = header.substring(header.indexOf(":") + 1, semicolon);
                originalFilename = "file." + ext;
            }
        }

        byte[] bytes = Base64.getDecoder().decode(data.getBytes(StandardCharsets.UTF_8));
        return new InMemoryMultipartFile("file", originalFilename, contentType, bytes);
    }

    /**
     * 将文件转为 Base64 字符串
     */
    public static String fileToBase64(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = IOUtils.toByteArray(fis);
            return Base64.getEncoder().encodeToString(bytes);
        }
    }

    /**
     * 简易 MultipartFile 实现（内存）
     */
    public static class InMemoryMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public InMemoryMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content == null ? new byte[0] : content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(File dest) throws IOException {
            try (FileOutputStream fos = new FileOutputStream(dest)) {
                fos.write(content);
            }
        }
    }
}


