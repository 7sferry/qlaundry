package com.ferry.user.webservice.staff.avatar.uploadurl;

import com.ferry.user.core.staff.avatar.uploadurl.StaffAvatarUploadUrlPresenter;
import com.ferry.user.core.staff.avatar.uploadurl.StaffAvatarUploadUrlResponse;
import com.ferry.user.domain.avatar.AvatarUpload;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffAvatarUploadUrlPresenter implements StaffAvatarUploadUrlPresenter{
	private ResponseEntity<StaffAvatarUploadUrlRestResponse> responseEntity;

	@Override
	public void present(StaffAvatarUploadUrlResponse response){
		AvatarUpload upload = response.upload();
		responseEntity = ResponseEntity.ok(new StaffAvatarUploadUrlRestResponse(upload.objectKey(), upload.url(),
				upload.headers(), upload.expiresAt().toEpochMilli()));
	}

}
