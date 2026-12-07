package com.ferry.analytics.webservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ConfigurationProperties("app.storage.b2")
public record OrderExportStorageProperties(
	String endpoint,
	String region,
	String bucket,
	String keyId,
	String applicationKey,
	Duration downloadTtl){
}
