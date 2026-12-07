package com.ferry.user.core.tools;

import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.avatar.AvatarUpload;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface AvatarStorage{
	AvatarUpload presignUpload(String folder, AvatarFile file);

	String presignDownload(String objectKey);

	Optional<AvatarObject> find(String objectKey);

	void delete(String objectKey, String versionId);
}
