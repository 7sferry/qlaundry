package com.ferry.user.domain.avatar;

import com.ferry.user.domain.common.exception.InvalidAvatarException;

import java.util.regex.Pattern;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record AvatarKey(String value){
	public static final String STAFF_FOLDER = "staff/avatar/";
	public static final String TENANT_FOLDER = "tenant/avatar/";
	private static final Pattern FILE_NAME = Pattern.compile("[0-9A-Za-z]{10,40}" + Pattern.quote(AvatarFile.EXTENSION));

	public AvatarKey{
		if(value == null || value.isBlank()){
			throw new InvalidAvatarException("Avatar object key must not be blank");
		}
	}

	public static String staffFolder(String tenantId, String staffId){
		return STAFF_FOLDER + tenantId + "/" + staffId + "/";
	}

	public static String tenantFolder(String tenantId){
		return TENANT_FOLDER + tenantId + "/";
	}

	public static AvatarKey within(String folder, String value){
		if(value == null || !value.startsWith(folder) || !FILE_NAME.matcher(value.substring(folder.length())).matches()){
			throw new InvalidAvatarException("Avatar object key does not belong to this owner");
		}
		return new AvatarKey(value);
	}

}
