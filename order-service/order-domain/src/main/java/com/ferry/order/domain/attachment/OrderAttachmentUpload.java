package com.ferry.order.domain.attachment;

import java.time.Instant;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachmentUpload(String objectKey, String url, Map<String, String> headers, Instant expiresAt){
	public OrderAttachmentUpload{
		headers = headers == null ? Map.of() : Map.copyOf(headers);
	}
}
