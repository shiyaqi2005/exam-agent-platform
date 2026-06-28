package com.examagent.knowledgebase.storage;

import java.io.InputStream;
import java.nio.file.Path;

public interface ObjectStorageService {

    StoredObject store(InputStream inputStream, long size, String mediaType, String objectKey);

    StoredObject store(byte[] bytes, String mediaType, String objectKey);

    Path downloadToTempFile(String bucket, String objectKey, String suggestedFileName);

    record StoredObject(String bucket, String objectKey) {
    }
}
