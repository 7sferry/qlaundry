package com.ferry.user.gateway.staff.repository;

import com.ferry.user.gateway.staff.entity.StaffAvatarJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAvatarJpaRepository extends JpaRepository<StaffAvatarJpa, String>{

	@Query("select a from StaffAvatarJpa a where a.staffId = :staffId and a.deleted is false " +
			"order by a.createdAt desc limit 1")
	Optional<StaffAvatarJpa> findCurrent(@Param("staffId") String staffId);

	@Query("select a.objectKey from StaffAvatarJpa a where a.staffId = :staffId and a.deleted is false " +
			"order by a.createdAt desc limit 1")
	Optional<String> findCurrentKey(@Param("staffId") String staffId);

	@Modifying
	@Query("update StaffAvatarJpa a set a.deleted = true, a.updatedBy = :updatedBy, a.updatedAt = CURRENT_TIMESTAMP " +
			"where a.staffId = :staffId and a.deleted is false")
	void softDeleteByStaffId(@Param("staffId") String staffId, @Param("updatedBy") String updatedBy);

}
