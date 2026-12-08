package org.tritonus.share.sampled.convert;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import java.io.IOException;

/**
 * Port stub: mp3spi 依赖的 tritonus 运行时类未随依赖提供，仅用于编译。
 */
public abstract class TAsynchronousFilteredAudioInputStream extends AudioInputStream {
    protected TAsynchronousFilteredAudioInputStream(AudioFormat format, long length) {
        super(new java.io.ByteArrayInputStream(new byte[0]), format, length);
    }

    public abstract void execute();

    @Override
    public int read() {
        return -1;
    }

    @Override
    public int read(byte[] b, int off, int len) {
        return -1;
    }

    @Override
    public long skip(long n) {
        return 0;
    }

    @Override
    public int available() {
        return 0;
    }

    @Override
    public void close() throws IOException {
    }
}
