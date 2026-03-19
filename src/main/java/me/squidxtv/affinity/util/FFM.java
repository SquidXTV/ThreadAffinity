package me.squidxtv.affinity.util;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.util.Optional;

public class FFM {

    private FFM() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated.");
    }

    private static final Linker LINKER = Linker.nativeLinker();

    public static Optional<SymbolLookup> lookup(String name) {
        try {
            return java.util.Optional.of(SymbolLookup.libraryLookup(name, Arena.global()));
        } catch (IllegalArgumentException _) {
            return java.util.Optional.empty();
        }
    }

    public static Optional<MethodHandle> method(SymbolLookup lib, String symbol, FunctionDescriptor descriptor) {
        try {
            return lib.find(symbol).map(segment -> LINKER.downcallHandle(segment, descriptor));
        } catch (IllegalArgumentException _) {
            return Optional.empty();
        }
    }

}
