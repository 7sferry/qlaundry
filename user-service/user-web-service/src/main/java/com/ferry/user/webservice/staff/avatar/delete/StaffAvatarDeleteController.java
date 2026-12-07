package com.ferry.user.webservice.staff.avatar.delete;

import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeleteUseCase;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffAvatarDeleteController{
	private final StaffAvatarDeleteUseCase staffAvatarDeleteUseCase;

	@Transactional(isolation = Isolation.READ_COMMITTED)
	@DeleteMapping("/staff/avatar/delete")
	public ResponseEntity<?> delete(@AuthenticationPrincipal UserAuthPrincipal principal){
		WebStaffAvatarDeletePresenter presenter = new WebStaffAvatarDeletePresenter();
		staffAvatarDeleteUseCase.execute(principal, presenter);
		return presenter.getResponseEntity();
	}

}
