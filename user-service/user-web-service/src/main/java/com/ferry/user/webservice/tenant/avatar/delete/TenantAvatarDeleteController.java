package com.ferry.user.webservice.tenant.avatar.delete;

import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeleteUseCase;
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
public class TenantAvatarDeleteController{
	private final TenantAvatarDeleteUseCase tenantAvatarDeleteUseCase;

	@Transactional(isolation = Isolation.READ_COMMITTED)
	@DeleteMapping("/tenant/avatar/delete")
	public ResponseEntity<?> delete(@AuthenticationPrincipal UserAuthPrincipal principal){
		WebTenantAvatarDeletePresenter presenter = new WebTenantAvatarDeletePresenter();
		tenantAvatarDeleteUseCase.execute(principal, presenter);
		return presenter.getResponseEntity();
	}

}
