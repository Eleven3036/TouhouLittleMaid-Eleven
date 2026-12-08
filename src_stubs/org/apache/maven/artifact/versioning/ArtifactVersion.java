package org.apache.maven.artifact.versioning;

/**
 * 兼容层：NeoForge 运行期自带 maven-artifact，Fabric 下没有。
 * 仅实现本项目用到的版本比较能力。
 */
public interface ArtifactVersion extends Comparable<ArtifactVersion> {
    String toString();
}
