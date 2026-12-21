package edu.campus.helpdesk.service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** The allowed attachment types, with the bytes that a genuine file of each type starts with (REQ-16). */
enum FileType {
    PDF("application/pdf", List.of(".pdf"), '%', 'P', 'D', 'F', '-'),
    PNG("image/png", List.of(".png"), 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A),
    JPG("image/jpeg", List.of(".jpg", ".jpeg"), 0xFF, 0xD8, 0xFF);

    private final String contentType;
    private final List<String> extensions;
    private final int[] signature;

    FileType(String contentType, List<String> extensions, int... signature) {
        this.contentType = contentType;
        this.extensions = extensions;
        this.signature = signature;
    }

    String contentType() {
        return contentType;
    }

    /** Finds the type whose extension and content both match. */
    static Optional<FileType> of(String fileName, byte[] content) {
        String name = fileName.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(type -> type.extensions.stream().anyMatch(name::endsWith))
                .filter(type -> type.matches(content))
                .findFirst();
    }

    private boolean matches(byte[] content) {
        if (content.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((content[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
