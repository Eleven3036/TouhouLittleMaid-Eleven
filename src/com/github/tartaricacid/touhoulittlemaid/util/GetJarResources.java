package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

public final class GetJarResources {
    public static void copyFolder(String sourcePath, Path targetPath) throws IOException, URISyntaxException {
        // 必须是相对路径
        if (sourcePath.startsWith("/")) {
            sourcePath = sourcePath.substring(1);
        }

        ModContainer container = FabricLoader.getInstance().getModContainer(TouhouLittleMaid.MOD_ID).orElse(null);
        if (container == null) {
            TouhouLittleMaid.LOGGER.error("Unable to locate mod container for {}", TouhouLittleMaid.MOD_ID);
            return;
        }
        Path root = container.findPath(sourcePath).orElse(null);
        if (root == null || !Files.exists(root)) {
            TouhouLittleMaid.LOGGER.error("Unable to locate resource folder {}", sourcePath);
            return;
        }
        if (!Files.isDirectory(root)) {
            return;
        }
        List<Path> files;
        try (Stream<Path> stream = Files.walk(root)) {
            files = stream.filter(Files::isRegularFile).toList();
        }
        for (Path file : files) {
            Path relativeSourcePath = root.relativize(file);
            Path target = targetPath.resolve(relativeSourcePath.toString());
            try {
                // 检查父目录是否存在，如果不存在则创建
                Path parentDir = target.getParent();
                if (parentDir != null && !Files.isDirectory(parentDir)) {
                    Files.createDirectories(parentDir);
                }
                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                TouhouLittleMaid.LOGGER.error("Failed to copy file {} to target: {}", relativeSourcePath, e.getMessage());
            } catch (Exception e) {
                TouhouLittleMaid.LOGGER.error("Unexpected error during file copy: {}", e.getMessage());
            }
        }
    }
}
