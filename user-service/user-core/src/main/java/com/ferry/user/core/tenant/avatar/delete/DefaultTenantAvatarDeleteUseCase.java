package com.ferry.user.core.tenant.avatar.delete;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultTenantAvatarDeleteUseCase implements TenantAvatarDeleteUseCase{
	private final TenantAvatarDeleteGateway gateway;
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(UserAuthPrincipal principal, TenantAvatarDeletePresenter presenter){
		if(principal.role() != StaffRole.SUPER_STAFF){
			throw new ForbiddenActionException("Only super staff can change the tenant avatar");
		}
		String tenantId = principal.tenantId();
		Avatar current = gateway.findCurrent(tenantId)
				.orElseThrow(() -> new NotFoundException("Avatar Not Found"));
		gateway.softDelete(tenantId, principal.userId());
		avatarStorage.delete(current.objectKey(), current.versionId());
		presenter.present(new TenantAvatarDeleteResponse(current.objectKey()));
	}

}
