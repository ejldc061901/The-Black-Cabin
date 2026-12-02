package com.blackcabin.service.storage;

import com.blackcabin.config.AppProperties;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "blackcabin.storage.provider", havingValue = "supabase")
public class SupabaseStorageService implements FileStorageService {

    private final ImageValidator validator;
    private final AppProperties.Storage config;
    private final RestClient client;

    public SupabaseStorageService(ImageValidator validator, AppProperties properties) {
        this.validator = validator;
        this.config = properties.storage();
        String base = config.supabaseUrl();
        RestClient.Builder builder = RestClient.builder();
        if (base != null && !base.isBlank()) {
            builder.baseUrl(base);
        }
        this.client = builder.build();
    }

    @Override
    public StoredFile store(MultipartFile file) {
        if (config.supabaseUrl() == null || config.supabaseUrl().isBlank()
                || config.supabaseServiceKey() == null || config.supabaseServiceKey().isBlank()) {
            throw new IllegalStateException("Supabase Storage is not configured.");
        }
        ImageValidator.ValidatedImage image = validator.validate(file);
        String filename = UUID.randomUUID() + "." + image.extension();
        String objectPath = config.bucket() + "/" + filename;
        try {
            client.put()
                    .uri("/storage/v1/object/" + objectPath)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.supabaseServiceKey())
                    .header("x-upsert", "false")
                    .contentType(MediaType.parseMediaType(image.contentType()))
                    .body(image.bytes())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new IllegalStateException("The image could not be uploaded.", e);
        }
        String publicUrl = config.supabaseUrl() + "/storage/v1/object/public/" + objectPath;
        return new StoredFile(publicUrl, objectPath);
    }
}
