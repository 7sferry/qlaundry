package com.ferry.order.gateway.order.repository;

import com.ferry.order.gateway.order.entity.OrderAttachmentJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderAttachmentJpaRepository extends JpaRepository<OrderAttachmentJpa, String>{

	List<OrderAttachmentJpa> findByOrderIdAndDeletedIsFalseOrderById(String orderId);

	boolean existsByObjectKey(String objectKey);

}
