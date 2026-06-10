package com.aurevita.api.storage;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.storage")
@Getter
@Setter
public class StorageProperties {

    private String endpoint = "http://localhost:9000";
    private String bucket = "presence-media";
    private String accessKey = "minioadmin";
    private String secretKey = "minioadmin";
    private String publicBaseUrl = "http://localhost:9000/presence-media";
}
