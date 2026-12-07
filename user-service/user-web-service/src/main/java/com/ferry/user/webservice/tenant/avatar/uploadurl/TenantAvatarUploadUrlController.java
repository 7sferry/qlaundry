package com.ferry.user.webservice.tenant.avatar.uploadurl;

import com.ferry.user.core.tenant.avatar.uploadurl.TenantAvatarUploadUrlRequest;
import com.ferry.user.core.tenant.avatar.uploadurl.TenantAvatarUploadUrlUseCase;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class TenantAvatarUploadUrlController{
	private final TenantAvatarUploadUrlUseCase tenantAvatarUploadUrlUseCase;

	@PostMapping("/tenant/avatar/uploadUrl")
	public ResponseEntity<?> uploadUrl(@RequestBody TenantAvatarUploadUrlRequest request,
	                                   @AuthenticationPrincipal UserAuthPrincipal principal){
		WebTenantAvatarUploadUrlPresenter presenter = new WebTenantAvatarUploadUrlPresenter();
		tenantAvatarUploadUrlUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
