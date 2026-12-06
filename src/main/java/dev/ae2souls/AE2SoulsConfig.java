package dev.ae2souls;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AE2SoulsConfig {
    public static final ModConfigSpec SERVER_SPEC;
    private static final ModConfigSpec.IntValue SOULS_PER_BYTE;
    private static final ModConfigSpec.IntValue SOULS_PER_OPERATION;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("souls");

        SOULS_PER_BYTE = builder
                .comment(
                        "Number of souls stored per byte in ME Soul Storage Cells.",
                        "Default: 8 (1k cell stores 8,128 souls, ~6 Soul Laser Base buffers).")
                .defineInRange("soulsPerByte", SoulConstants.DEFAULT_SOULS_PER_BYTE, 1, 1024);

        SOULS_PER_OPERATION = builder
                .comment(
                        "Maximum number of souls transferred per AE2 bus operation.",
                        "Default: 4 (matches IF: Souls Soul Pipe throughput and single Soul Surge buffer).")
                .defineInRange("soulsPerOperation", SoulConstants.DEFAULT_SOULS_PER_OPERATION, 1, 1024);

        builder.pop();
        SERVER_SPEC = builder.build();
    }

    private AE2SoulsConfig() {
    }

    public static int getSoulsPerByte() {
        return SERVER_SPEC.isLoaded() ? SOULS_PER_BYTE.get() : SoulConstants.DEFAULT_SOULS_PER_BYTE;
    }

    public static int getSoulsPerOperation() {
        return SERVER_SPEC.isLoaded() ? SOULS_PER_OPERATION.get() : SoulConstants.DEFAULT_SOULS_PER_OPERATION;
    }
}
