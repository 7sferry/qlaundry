package com.ferry.user.core.staff.avatar.confirm;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarKey;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.token.UserAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffAvatarConfirmUseCase implements StaffAvatarConfirmUseCase{
	private final StaffAvatarConfirmGateway gateway;
	private final AvatarStorage avatarStorage;

	@Override
	public void execute(StaffAvatarConfirmRequest request, UserAuthPrincipal principal, StaffAvatarConfirmPresenter presenter){
		request.validate();
		String staffId = principal.userId();
		AvatarKey key = AvatarKey.within(AvatarKey.staffFolder(principal.tenantId(), staffId), request.objectKey());
		Optional<Avatar> current = gateway.findCurrent(staffId);
		if(current.isPresent() && current.get().objectKey().equals(key.value())){
			presenter.present(new StaffAvatarConfirmResponse(avatarStorage.presignDownload(key.value())));
			return;
		}
		AvatarObject stored = avatarStorage.find(key.value())
				.orElseThrow(() -> new NotFoundException("Avatar upload not found"));
		new AvatarFile(stored.contentType(), stored.contentLength());
		gateway.save(Avatar.upload(staffId, key, stored.versionId(), staffId));
		current.ifPresent(old -> avatarStorage.delete(old.objectKey(), old.versionId()));
		presenter.present(new StaffAvatarConfirmResponse(avatarStorage.presignDownload(key.value())));
	}

}
