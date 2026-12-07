package com.ferry.user.core.tenant.avatar.uploadurl;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarKey;
import com.ferry.user.domain.avatar.AvatarUpload;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultTenantAvatarUploadUrlUseCase implements TenantAvatarUploadUrlUseCase{
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(TenantAvatarUploadUrlRequest request, UserAuthPrincipal principal, TenantAvatarUploadUrlPresenter presenter){
		if(principal.role() != StaffRole.SUPER_STAFF){
			throw new ForbiddenActionException("Only super staff can change the tenant avatar");
		}
		request.validate();
		AvatarFile file = new AvatarFile(request.contentType(), request.contentLength());
		AvatarUpload upload = avatarStorage.presignUpload(AvatarKey.tenantFolder(principal.tenantId()), file);
		presenter.present(new TenantAvatarUploadUrlResponse(upload));
	}

}
