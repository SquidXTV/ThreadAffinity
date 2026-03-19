package me.squidxtv.affinity.util;

public enum Platform {
    WINDOWS,
    LINUX,
    OTHER;

    public static Platform current() {
        return switch(System.getProperty("os.name").toLowerCase()) {
            case String name when name.startsWith("windows") -> WINDOWS;
            case String name when name.startsWith("linux") -> LINUX;
            default -> OTHER;
        };
    }

}
