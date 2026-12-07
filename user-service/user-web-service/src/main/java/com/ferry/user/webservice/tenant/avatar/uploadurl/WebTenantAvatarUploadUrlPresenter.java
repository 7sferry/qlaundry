package com.ferry.user.webservice.tenant.avatar.uploadurl;

import com.ferry.user.core.tenant.avatar.uploadurl.TenantAvatarUploadUrlPresenter;
import com.ferry.user.core.tenant.avatar.uploadurl.TenantAvatarUploadUrlResponse;
import com.ferry.user.domain.avatar.AvatarUpload;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebTenantAvatarUploadUrlPresenter implements TenantAvatarUploadUrlPresenter{
	private ResponseEntity<TenantAvatarUploadUrlRestResponse> responseEntity;

	@Override
	public void present(TenantAvatarUploadUrlResponse response){
		AvatarUpload upload = response.upload();
		responseEntity = ResponseEntity.ok(new TenantAvatarUploadUrlRestResponse(upload.objectKey(), upload.url(),
				upload.headers(), upload.expiresAt().toEpochMilli()));
	}

}
