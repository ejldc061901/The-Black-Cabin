package com.blackcabin.service.storage;

import com.blackcabin.config.AppProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "blackcabin.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private final ImageValidator validator;
    private final Path root;

    public LocalFileStorageService(ImageValidator validator, AppProperties properties) {
        this.validator = validator;
        this.root = Paths.get(properties.storage().localDir()).toAbsolutePath().normalize();
    }

    @Override
    public StoredFile store(MultipartFile file) {
        ImageValidator.ValidatedImage image = validator.validate(file);
        try {
            Files.createDirectories(root);
            String filename = UUID.randomUUID() + "." + image.extension();
            Path target = root.resolve(filename).normalize();
            if (!target.startsWith(root)) {
                throw new IllegalArgumentException("Invalid upload path.");
            }
            Files.write(target, image.bytes());
            return new StoredFile("/uploads/" + filename, target.toString());
        } catch (IOException e) {
            throw new IllegalStateException("The image could not be saved.", e);
        }
    }
}
