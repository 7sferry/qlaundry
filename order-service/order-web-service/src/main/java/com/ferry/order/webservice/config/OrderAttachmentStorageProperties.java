package com.ferry.order.webservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ConfigurationProperties("app.storage.b2")
public record OrderAttachmentStorageProperties(
	String endpoint,
	String region,
	String bucket,
	String keyId,
	String applicationKey,
	Duration uploadTtl,
	Duration downloadTtl){
}
