package com.ferry.user.core.staff.avatar.uploadurl;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarUploadUrlUseCase{
	void execute(StaffAvatarUploadUrlRequest request, UserAuthPrincipal principal, StaffAvatarUploadUrlPresenter presenter);
}
