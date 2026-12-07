package com.ferry.user.webservice.staff.avatar.uploadurl;

import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffAvatarUploadUrlRestResponse(String objectKey, String uploadUrl, Map<String, String> headers,
                                              long expiresAt){
}
