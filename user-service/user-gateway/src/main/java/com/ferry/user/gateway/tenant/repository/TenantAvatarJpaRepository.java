package com.ferry.user.gateway.tenant.repository;

import com.ferry.user.gateway.tenant.entity.TenantAvatarJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface TenantAvatarJpaRepository extends JpaRepository<TenantAvatarJpa, String>{

	@Query("select a from TenantAvatarJpa a where a.tenantId = :tenantId and a.deleted is false " +
			"order by a.createdAt desc limit 1")
	Optional<TenantAvatarJpa> findCurrent(@Param("tenantId") String tenantId);

	@Query("select a.objectKey from TenantAvatarJpa a where a.tenantId = :tenantId and a.deleted is false " +
			"order by a.createdAt desc limit 1")
	Optional<String> findCurrentKey(@Param("tenantId") String tenantId);

	@Modifying
	@Query("update TenantAvatarJpa a set a.deleted = true, a.updatedBy = :updatedBy, a.updatedAt = CURRENT_TIMESTAMP " +
			"where a.tenantId = :tenantId and a.deleted is false")
	void softDeleteByTenantId(@Param("tenantId") String tenantId, @Param("updatedBy") String updatedBy);

}
