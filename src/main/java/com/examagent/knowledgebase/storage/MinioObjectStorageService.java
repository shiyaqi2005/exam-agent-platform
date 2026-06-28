package com.examagent.knowledgebase.storage;

import com.examagent.common.exception.ServiceUnavailableException;
import com.examagent.knowledgebase.config.DocumentProcessingProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.stereotype.Service;

@Service
public class MinioObjectStorageService implements ObjectStorageService {

    private final MinioClient minioClient;
    private final ObjectStorageProperties properties;
    private final DocumentProcessingProperties documentProcessingProperties;

    public MinioObjectStorageService(MinioClient minioClient,
                                     ObjectStorageProperties properties,
                                     DocumentProcessingProperties documentProcessingProperties) {
        this.minioClient = minioClient;
        this.properties = properties;
        this.documentProcessingProperties = documentProcessingProperties;
    }

    @Override
    public StoredObject store(InputStream inputStream, long size, String mediaType, String objectKey) {
        ensureBucketExists();
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(properties.bucket())
                            .object(objectKey)
                            .stream(inputStream, size, -1)
                            .contentType(mediaType)
                            .build()
            );
            return new StoredObject(properties.bucket(), objectKey);
        } catch (Exception exception) {
            throw new ServiceUnavailableException("knowledgebase", "Failed to store object in MinIO: " + exception.getMessage());
        }
    }

    @Override
    public StoredObject store(byte[] bytes, String mediaType, String objectKey) {
        return store(new ByteArrayInputStream(bytes), bytes.length, mediaType, objectKey);
    }

    @Override
    public Path downloadToTempFile(String bucket, String objectKey, String suggestedFileName) {
        try {
            Path tempDir = Path.of(documentProcessingProperties.tempDir());
            Files.createDirectories(tempDir);
            Path tempFile = Files.createTempFile(tempDir, "parse-", "-" + sanitizeFileName(suggestedFileName));
            try (var objectStream = minioClient.getObject(
                    GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
                Files.copy(objectStream, tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return tempFile;
        } catch (Exception exception) {
            throw new ServiceUnavailableException("knowledgebase", "Failed to download object from MinIO: " + exception.getMessage());
        }
    }

    private void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(properties.bucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(properties.bucket()).build());
            }
        } catch (Exception exception) {
            throw new ServiceUnavailableException("knowledgebase", "Failed to ensure MinIO bucket exists: " + exception.getMessage());
        }
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
