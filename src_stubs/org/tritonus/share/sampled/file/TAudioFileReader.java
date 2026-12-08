package org.tritonus.share.sampled.file;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.spi.AudioFileReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * Port stub: mp3spi 依赖的 tritonus 运行时类未随依赖提供，仅用于编译。
 */
public abstract class TAudioFileReader extends AudioFileReader {
    protected TAudioFileReader(int readLimit, boolean markSupported) {
    }

    protected TAudioFileReader(int readLimit) {
        this(readLimit, false);
    }

    protected TAudioFileReader() {
        this(1024, false);
    }

    @Override
    public AudioFileFormat getAudioFileFormat(InputStream stream) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }

    @Override
    public AudioFileFormat getAudioFileFormat(URL url) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }

    @Override
    public AudioFileFormat getAudioFileFormat(File file) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }

    @Override
    public AudioInputStream getAudioInputStream(InputStream stream) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }

    @Override
    public AudioInputStream getAudioInputStream(URL url) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }

    @Override
    public AudioInputStream getAudioInputStream(File file) throws UnsupportedAudioFileException, IOException {
        throw new UnsupportedAudioFileException("stub");
    }
}
