package com.ferry.user.domain.avatar;

import java.time.Instant;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record AvatarUpload(String objectKey, String url, Map<String, String> headers, Instant expiresAt){
	public AvatarUpload{
		headers = headers == null ? Map.of() : Map.copyOf(headers);
	}
}
