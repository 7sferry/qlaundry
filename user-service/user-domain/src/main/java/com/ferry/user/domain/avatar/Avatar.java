package com.ferry.user.domain.avatar;

import com.ferry.user.domain.common.exception.InvalidUserStateException;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record Avatar(
	String id,
	String ownerId,
	String objectKey,
	String versionId,
	Integer version,
	boolean deleted,
	Instant createdAt,
	String createdBy,
	Instant updatedAt,
	String updatedBy){
	public Avatar{
		if(ownerId == null || objectKey == null){
			throw new InvalidUserStateException("Avatar owner and object key must not be null");
		}
	}

	public static Avatar upload(String ownerId, AvatarKey objectKey, String versionId, String createdBy){
		Instant now = Instant.now();
		return new Avatar(null, ownerId, objectKey.value(), versionId, null, false, now, createdBy, now, createdBy);
	}

}
