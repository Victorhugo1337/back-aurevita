package com.aurevita.api.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    /**
     * Faz upload de um arquivo e retorna a URL pública.
     */
    String upload(MultipartFile file, String folder);

    /**
     * Remove um objeto pelo objectKey.
     */
    void delete(String objectKey);

    /**
     * Retorna a URL pública para um objectKey.
     */
    String getPublicUrl(String objectKey);

    /**
     * Retorna a base URL pública (sem objectKey) para calcular chaves relativas.
     */
    default String getPublicBaseUrl() {
        return getPublicUrl("");
    }
}
