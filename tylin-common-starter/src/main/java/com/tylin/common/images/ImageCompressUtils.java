package com.tylin.common.images;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Iterator;

/**
 * 图片压缩工具类
 * 
 * <p>提供图片压缩、缩放和格式转换功能的工具类。支持多种图片格式（JPG、PNG、GIF、BMP），
 * 能够根据指定的最大宽度、最大高度和压缩质量对图片进行智能压缩。</p>
 * 
 * <p>主要功能特性：
 * <ul>
 *   <li>智能压缩：根据最大宽高自动计算缩放比例，保持图片比例</li>
 *   <li>质量控制：支持JPEG格式的压缩质量设置</li>
 *   <li>格式转换：支持多种图片格式之间的转换</li>
 *   <li>批量处理：提供便捷的批量图片处理接口</li>
 * </ul></p>
 * 
 * <p>支持的图片格式：
 * <ul>
 *   <li>JPEG (.jpg, .jpeg)：支持质量压缩</li>
 *   <li>PNG (.png)：支持透明通道</li>
 *   <li>GIF (.gif)：支持动画</li>
 *   <li>BMP (.bmp)：无压缩位图</li>
 * </ul></p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class ImageCompressUtils {

    /**
     * 压缩图片
     * 
     * <p>根据指定的最大宽度、最大高度和压缩质量对图片进行智能压缩。
     * 该方法会保持图片的原始宽高比，自动计算最佳的缩放比例。</p>
     * 
     * <p>压缩流程：
     * <ol>
     *   <li>读取源图片文件</li>
     *   <li>计算最佳缩放比例</li>
     *   <li>缩放图片到目标尺寸</li>
     *   <li>根据格式选择压缩方式（JPEG支持质量压缩）</li>
     *   <li>保存压缩后的图片</li>
     * </ol></p>
     * 
     * @param srcPath 源图片文件路径
     * @param destFile 目标图片文件
     * @param maxWidth 最大宽度（像素），小于等于0表示不限制宽度
     * @param maxHeight 最大高度（像素），小于等于0表示不限制高度
     * @param quality 压缩质量（0.0-1.0），仅对JPEG格式有效
     * @param formatName 目标格式名称，为null时自动推断
     * @throws Exception 当图片处理过程中发生异常时抛出
     */
    public static void compress(String srcPath, File destFile, int maxWidth, int maxHeight, float quality, String formatName) throws Exception {
        try (InputStream in = new FileInputStream(srcPath)) {
            // 读取源图片
            BufferedImage src = ImageIO.read(in);
            if (src == null) {
                throw new IllegalArgumentException("Unsupported image: " + srcPath);
            }

            // 获取源图片尺寸
            int srcW = src.getWidth();
            int srcH = src.getHeight();

            // 计算最佳缩放比例
            double scale = calcScale(srcW, srcH, maxWidth, maxHeight);
            int targetW = (int) Math.round(srcW * scale);
            int targetH = (int) Math.round(srcH * scale);

            // 缩放图片
            BufferedImage scaled = scale(src, targetW, targetH);

            // 确定输出格式
            String fmt = formatName != null ? formatName : guessFormat(srcPath);
            
            // 根据格式选择压缩方式
            if ("jpg".equalsIgnoreCase(fmt) || "jpeg".equalsIgnoreCase(fmt)) {
                // JPEG格式支持质量压缩
                writeJpegWithQuality(scaled, destFile, clampQuality(quality));
            } else {
                // 其他格式直接写入
                ImageIO.write(scaled, fmt, destFile);
            }
        }
    }

    /**
     * 调整图片尺寸
     * 
     * <p>将图片调整到指定的目标尺寸，不进行质量压缩。
     * 该方法适用于需要精确控制图片尺寸的场景。</p>
     * 
     * @param srcPath 源图片文件路径
     * @param destFile 目标图片文件
     * @param targetWidth 目标宽度（像素）
     * @param targetHeight 目标高度（像素）
     * @param formatName 目标格式名称，为null时自动推断
     * @throws Exception 当图片处理过程中发生异常时抛出
     */
    public static void resize(String srcPath, File destFile, int targetWidth, int targetHeight, String formatName) throws Exception {
        try (InputStream in = new FileInputStream(srcPath)) {
            // 读取源图片
            BufferedImage src = ImageIO.read(in);
            if (src == null) {
                throw new IllegalArgumentException("Unsupported image: " + srcPath);
            }
            
            // 缩放图片到目标尺寸
            BufferedImage scaled = scale(src, targetWidth, targetHeight);
            
            // 确定输出格式并写入文件
            String fmt = formatName != null ? formatName : guessFormat(srcPath);
            ImageIO.write(scaled, fmt, destFile);
        }
    }

    /**
     * 计算最佳缩放比例
     * 
     * <p>根据源图片尺寸和目标最大尺寸，计算保持宽高比的最佳缩放比例。
     * 缩放比例不会超过1.0，确保图片不会被放大。</p>
     * 
     * @param w 源图片宽度
     * @param h 源图片高度
     * @param maxW 最大宽度限制，小于等于0表示不限制
     * @param maxH 最大高度限制，小于等于0表示不限制
     * @return 最佳缩放比例（0.0-1.0）
     */
    private static double calcScale(int w, int h, int maxW, int maxH) {
        // 如果没有尺寸限制，返回原始尺寸
        if (maxW <= 0 && maxH <= 0) {
            return 1.0;
        }
        
        // 分别计算宽度和高度的缩放比例
        double sw = maxW > 0 ? (maxW * 1.0 / w) : Double.POSITIVE_INFINITY;
        double sh = maxH > 0 ? (maxH * 1.0 / h) : Double.POSITIVE_INFINITY;
        
        // 取较小的缩放比例，确保图片完全适应限制尺寸
        double s = Math.min(sw, sh);
        
        // 处理无限大的情况
        if (s == Double.POSITIVE_INFINITY) {
            return 1.0;
        }
        
        // 确保缩放比例不超过1.0（不放大图片）
        return Math.min(1.0, s);
    }

    /**
     * 缩放图片
     * 
     * <p>使用高质量的渲染算法将图片缩放到指定尺寸。
     * 支持透明通道，自动选择合适的图片类型。</p>
     * 
     * @param src 源图片
     * @param w 目标宽度
     * @param h 目标高度
     * @return 缩放后的图片
     */
    private static BufferedImage scale(BufferedImage src, int w, int h) {
        // 确定目标图片类型
        int type = src.getType();
        if (type == BufferedImage.TYPE_CUSTOM || type == 0) {
            // 对于自定义类型或未知类型，根据是否有透明通道选择合适的类型
            type = src.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        }
        
        // 创建目标图片
        BufferedImage target = new BufferedImage(w, h, type);
        Graphics2D g2 = target.createGraphics();
        
        try {
            // 设置高质量的渲染提示
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 绘制缩放后的图片
            g2.drawImage(src, 0, 0, w, h, null);
        } finally {
            // 释放图形上下文资源
            g2.dispose();
        }
        
        return target;
    }

    /**
     * 以指定质量写入JPEG图片
     * 
     * <p>使用ImageIO的ImageWriter以指定的压缩质量写入JPEG格式图片。
     * 该方法提供了对JPEG压缩质量的精确控制。</p>
     * 
     * @param img 要写入的图片
     * @param dest 目标文件
     * @param quality 压缩质量（0.0-1.0）
     * @throws Exception 当写入过程中发生异常时抛出
     */
    private static void writeJpegWithQuality(BufferedImage img, File dest, float quality) throws Exception {
        // 获取JPEG格式的图片写入器
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            throw new IllegalStateException("No JPEG writers available");
        }
        
        ImageWriter writer = writers.next();
        try (FileOutputStream fos = new FileOutputStream(dest); 
             ImageOutputStream ios = ImageIO.createImageOutputStream(fos)) {
            
            // 设置输出流
            writer.setOutput(ios);
            
            // 配置压缩参数
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            
            // 写入图片
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            // 释放写入器资源
            writer.dispose();
        }
    }

    /**
     * 限制质量值范围
     * 
     * <p>将输入的质量值限制在0.1到1.0的有效范围内。
     * 过低的压缩质量可能导致图片质量过差。</p>
     * 
     * @param q 输入质量值
     * @return 限制后的质量值（0.1-1.0）
     */
    private static float clampQuality(float q) {
        if (q <= 0) return 0.1f;
        if (q > 1) return 1.0f;
        return q;
    }

    /**
     * 根据文件路径推断图片格式
     * 
     * <p>通过分析文件扩展名来推断图片格式。
     * 如果无法识别格式，默认返回"jpg"。</p>
     * 
     * @param path 文件路径
     * @return 推断的图片格式名称
     */
    private static String guessFormat(String path) {
        String p = path.toLowerCase();
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "jpg";
        if (p.endsWith(".png")) return "png";
        if (p.endsWith(".gif")) return "gif";
        if (p.endsWith(".bmp")) return "bmp";
        return "jpg"; // 默认格式
    }
}


