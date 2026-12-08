package org.tritonus.share.sampled;

import javax.sound.sampled.AudioFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Port stub: mp3spi 依赖的 tritonus 运行时类未随依赖提供，仅用于编译。
 */
public class Encodings {
    private static final Map<String, AudioFormat.Encoding> CACHE = new HashMap<>();

    public static AudioFormat.Encoding getEncoding(String name) {
        return CACHE.computeIfAbsent(name, AudioFormat.Encoding::new);
    }
}
