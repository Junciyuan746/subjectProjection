package com.subjectprojection.library.common;

import java.util.UUID;

public final class IdGenerator {
    private IdGenerator() {}

    public static String create(String prefix) {
        return prefix + "_" + UUID.randomUUID();
    }
}
