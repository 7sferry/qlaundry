package com.ferry.user.core.tenant.avatar.delete;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarDeleteUseCase{
	void execute(UserAuthPrincipal principal, TenantAvatarDeletePresenter presenter);
}
