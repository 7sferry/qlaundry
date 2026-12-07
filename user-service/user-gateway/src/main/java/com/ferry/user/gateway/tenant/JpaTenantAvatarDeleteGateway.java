package com.ferry.user.gateway.tenant;

import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeleteGateway;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.gateway.tenant.entity.TenantAvatarJpa;
import com.ferry.user.gateway.tenant.repository.TenantAvatarJpaRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaTenantAvatarDeleteGateway implements TenantAvatarDeleteGateway{
	private final TenantAvatarJpaRepository tenantAvatarJpaRepository;

	@Override
	public Optional<Avatar> findCurrent(String tenantId){
		return tenantAvatarJpaRepository.findCurrent(tenantId).map(TenantAvatarJpa::construct);
	}

	@Override
	public void softDelete(String tenantId, String updatedBy){
		tenantAvatarJpaRepository.softDeleteByTenantId(tenantId, updatedBy);
	}

}
