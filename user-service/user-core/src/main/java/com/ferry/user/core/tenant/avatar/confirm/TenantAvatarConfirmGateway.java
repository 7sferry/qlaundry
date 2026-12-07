package com.ferry.user.core.tenant.avatar.confirm;

import com.ferry.user.domain.avatar.Avatar;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarConfirmGateway{
	Optional<Avatar> findCurrent(String tenantId);

	void save(Avatar avatar);
}
