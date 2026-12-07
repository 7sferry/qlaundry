package com.ferry.user.webservice.tenant.avatar.uploadurl;

import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record TenantAvatarUploadUrlRestResponse(String objectKey, String uploadUrl, Map<String, String> headers,
                                              long expiresAt){
}
