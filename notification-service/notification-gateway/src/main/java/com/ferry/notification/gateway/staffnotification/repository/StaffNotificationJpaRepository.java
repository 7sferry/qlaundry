package com.ferry.notification.gateway.staffnotification.repository;

import com.ferry.notification.gateway.staffnotification.entity.StaffNotificationJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationJpaRepository extends JpaRepository<StaffNotificationJpa, String>{

	@Query("select n.staffId " +
			"from StaffNotificationJpa n " +
			"where " +
			"n.eventId = :eventId")
	List<String> findStaffIdsByEventId(@Param("eventId") String eventId);

	@Query("select n " +
			"from StaffNotificationJpa n " +
			"where " +
			"n.tenantId = :tenantId AND " +
			"n.staffId = :staffId AND " +
			"n.deleted IS FALSE " +
			"order by n.id desc")
	List<StaffNotificationJpa> findNewest(@Param("tenantId") String tenantId, @Param("staffId") String staffId,
	                                      Pageable pageable);

	@Query("select n " +
			"from StaffNotificationJpa n " +
			"where " +
			"n.tenantId = :tenantId AND " +
			"n.staffId = :staffId AND " +
			"n.id < :cursorId AND " +
			"n.deleted IS FALSE " +
			"order by n.id desc")
	List<StaffNotificationJpa> findOlderThan(@Param("tenantId") String tenantId, @Param("staffId") String staffId,
	                                         @Param("cursorId") String cursorId, Pageable pageable);

	@Query("select n " +
			"from StaffNotificationJpa n " +
			"where " +
			"n.tenantId = :tenantId AND " +
			"n.staffId = :staffId AND " +
			"n.id > :cursorId AND " +
			"n.deleted IS FALSE " +
			"order by n.id asc")
	List<StaffNotificationJpa> findNewerThan(@Param("tenantId") String tenantId, @Param("staffId") String staffId,
	                                         @Param("cursorId") String cursorId, Pageable pageable);

	@Query("select count(n) " +
			"from StaffNotificationJpa n " +
			"where " +
			"n.tenantId = :tenantId AND " +
			"n.staffId = :staffId AND " +
			"n.readAt IS NULL AND " +
			"n.deleted IS FALSE")
	long countUnread(@Param("tenantId") String tenantId, @Param("staffId") String staffId);

	Optional<StaffNotificationJpa> findByIdAndTenantIdAndStaffIdAndDeletedIsFalse(String id, String tenantId,
	                                                                              String staffId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update StaffNotificationJpa n " +
			"set n.readAt = :readAt, n.updatedBy = :staffId, n.updatedAt = :readAt, n.version = n.version + 1 " +
			"where " +
			"n.tenantId = :tenantId AND " +
			"n.staffId = :staffId AND " +
			"n.readAt IS NULL AND " +
			"n.deleted IS FALSE")
	int markAllRead(@Param("tenantId") String tenantId, @Param("staffId") String staffId,
	                @Param("readAt") Instant readAt);

}
