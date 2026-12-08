package net.neoforged.neoforgespi.locating;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.BiConsumer;

public interface IModFile {
    String getModId();

    default IModFileContents getContents() {
        return (path, visitor) -> {
        };
    }

    interface IModFileContents {
        void visitContent(String path, BiConsumer<String, Resource> visitor);

        interface Resource {
            InputStream open() throws IOException;
        }
    }
}
