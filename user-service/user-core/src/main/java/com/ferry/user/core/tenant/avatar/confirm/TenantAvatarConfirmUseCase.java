package com.ferry.user.core.tenant.avatar.confirm;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarConfirmUseCase{
	void execute(TenantAvatarConfirmRequest request, UserAuthPrincipal principal, TenantAvatarConfirmPresenter presenter);
}
