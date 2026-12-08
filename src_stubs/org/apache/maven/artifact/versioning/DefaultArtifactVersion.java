package org.apache.maven.artifact.versioning;

import java.util.ArrayList;
import java.util.List;

/**
 * 简化版版本号：按 "." 切分，数字段按数值比较，非数字段按字符串比较。
 */
public class DefaultArtifactVersion implements ArtifactVersion {
    private final String version;
    private final List<Object> segments;

    public DefaultArtifactVersion(String version) {
        this.version = version == null ? "" : version.trim();
        this.segments = parse(this.version);
    }

    private static List<Object> parse(String value) {
        List<Object> result = new ArrayList<>();
        for (String part : value.split("[.\\-+]")) {
            if (part.isEmpty()) {
                continue;
            }
            if (part.chars().allMatch(Character::isDigit)) {
                try {
                    result.add(Long.parseLong(part));
                    continue;
                } catch (NumberFormatException ignored) {
                }
            }
            result.add(part);
        }
        return result;
    }

    @Override
    public int compareTo(ArtifactVersion other) {
        List<Object> otherSegments = other instanceof DefaultArtifactVersion dav ? dav.segments : parse(other.toString());
        int max = Math.max(segments.size(), otherSegments.size());
        for (int i = 0; i < max; i++) {
            Object a = i < segments.size() ? segments.get(i) : Long.valueOf(0);
            Object b = i < otherSegments.size() ? otherSegments.get(i) : Long.valueOf(0);
            int cmp;
            if (a instanceof Long la && b instanceof Long lb) {
                cmp = Long.compare(la, lb);
            } else {
                cmp = String.valueOf(a).compareTo(String.valueOf(b));
            }
            if (cmp != 0) {
                return cmp;
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return version;
    }
}
