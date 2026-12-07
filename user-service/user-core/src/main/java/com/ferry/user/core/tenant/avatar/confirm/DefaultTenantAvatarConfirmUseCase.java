package com.ferry.user.core.tenant.avatar.confirm;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarKey;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultTenantAvatarConfirmUseCase implements TenantAvatarConfirmUseCase{
	private final TenantAvatarConfirmGateway gateway;
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(TenantAvatarConfirmRequest request, UserAuthPrincipal principal, TenantAvatarConfirmPresenter presenter){
		if(principal.role() != StaffRole.SUPER_STAFF){
			throw new ForbiddenActionException("Only super staff can change the tenant avatar");
		}
		request.validate();
		String tenantId = principal.tenantId();
		AvatarKey key = AvatarKey.within(AvatarKey.tenantFolder(tenantId), request.objectKey());
		Optional<Avatar> current = gateway.findCurrent(tenantId);
		if(current.filter(avatar -> avatar.objectKey().equals(key.value())).isPresent()){
			presenter.present(new TenantAvatarConfirmResponse(avatarStorage.presignDownload(key.value())));
			return;
		}
		AvatarObject stored = avatarStorage.find(key.value())
				.orElseThrow(() -> new NotFoundException("Avatar upload not found"));
		new AvatarFile(stored.contentType(), stored.contentLength());
		gateway.save(Avatar.upload(tenantId, key, stored.versionId(), principal.userId()));
		current.ifPresent(old -> avatarStorage.delete(old.objectKey(), old.versionId()));
		presenter.present(new TenantAvatarConfirmResponse(avatarStorage.presignDownload(key.value())));
	}

}
