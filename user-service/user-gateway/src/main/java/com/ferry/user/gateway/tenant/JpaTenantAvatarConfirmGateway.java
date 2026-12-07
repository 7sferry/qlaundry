package com.ferry.user.gateway.tenant;

import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmGateway;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.gateway.tenant.entity.TenantAvatarJpa;
import com.ferry.user.gateway.tenant.entity.TenantJpa;
import com.ferry.user.gateway.tenant.repository.TenantAvatarJpaRepository;
import com.ferry.user.gateway.tenant.repository.TenantJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaTenantAvatarConfirmGateway implements TenantAvatarConfirmGateway{
	private final TenantAvatarJpaRepository tenantAvatarJpaRepository;
	private final TenantJpaRepository tenantJpaRepository;
	private final IdGenerator idGenerator;

	@Override
	public Optional<Avatar> findCurrent(String tenantId){
		return tenantAvatarJpaRepository.findCurrent(tenantId).map(TenantAvatarJpa::construct);
	}

	@Override
	public void save(Avatar avatar){
		tenantAvatarJpaRepository.softDeleteByTenantId(avatar.ownerId(), avatar.createdBy());
		TenantJpa tenant = tenantJpaRepository.getReferenceById(avatar.ownerId());
		tenantAvatarJpaRepository.save(TenantAvatarJpa.construct(idGenerator.generateId(), avatar, tenant));
	}

}
