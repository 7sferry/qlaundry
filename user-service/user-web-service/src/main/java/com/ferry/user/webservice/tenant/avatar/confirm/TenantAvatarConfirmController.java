package com.ferry.user.webservice.tenant.avatar.confirm;

import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmRequest;
import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmUseCase;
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
public class TenantAvatarConfirmController{
	private final TenantAvatarConfirmUseCase tenantAvatarConfirmUseCase;

	@Transactional(isolation = Isolation.READ_COMMITTED)
	@PostMapping("/tenant/avatar/confirm")
	public ResponseEntity<?> confirm(@RequestBody TenantAvatarConfirmRequest request,
	                                 @AuthenticationPrincipal UserAuthPrincipal principal){
		WebTenantAvatarConfirmPresenter presenter = new WebTenantAvatarConfirmPresenter();
		tenantAvatarConfirmUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
