package com.ferry.user.domain.avatar;

import com.ferry.user.domain.common.exception.InvalidAvatarException;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record AvatarFile(String contentType, long contentLength){
	public static final String CONTENT_TYPE = "image/webp";
	public static final String EXTENSION = ".webp";
	public static final long MAX_BYTES = 200 * 1024;

	public AvatarFile{
		if(!CONTENT_TYPE.equals(contentType)){
			throw new InvalidAvatarException("Avatar must be a WebP image");
		}
		if(contentLength < 1 || contentLength > MAX_BYTES){
			throw new InvalidAvatarException("Avatar must be between 1 byte and " + MAX_BYTES / 1024 + " KB");
		}
	}

}
