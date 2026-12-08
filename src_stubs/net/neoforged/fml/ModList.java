package net.neoforged.fml;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import com.github.tartaricacid.touhoulittlemaid.fabric.PortModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

public class ModList {
    private static final ModList INSTANCE = new ModList();

    public static ModList get() {
        return INSTANCE;
    }

    public boolean isLoaded(String modId) {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
    }

    public List<IModInfo> getMods() {
        return Collections.emptyList();
    }

    public PortModFileInfo getModFileById(String modId) {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(modId)
                .map(container -> new PortModFileInfo(null, container.getMetadata().getVersion().getFriendlyString()))
                .orElse(null);
    }

    public Optional<ModContainer> getModContainerById(String modId) {
        return Optional.empty();
    }

    public List<ModFileScanData> getAllScanData() {
        return new ArrayList<>();
    }
}
