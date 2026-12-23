package org.tkit.onecx.ai.provider.runtime.services.provider;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import jakarta.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class ProviderCredentialResolver {

    private static final Pattern REFERENCE = Pattern.compile("credential://provider/([A-Za-z0-9_-]+)/api-key");

    @ConfigProperty(name = "onecx.ai.provider.credentials.directory", defaultValue = "/var/run/onecx/credentials")
    String directory;

    public String resolve(String reference) {
        var matcher = REFERENCE.matcher(reference == null ? "" : reference);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid provider credential reference");
        }
        try {
            String value = Files.readString(Path.of(directory, matcher.group(1), "api-key"));
            if (value.isBlank()) {
                throw new IllegalArgumentException("Provider credential is blank");
            }
            return value;
        } catch (IOException e) {
            throw new IllegalArgumentException("Provider credential is unavailable");
        }
    }

    public boolean isAvailable(String reference) {
        try {
            resolve(reference);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
