package com.ferry.user.core.staff.avatar.uploadurl;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarKey;
import com.ferry.user.domain.avatar.AvatarUpload;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffAvatarUploadUrlUseCase implements StaffAvatarUploadUrlUseCase{
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(StaffAvatarUploadUrlRequest request, UserAuthPrincipal principal, StaffAvatarUploadUrlPresenter presenter){
		request.validate();
		AvatarFile file = new AvatarFile(request.contentType(), request.contentLength());
		String folder = AvatarKey.staffFolder(principal.tenantId(), principal.userId());
		AvatarUpload upload = avatarStorage.presignUpload(folder, file);
		presenter.present(new StaffAvatarUploadUrlResponse(upload));
	}

}
