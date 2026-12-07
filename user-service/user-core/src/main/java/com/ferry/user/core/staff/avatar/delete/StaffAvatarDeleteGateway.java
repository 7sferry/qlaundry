package com.ferry.user.core.staff.avatar.delete;

import com.ferry.user.domain.avatar.Avatar;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarDeleteGateway{
	Optional<Avatar> findCurrent(String staffId);

	void softDelete(String staffId, String updatedBy);
}
