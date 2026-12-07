package com.ferry.user.core.tenant.avatar.delete;

import com.ferry.user.domain.avatar.Avatar;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarDeleteGateway{
	Optional<Avatar> findCurrent(String tenantId);

	void softDelete(String tenantId, String updatedBy);
}
