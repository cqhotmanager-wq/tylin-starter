package com.chunyuw.common.util.file;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipUtils {

    public static void zipDirectory(File sourceDir, File zipFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFile); ZipOutputStream zos = new ZipOutputStream(fos)) {
            String basePath = sourceDir.getCanonicalPath();
            zipRecursively(sourceDir, basePath, zos);
        }
    }

    private static void zipRecursively(File file, String basePath, ZipOutputStream zos) throws IOException {
        String entryName = toEntryName(file, basePath);
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children == null || children.length == 0) {
                if (!entryName.endsWith("/")) entryName += "/";
                zos.putNextEntry(new ZipEntry(entryName));
                zos.closeEntry();
            } else {
                for (File child : children) {
                    zipRecursively(child, basePath, zos);
                }
            }
        } else {
            zos.putNextEntry(new ZipEntry(entryName));
            try (FileInputStream fis = new FileInputStream(file)) {
                IOUtils.copy(fis, zos);
            }
            zos.closeEntry();
        }
    }

    private static String toEntryName(File file, String basePath) throws IOException {
        String fullPath = file.getCanonicalPath();
        String relative = fullPath.substring(basePath.length()).replace('\\', '/');
        if (relative.startsWith("/")) relative = relative.substring(1);
        return relative.isEmpty() ? file.getName() : relative;
    }

    public static void unzip(File zipFile, File destDir) throws IOException {
        if (!destDir.exists()) destDir.mkdirs();
        try (FileInputStream fis = new FileInputStream(zipFile); ZipInputStream zis = new ZipInputStream(fis)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path targetPath = new File(destDir, entry.getName()).toPath();
                if (entry.isDirectory()) {
                    Files.createDirectories(targetPath);
                } else {
                    Files.createDirectories(targetPath.getParent());
                    Files.copy(zis, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }
}


