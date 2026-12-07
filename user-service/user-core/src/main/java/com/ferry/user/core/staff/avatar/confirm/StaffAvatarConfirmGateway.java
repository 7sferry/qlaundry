package com.ferry.user.core.staff.avatar.confirm;

import com.ferry.user.domain.avatar.Avatar;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarConfirmGateway{
	Optional<Avatar> findCurrent(String staffId);

	void save(Avatar avatar);
}
