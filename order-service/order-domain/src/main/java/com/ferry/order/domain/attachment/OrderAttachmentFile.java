package com.ferry.order.domain.attachment;

import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachmentFile(String contentType, long contentLength){
	public static final String CONTENT_TYPE = "image/webp";
	public static final String EXTENSION = ".webp";
	public static final long MAX_BYTES = 400 * 1024;

	public OrderAttachmentFile{
		if(!CONTENT_TYPE.equals(contentType)){
			throw new InvalidOrderAttachmentException("Photo must be a WebP image");
		}
		if(contentLength < 1 || contentLength > MAX_BYTES){
			throw new InvalidOrderAttachmentException("Photo must be between 1 byte and " + MAX_BYTES / 1024 + " KB");
		}
	}

}
