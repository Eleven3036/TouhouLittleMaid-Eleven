package com.github.tartaricacid.touhoulittlemaid.util;

import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProgressListener;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class HttpUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    /**
     * 连接与读取超时。默认值 0 表示永久等待，网络异常时会一直卡在“下载中”
     */
    private static final int CONNECT_TIMEOUT_MILLIS = 15_000;
    private static final int READ_TIMEOUT_MILLIS = 30_000;
    private static final ThreadFactory THREAD_FACTORY = new ThreadFactoryBuilder()
            .setDaemon(true).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER))
            .setNameFormat("TLM Downloader %d").build();
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool(THREAD_FACTORY);
    private static final ListeningExecutorService DOWNLOAD_EXECUTOR = MoreExecutors.listeningDecorator(EXECUTOR_SERVICE);

    private HttpUtil() {
    }

    public static CompletableFuture<?> downloadTo(File saveFile, URL packUrl, Map<String, String> requestProperties, int maxSize, @Nullable ProgressListener listener, Proxy proxy) {
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection connection = null;
            InputStream inputStream = null;
            OutputStream outputStream = null;
            // 只有本次真的写过文件，失败时才删除，避免误删已有的有效缓存文件
            boolean wroteToFile = false;
            if (listener != null) {
                listener.progressStart(Component.translatable("resourcepack.downloading"));
                listener.progressStage(Component.translatable("resourcepack.requesting"));
            }

            try {
                byte[] bytes = new byte[4096];
                connection = (HttpURLConnection) packUrl.openConnection(proxy);
                connection.setInstanceFollowRedirects(true);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MILLIS);
                connection.setReadTimeout(READ_TIMEOUT_MILLIS);

                float requestPropertySize = requestProperties.size();
                float handledSize = 0.0F;
                for (Map.Entry<String, String> entry : requestProperties.entrySet()) {
                    connection.setRequestProperty(entry.getKey(), entry.getValue());
                    if (listener != null && requestPropertySize > 0) {
                        listener.progressStagePercentage((int) (++handledSize / requestPropertySize * 100.0F));
                    }
                }

                inputStream = connection.getInputStream();
                long contentLength = connection.getContentLengthLong();
                if (listener != null && contentLength > 0) {
                    listener.progressStage(Component.translatable("resourcepack.progress",
                            String.format(Locale.ROOT, "%.2f", contentLength / 1000.0F / 1000.0F)));
                }

                if (saveFile.exists()) {
                    long saveFileLength = saveFile.length();
                    if (contentLength >= 0 && saveFileLength == contentLength) {
                        if (listener != null) {
                            listener.stop();
                        }
                        return null;
                    }
                    LOGGER.warn("Deleting {} as it does not match what we currently have ({} vs our {}).", saveFile, contentLength, saveFileLength);
                    FileUtils.deleteQuietly(saveFile);
                } else if (saveFile.getParentFile() != null) {
                    saveFile.getParentFile().mkdirs();
                }

                if (maxSize > 0 && contentLength > maxSize) {
                    throw new IOException("Filesize is bigger than maximum allowed (file is " + contentLength + ", limit is " + maxSize + ")");
                }

                outputStream = new DataOutputStream(new FileOutputStream(saveFile));
                wroteToFile = true;
                long fileSize = 0L;
                int readSize;
                while ((readSize = inputStream.read(bytes)) >= 0) {
                    fileSize += readSize;
                    if (listener != null && contentLength > 0) {
                        listener.progressStagePercentage((int) (fileSize * 100.0F / contentLength));
                    }

                    if (maxSize > 0 && fileSize > maxSize) {
                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + fileSize + ", limit was " + maxSize + ")");
                    }

                    if (Thread.currentThread().isInterrupted()) {
                        throw new IOException("Download interrupted");
                    }

                    outputStream.write(bytes, 0, readSize);
                }

                if (listener != null) {
                    listener.stop();
                }
                return null;
            } catch (Throwable throwable) {
                LOGGER.error("Failed to download file", throwable);
                if (connection != null) {
                    try (InputStream errorStream = connection.getErrorStream()) {
                        if (errorStream != null) {
                            LOGGER.error("HTTP response error: {}", IOUtils.toString(errorStream, StandardCharsets.UTF_8));
                        }
                    } catch (IOException ioexception) {
                        LOGGER.error("Failed to read response from server");
                    }
                }

                if (listener != null) {
                    listener.stop();
                }
                if (wroteToFile) {
                    FileUtils.deleteQuietly(saveFile);
                }
                // 原实现把异常吞掉后正常返回，导致调用方的 exceptionally 永远不触发，
                // 下载失败后界面会一直停留在“下载中”。这里必须把异常抛给 CompletableFuture。
                if (throwable instanceof CompletionException completionException) {
                    throw completionException;
                }
                throw new CompletionException(throwable);
            } finally {
                IOUtils.closeQuietly(inputStream);
                IOUtils.closeQuietly(outputStream);
            }
        }, DOWNLOAD_EXECUTOR);
    }
}
