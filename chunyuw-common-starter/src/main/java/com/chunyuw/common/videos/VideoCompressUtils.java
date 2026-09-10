package com.chunyuw.common.videos;

import java.io.File;
import java.io.IOException;

public class VideoCompressUtils {

    /**
     * 使用本地已安装的 ffmpeg 压缩视频
     *
     * @param input  输入视频文件
     * @param output 输出视频文件
     * @param crf    质量因子(0-51，建议 18-28)
     * @param preset 速度预设(ultrafast, superfast, veryfast, faster, fast, medium, slow, slower, veryslow)
     */
    public static void compressWithFfmpeg(File input, File output, int crf, String preset) throws IOException, InterruptedException {
        if (preset == null || preset.isEmpty()) preset = "medium";
        String[] cmd = new String[]{
                "ffmpeg", "-y",
                "-i", input.getAbsolutePath(),
                "-vcodec", "libx264",
                "-crf", String.valueOf(crf),
                "-preset", preset,
                "-acodec", "aac",
                output.getAbsolutePath()
        };
        Process process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        int exit = process.waitFor();
        if (exit != 0) {
            throw new IOException("ffmpeg exit code: " + exit);
        }
    }
}


