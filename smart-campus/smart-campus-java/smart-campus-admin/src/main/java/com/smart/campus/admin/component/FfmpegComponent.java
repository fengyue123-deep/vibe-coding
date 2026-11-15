package com.smart.campus.admin.component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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
 * ffmpeg / ffprobe 命令封装
 * 负责视频切片（HLS + ts）、封面生成与时长识别，命令路径由配置提供。
 */
@Component
public class FfmpegComponent {

    private static final Logger logger = LoggerFactory.getLogger(FfmpegComponent.class);

    /**
     * 转码超时时间（分钟）
     */
    private static final long TRANSCODE_TIMEOUT_MINUTES = 60;

    /**
     * 识别时长超时时间（分钟）
     */
    private static final long PROBE_TIMEOUT_MINUTES = 5;

    @Value("${resource.ffmpeg-path:ffmpeg}")
    private String ffmpegPath;

    @Value("${resource.ffprobe-path:ffprobe}")
    private String ffprobePath;

    /**
     * 视频时长（秒），识别失败返回 0
     */
    public int probeDuration(Path videoFile) {
        List<String> command = new ArrayList<>();
        command.add(ffprobePath);
        command.add("-v");
        command.add("error");
        command.add("-show_entries");
        command.add("format=duration");
        command.add("-of");
        command.add("default=noprint_wrappers=1:nokey=1");
        command.add(videoFile.toAbsolutePath().toString());
        try {
            String output = runCapturing(command, PROBE_TIMEOUT_MINUTES);
            String value = output.trim();
            if (value.isEmpty()) {
                return 0;
            }
            return (int) Math.round(Double.parseDouble(value));
        } catch (Exception e) {
            logger.warn("视频时长识别失败：{}", videoFile, e);
            return 0;
        }
    }

    /**
     * 生成视频封面：优先截取第 1 秒，短视频回退到第 0 秒
     */
    public void generateCover(Path videoFile, Path coverFile) throws IOException {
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
            run(command, TRANSCODE_TIMEOUT_MINUTES);
            return;
        } catch (IOException e) {
            logger.warn("封面截取第 1 秒失败，回退到第 0 秒：{}", videoFile);
        }

        List<String> fallback = new ArrayList<>(command);
        fallback.set(fallback.indexOf("00:00:01"), "00:00:00");
        run(fallback, TRANSCODE_TIMEOUT_MINUTES);
    }

    /**
     * 将视频切割为 HLS（m3u8 + ts）。优先流复制，失败后回退到转码。
     */
    public void generateHls(Path videoFile, Path outputDir) throws IOException {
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
            run(copyCommand, TRANSCODE_TIMEOUT_MINUTES);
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
        run(transcodeCommand, TRANSCODE_TIMEOUT_MINUTES);
    }

    /**
     * 执行命令并等待结束，非 0 退出码或超时抛异常
     */
    private void run(List<String> command, long timeoutMinutes) throws IOException {
        execute(command, timeoutMinutes);
    }

    /**
     * 执行命令并返回标准输出内容
     */
    private String runCapturing(List<String> command, long timeoutMinutes) throws IOException {
        return execute(command, timeoutMinutes);
    }

    /**
     * 执行命令：后台线程持续读取输出防止缓冲区阻塞，主线程按超时时间等待
     */
    private String execute(List<String> command, long timeoutMinutes) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        StringBuilder output = new StringBuilder();
        Thread readerThread = new Thread(() -> readOutput(process, output), "ffmpeg-output-reader");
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

    private void readOutput(Process process, StringBuilder output) {
        try (InputStream inputStream = process.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (output) {
                    if (output.length() < 16 * 1024) {
                        output.append(line).append('\n');
                    }
                }
            }
        } catch (IOException ignored) {
            // 进程被强制终止时读取流会抛异常，忽略即可
        }
    }

    private String tail(String output) {
        if (output == null || output.isEmpty()) {
            return "无输出";
        }
        return output.length() <= 1000 ? output : output.substring(output.length() - 1000);
    }
}
