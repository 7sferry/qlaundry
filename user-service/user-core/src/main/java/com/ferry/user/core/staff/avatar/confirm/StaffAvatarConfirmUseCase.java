package com.ferry.user.core.staff.avatar.confirm;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarConfirmUseCase{
	void execute(StaffAvatarConfirmRequest request, UserAuthPrincipal principal, StaffAvatarConfirmPresenter presenter);
}
