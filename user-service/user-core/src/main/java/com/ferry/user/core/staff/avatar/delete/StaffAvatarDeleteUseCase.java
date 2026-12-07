package com.ferry.user.core.staff.avatar.delete;

import com.ferry.user.domain.token.UserAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarDeleteUseCase{
	void execute(UserAuthPrincipal principal, StaffAvatarDeletePresenter presenter);
}
