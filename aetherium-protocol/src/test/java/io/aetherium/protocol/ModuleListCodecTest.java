package io.aetherium.protocol;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModuleListCodecTest {
    @Test
    void roundTripsNamespacedModuleDescriptors() throws IOException {
        List<ModuleInfo> expected = List.of(
                new ModuleInfo("aetherium:visuals", "0.38.0"),
                new ModuleInfo("aetherium:entities", "0.5.0"));
        assertEquals(expected, ModuleListCodec.decode(ModuleListCodec.encode(expected)));
    }

    @Test
    void rejectsDuplicateModuleIds() throws IOException {
        byte[] duplicate = ModuleListCodec.encode(List.of(
                new ModuleInfo("aetherium:visuals", "0.38.0"),
                new ModuleInfo("aetherium:3d", "0.2.1")));
        // Re-encode an explicit duplicate through the decoder's wire representation.
        byte[] first = ModuleListCodec.encode(List.of(new ModuleInfo("aetherium:visuals", "0.38.0")));
        byte[] malformed = new byte[first.length * 2 - 1];
        malformed[0] = 2;
        System.arraycopy(first, 1, malformed, 1, first.length - 1);
        System.arraycopy(first, 1, malformed, first.length, first.length - 1);
        assertThrows(IOException.class, () -> ModuleListCodec.decode(malformed));
        assertNotNull(duplicate);
    }

    @Test
    void rejectsTrailingBytesAndInvalidVersions() throws IOException {
        byte[] encoded = ModuleListCodec.encode(List.of(new ModuleInfo("aetherium:motd", "0.5.0")));
        byte[] trailing = java.util.Arrays.copyOf(encoded, encoded.length + 1);
        assertThrows(IOException.class, () -> ModuleListCodec.decode(trailing));
        assertThrows(IllegalArgumentException.class, () -> new ModuleInfo("aetherium:motd", "latest"));
    }

    @Test
    void rejectsMoreThanTheSupportedModuleCount() {
        List<ModuleInfo> modules = java.util.stream.IntStream.range(0, ModuleListCodec.MAX_MODULES + 1)
                .mapToObj(i -> new ModuleInfo("aetherium:module_" + i, "1.0.0"))
                .toList();
        assertThrows(IOException.class, () -> ModuleListCodec.encode(modules));
    }
}
