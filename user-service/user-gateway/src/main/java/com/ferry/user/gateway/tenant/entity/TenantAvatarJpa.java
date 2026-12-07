package com.ferry.user.gateway.tenant.entity;

import com.ferry.user.domain.avatar.Avatar;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@Setter
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "tenant_avatars")
public class TenantAvatarJpa{

	@Id
	@Column(nullable = false, length = 50)
	private String id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@Getter(AccessLevel.PRIVATE)
	private TenantJpa tenant;
	@Setter(AccessLevel.PRIVATE)
	@Column(nullable = false, name = "tenant_id", insertable = false, updatable = false)
	private String tenantId;
	@Column(nullable = false, length = 200)
	private String objectKey;
	@Column(length = 200)
	private String versionId;
	@Version
	private Integer version;
	@Column(nullable = false)
	private boolean deleted;
	@Column(nullable = false, length = 50, updatable = false)
	private String createdBy;
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
	@Column(nullable = false, length = 50)
	private String updatedBy;
	@Column(nullable = false)
	private Instant updatedAt;

	public void setTenant(TenantJpa tenant){
		this.tenant = tenant;
		this.tenantId = tenant.getId();
	}

	public static TenantAvatarJpa construct(String id, Avatar avatar, TenantJpa tenant){
		TenantAvatarJpa entity = new TenantAvatarJpa();
		entity.setId(id);
		entity.setTenant(tenant);
		entity.setObjectKey(avatar.objectKey());
		entity.setVersionId(avatar.versionId());
		entity.setCreatedBy(avatar.createdBy());
		entity.setCreatedAt(avatar.createdAt());
		entity.setUpdatedBy(avatar.updatedBy());
		entity.setUpdatedAt(avatar.updatedAt());
		entity.setDeleted(avatar.deleted());
		entity.setVersion(avatar.version());
		return entity;
	}

	public static Avatar construct(TenantAvatarJpa saved){
		return new Avatar(saved.getId(), saved.getTenantId(), saved.getObjectKey(), saved.getVersionId(),
				saved.getVersion(), saved.isDeleted(), saved.getCreatedAt(), saved.getCreatedBy(),
				saved.getUpdatedAt(), saved.getUpdatedBy());
	}

}
