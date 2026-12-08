package com.github.tartaricacid.touhoulittlemaid.fabric;

import net.neoforged.neoforgespi.locating.IModFile;

/**
 * 模组文件信息，替代原先位于 net.neoforged.fml.loading.moddiscovery 的兼容类，
 * 避免在模组 jar 中暴露 net/neoforged/fml/loading 包。
 */
public class PortModFileInfo {
    private final IModFile file;
    private final String versionString;

    public PortModFileInfo(IModFile file, String versionString) {
        this.file = file;
        this.versionString = versionString;
    }

    public IModFile getFile() {
        return file;
    }

    public String versionString() {
        return versionString;
    }
}
