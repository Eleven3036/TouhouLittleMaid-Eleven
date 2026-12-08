package net.neoforged.neoforgespi.language;

import java.util.Collections;
import java.util.Set;

public class ModFileScanData {
    public Set<AnnotationData> getAnnotations() {
        return Collections.emptySet();
    }

    public static final class AnnotationData {
        private final org.objectweb.asm.Type annotationType;
        private final org.objectweb.asm.Type clazz;

        public AnnotationData(org.objectweb.asm.Type annotationType, org.objectweb.asm.Type clazz) {
            this.annotationType = annotationType;
            this.clazz = clazz;
        }

        public org.objectweb.asm.Type annotationType() {
            return annotationType;
        }

        public org.objectweb.asm.Type clazz() {
            return clazz;
        }
    }
}
