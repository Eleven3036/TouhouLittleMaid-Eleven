package org.lwjgl.util.tinyfd;

import org.lwjgl.PointerBuffer;

public final class TinyFileDialogs {
    private TinyFileDialogs() {
    }

    public static String tinyfd_saveFileDialog(CharSequence title, CharSequence defaultPathAndFile,
                                               PointerBuffer filterPatterns, CharSequence singleFilterDescription) {
        return null;
    }

    public static String tinyfd_openFileDialog(CharSequence title, CharSequence defaultPathAndFile,
                                               PointerBuffer filterPatterns, CharSequence singleFilterDescription,
                                               boolean allowMultipleSelects) {
        return null;
    }

    public static String tinyfd_selectFolderDialog(CharSequence title, CharSequence defaultPath) {
        return null;
    }

    public static void tinyfd_messageBox(CharSequence title, CharSequence message, CharSequence dialogType,
                                         CharSequence iconType, boolean defaultButton) {
    }
}
