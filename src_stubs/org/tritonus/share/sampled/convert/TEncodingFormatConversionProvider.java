package org.tritonus.share.sampled.convert;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.spi.FormatConversionProvider;
import java.util.ArrayList;
import java.util.List;

/**
 * Port stub: mp3spi 依赖的 tritonus 运行时类未随依赖提供，仅用于编译。
 */
public class TEncodingFormatConversionProvider extends FormatConversionProvider {
    private final List<AudioFormat> sourceFormats;
    private final List<AudioFormat> targetFormats;

    public TEncodingFormatConversionProvider(List<AudioFormat> sourceFormats, List<AudioFormat> targetFormats) {
        this.sourceFormats = new ArrayList<>(sourceFormats);
        this.targetFormats = new ArrayList<>(targetFormats);
    }

    private static AudioFormat.Encoding[] encodings(List<AudioFormat> formats) {
        return formats.stream().map(AudioFormat::getEncoding).distinct().toArray(AudioFormat.Encoding[]::new);
    }

    @Override
    public AudioFormat.Encoding[] getSourceEncodings() {
        return encodings(sourceFormats);
    }

    @Override
    public AudioFormat.Encoding[] getTargetEncodings() {
        return encodings(targetFormats);
    }

    @Override
    public AudioFormat.Encoding[] getTargetEncodings(AudioFormat sourceFormat) {
        return encodings(targetFormats);
    }

    @Override
    public AudioFormat[] getTargetFormats(AudioFormat.Encoding targetEncoding, AudioFormat sourceFormat) {
        return targetFormats.stream()
                .filter(format -> format.getEncoding().equals(targetEncoding))
                .toArray(AudioFormat[]::new);
    }

    @Override
    public AudioInputStream getAudioInputStream(AudioFormat.Encoding targetEncoding, AudioInputStream sourceStream) {
        throw new IllegalArgumentException("Unsupported conversion");
    }

    @Override
    public AudioInputStream getAudioInputStream(AudioFormat targetFormat, AudioInputStream sourceStream) {
        throw new IllegalArgumentException("Unsupported conversion");
    }

    @Override
    public boolean isConversionSupported(AudioFormat targetFormat, AudioFormat sourceFormat) {
        return true;
    }
}
