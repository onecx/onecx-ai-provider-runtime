package org.tkit.onecx.ai.provider.runtime.services.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProviderCredentialResolverTest {

    @TempDir
    Path directory;

    @Test
    void readsAndReloadsProviderFile() throws Exception {
        var resolver = new ProviderCredentialResolver();
        resolver.directory = directory.toString();
        var file = Files.createDirectories(directory.resolve("provider-1")).resolve("api-key");
        Files.writeString(file, "first");
        var ref = "credential://provider/provider-1/api-key";
        assertThat(resolver.resolve(ref)).isEqualTo("first");
        Files.writeString(file, "second");
        assertThat(resolver.resolve(ref)).isEqualTo("second");
    }

    @Test
    void rejectsInvalidMissingAndBlankCredentials() throws Exception {
        var resolver = new ProviderCredentialResolver();
        resolver.directory = directory.toString();
        assertThatThrownBy(() -> resolver.resolve("credential://provider/../api-key"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(resolver.isAvailable("credential://provider/unknown/api-key")).isFalse();
        var file = Files.createDirectories(directory.resolve("provider-1")).resolve("api-key");
        Files.writeString(file, " ");
        assertThat(resolver.isAvailable("credential://provider/provider-1/api-key")).isFalse();
    }
}
