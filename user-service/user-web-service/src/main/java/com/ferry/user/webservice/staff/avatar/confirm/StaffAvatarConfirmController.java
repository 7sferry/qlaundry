package com.ferry.user.webservice.staff.avatar.confirm;

import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmRequest;
import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmUseCase;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffAvatarConfirmController{
	private final StaffAvatarConfirmUseCase staffAvatarConfirmUseCase;

	@Transactional(isolation = Isolation.READ_COMMITTED)
	@PostMapping("/staff/avatar/confirm")
	public ResponseEntity<?> confirm(@RequestBody StaffAvatarConfirmRequest request,
	                                 @AuthenticationPrincipal UserAuthPrincipal principal){
		WebStaffAvatarConfirmPresenter presenter = new WebStaffAvatarConfirmPresenter();
		staffAvatarConfirmUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
