package org.apache.maven.artifact.versioning;

/**
 * 简化版版本区间：支持 [1.0]、[1.0,2.0)、[1.0,)、(,2.0] 等常见写法。
 */
public class VersionRange {
    private final ArtifactVersion lower;
    private final boolean lowerInclusive;
    private final ArtifactVersion upper;
    private final boolean upperInclusive;

    private VersionRange(ArtifactVersion lower, boolean lowerInclusive, ArtifactVersion upper, boolean upperInclusive) {
        this.lower = lower;
        this.lowerInclusive = lowerInclusive;
        this.upper = upper;
        this.upperInclusive = upperInclusive;
    }

    public static VersionRange createFromVersionSpec(String spec) throws InvalidVersionSpecificationException {
        if (spec == null) {
            throw new InvalidVersionSpecificationException("null version spec");
        }
        String value = spec.trim();
        if (value.length() < 2) {
            throw new InvalidVersionSpecificationException("invalid version spec: " + spec);
        }
        char first = value.charAt(0);
        char last = value.charAt(value.length() - 1);
        if ((first != '[' && first != '(') || (last != ']' && last != ')')) {
            throw new InvalidVersionSpecificationException("invalid version spec: " + spec);
        }
        boolean lowerInclusive = first == '[';
        boolean upperInclusive = last == ']';
        String body = value.substring(1, value.length() - 1);
        int comma = body.indexOf(',');
        if (comma < 0) {
            ArtifactVersion exact = new DefaultArtifactVersion(body);
            return new VersionRange(exact, true, exact, true);
        }
        String lowerText = body.substring(0, comma).trim();
        String upperText = body.substring(comma + 1).trim();
        ArtifactVersion lower = lowerText.isEmpty() ? null : new DefaultArtifactVersion(lowerText);
        ArtifactVersion upper = upperText.isEmpty() ? null : new DefaultArtifactVersion(upperText);
        return new VersionRange(lower, lowerInclusive, upper, upperInclusive);
    }

    public boolean containsVersion(ArtifactVersion version) {
        if (lower != null) {
            int cmp = version.compareTo(lower);
            if (cmp < 0 || (cmp == 0 && !lowerInclusive)) {
                return false;
            }
        }
        if (upper != null) {
            int cmp = version.compareTo(upper);
            if (cmp > 0 || (cmp == 0 && !upperInclusive)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return (lowerInclusive ? "[" : "(") + (lower == null ? "" : lower) + "," + (upper == null ? "" : upper) + (upperInclusive ? "]" : ")");
    }
}
