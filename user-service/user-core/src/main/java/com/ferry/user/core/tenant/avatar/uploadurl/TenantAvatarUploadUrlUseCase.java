package com.ferry.user.core.tenant.avatar.uploadurl;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarUploadUrlUseCase{
	void execute(TenantAvatarUploadUrlRequest request, UserAuthPrincipal principal, TenantAvatarUploadUrlPresenter presenter);
}
