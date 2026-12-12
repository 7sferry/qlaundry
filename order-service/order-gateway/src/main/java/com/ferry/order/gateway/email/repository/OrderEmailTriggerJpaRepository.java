package com.ferry.order.gateway.email.repository;

import com.ferry.order.gateway.email.entity.OrderEmailTriggerJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderEmailTriggerJpaRepository extends JpaRepository<OrderEmailTriggerJpa, String>{

	@Query("select t " +
			"from OrderEmailTriggerJpa t " +
			"where " +
			"t.statusId = :statusId AND " +
			"t.createdAt < :cutoff AND " +
			"t.deleted IS FALSE " +
			"order by t.createdAt asc, t.id asc")
	List<OrderEmailTriggerJpa> findStale(@Param("statusId") short statusId, @Param("cutoff") Instant cutoff,
	                                     Pageable pageable);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update OrderEmailTriggerJpa t " +
			"set t.statusId = :statusId, t.updatedBy = :updatedBy, t.updatedAt = :updatedAt " +
			"where " +
			"t.id = :id AND " +
			"t.statusId = :fromStatusId AND " +
			"t.deleted IS FALSE")
	int transition(@Param("id") String id, @Param("fromStatusId") short fromStatusId,
	               @Param("statusId") short statusId, @Param("updatedBy") String updatedBy,
	               @Param("updatedAt") Instant updatedAt);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update OrderEmailTriggerJpa t " +
			"set t.attempts = t.attempts + 1, t.lastError = :lastError, t.updatedBy = :updatedBy, " +
			"t.updatedAt = :updatedAt " +
			"where " +
			"t.id = :id AND " +
			"t.statusId = :statusId AND " +
			"t.deleted IS FALSE")
	int recordFailure(@Param("id") String id, @Param("statusId") short statusId, @Param("lastError") String lastError,
	                  @Param("updatedBy") String updatedBy, @Param("updatedAt") Instant updatedAt);

}
