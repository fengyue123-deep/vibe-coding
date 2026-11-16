package com.smart.campus.admin.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 视频 / 图片媒体处理工具类
 * 封装 ffmpeg / ffprobe 命令，负责视频切片（HLS + ts）、封面截图（图片）与时长识别。
 * 纯静态工具类，不依赖 Spring 容器，命令可执行文件路径由调用方传入。
 */
public final class MediaUtils {

    private static final Logger logger = LoggerFactory.getLogger(MediaUtils.class);

    /**
     * 转码超时时间（分钟）
     */
    private static final long TRANSCODE_TIMEOUT_MINUTES = 60;

    /**
     * 识别时长超时时间（分钟）
     */
    private static final long PROBE_TIMEOUT_MINUTES = 5;

    /**
     * 命令输出最多保留的字符数
     */
    private static final int MAX_OUTPUT_LENGTH = 16 * 1024;

    /**
     * 异常时回显的输出尾部长度
     */
    private static final int TAIL_LENGTH = 1000;

    private MediaUtils() {
    }

    /**
     * 识别媒体时长（秒），识别失败返回 0
     */
    public static int probeDuration(String ffprobePath, Path mediaFile) {
        List<String> command = new ArrayList<>();
        command.add(ffprobePath);
        command.add("-v");
        command.add("error");
        command.add("-show_entries");
        command.add("format=duration");
        command.add("-of");
        command.add("default=noprint_wrappers=1:nokey=1");
        command.add(mediaFile.toAbsolutePath().toString());
        try {
            String output = execute(command, PROBE_TIMEOUT_MINUTES);
            String value = output.trim();
            if (value.isEmpty()) {
                return 0;
            }
            return (int) Math.round(Double.parseDouble(value));
        } catch (Exception e) {
            logger.warn("媒体时长识别失败：{}", mediaFile, e);
            return 0;
        }
    }

    /**
     * 生成视频封面图片：优先截取第 1 秒，短视频回退到第 0 秒
     */
    public static void generateCover(String ffmpegPath, Path videoFile, Path coverFile) throws IOException {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-y");
        command.add("-ss");
        command.add("00:00:01");
        command.add("-i");
        command.add(videoFile.toAbsolutePath().toString());
        command.add("-frames:v");
        command.add("1");
        command.add("-q:v");
        command.add("2");
        command.add(coverFile.toAbsolutePath().toString());
        try {
            execute(command, TRANSCODE_TIMEOUT_MINUTES);
            return;
        } catch (IOException e) {
            logger.warn("封面截取第 1 秒失败，回退到第 0 秒：{}", videoFile);
        }

        List<String> fallback = new ArrayList<>(command);
        fallback.set(fallback.indexOf("00:00:01"), "00:00:00");
        execute(fallback, TRANSCODE_TIMEOUT_MINUTES);
    }

    /**
     * 将视频切割为 HLS（m3u8 + ts）。优先流复制，失败后回退到转码。
     */
    public static void generateHls(String ffmpegPath, Path videoFile, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);
        Path indexFile = outputDir.resolve("index.m3u8");
        String segmentPattern = outputDir.resolve("segment_%05d.ts").toAbsolutePath().toString();

        List<String> copyCommand = new ArrayList<>();
        copyCommand.add(ffmpegPath);
        copyCommand.add("-y");
        copyCommand.add("-i");
        copyCommand.add(videoFile.toAbsolutePath().toString());
        copyCommand.add("-codec");
        copyCommand.add("copy");
        copyCommand.add("-start_number");
        copyCommand.add("0");
        copyCommand.add("-hls_time");
        copyCommand.add("6");
        copyCommand.add("-hls_list_size");
        copyCommand.add("0");
        copyCommand.add("-hls_segment_filename");
        copyCommand.add(segmentPattern);
        copyCommand.add(indexFile.toAbsolutePath().toString());
        try {
            execute(copyCommand, TRANSCODE_TIMEOUT_MINUTES);
            return;
        } catch (IOException e) {
            logger.warn("HLS 流复制失败，回退到转码输出：{}", videoFile);
        }

        List<String> transcodeCommand = new ArrayList<>();
        transcodeCommand.add(ffmpegPath);
        transcodeCommand.add("-y");
        transcodeCommand.add("-i");
        transcodeCommand.add(videoFile.toAbsolutePath().toString());
        transcodeCommand.add("-c:v");
        transcodeCommand.add("libx264");
        transcodeCommand.add("-preset");
        transcodeCommand.add("veryfast");
        transcodeCommand.add("-crf");
        transcodeCommand.add("23");
        transcodeCommand.add("-c:a");
        transcodeCommand.add("aac");
        transcodeCommand.add("-b:a");
        transcodeCommand.add("128k");
        transcodeCommand.add("-start_number");
        transcodeCommand.add("0");
        transcodeCommand.add("-hls_time");
        transcodeCommand.add("6");
        transcodeCommand.add("-hls_list_size");
        transcodeCommand.add("0");
        transcodeCommand.add("-hls_segment_filename");
        transcodeCommand.add(segmentPattern);
        transcodeCommand.add(indexFile.toAbsolutePath().toString());
        execute(transcodeCommand, TRANSCODE_TIMEOUT_MINUTES);
    }

    /**
     * 执行命令：后台线程持续读取输出防止缓冲区阻塞，主线程按超时时间等待，非 0 退出码或超时抛异常
     */
    private static String execute(List<String> command, long timeoutMinutes) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        StringBuilder output = new StringBuilder();
        Thread readerThread = new Thread(() -> readOutput(process, output), "media-output-reader");
        readerThread.setDaemon(true);
        readerThread.start();

        boolean finished;
        try {
            finished = process.waitFor(timeoutMinutes, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            throw new IOException("命令执行被中断", e);
        }
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("命令执行超时：" + command.get(0));
        }
        try {
            readerThread.join(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (process.exitValue() != 0) {
            throw new IOException("命令执行失败（exit=" + process.exitValue() + "）：" + tail(output.toString()));
        }
        return output.toString();
    }

    private static void readOutput(Process process, StringBuilder output) {
        try (InputStream inputStream = process.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (output) {
                    if (output.length() < MAX_OUTPUT_LENGTH) {
                        output.append(line).append('\n');
                    }
                }
            }
        } catch (IOException ignored) {
            // 进程被强制终止时读取流会抛异常，忽略即可
        }
    }

    private static String tail(String output) {
        if (output == null || output.isEmpty()) {
            return "无输出";
        }
        return output.length() <= TAIL_LENGTH ? output : output.substring(output.length() - TAIL_LENGTH);
    }
}
