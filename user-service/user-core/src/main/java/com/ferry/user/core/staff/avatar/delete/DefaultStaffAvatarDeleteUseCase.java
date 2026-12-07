package com.ferry.user.core.staff.avatar.delete;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffAvatarDeleteUseCase implements StaffAvatarDeleteUseCase{
	private final StaffAvatarDeleteGateway gateway;
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(UserAuthPrincipal principal, StaffAvatarDeletePresenter presenter){
		String staffId = principal.userId();
		Avatar current = gateway.findCurrent(staffId)
				.orElseThrow(() -> new NotFoundException("Avatar Not Found"));
		gateway.softDelete(staffId, staffId);
		avatarStorage.delete(current.objectKey(), current.versionId());
		presenter.present(new StaffAvatarDeleteResponse(current.objectKey()));
	}

}
