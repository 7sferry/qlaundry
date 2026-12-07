package com.ferry.order.webservice.order.attachment.uploadurl;

import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachmentUploadUrlRestResponse(String objectKey, String uploadUrl, Map<String, String> headers,
                                                   long expiresAt){
}
