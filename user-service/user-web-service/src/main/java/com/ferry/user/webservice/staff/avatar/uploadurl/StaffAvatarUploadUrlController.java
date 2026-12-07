package com.ferry.user.webservice.staff.avatar.uploadurl;

import com.ferry.user.core.staff.avatar.uploadurl.StaffAvatarUploadUrlRequest;
import com.ferry.user.core.staff.avatar.uploadurl.StaffAvatarUploadUrlUseCase;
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
public class StaffAvatarUploadUrlController{
	private final StaffAvatarUploadUrlUseCase staffAvatarUploadUrlUseCase;

	@PostMapping("/staff/avatar/uploadUrl")
	public ResponseEntity<?> uploadUrl(@RequestBody StaffAvatarUploadUrlRequest request,
	                                   @AuthenticationPrincipal UserAuthPrincipal principal){
		WebStaffAvatarUploadUrlPresenter presenter = new WebStaffAvatarUploadUrlPresenter();
		staffAvatarUploadUrlUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
