package com.ferry.user.gateway.staff;

import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeleteGateway;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.gateway.staff.entity.StaffAvatarJpa;
import com.ferry.user.gateway.staff.repository.StaffAvatarJpaRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffAvatarDeleteGateway implements StaffAvatarDeleteGateway{
	private final StaffAvatarJpaRepository staffAvatarJpaRepository;

	@Override
	public Optional<Avatar> findCurrent(String staffId){
		return staffAvatarJpaRepository.findCurrent(staffId).map(StaffAvatarJpa::construct);
	}

	@Override
	public void softDelete(String staffId, String updatedBy){
		staffAvatarJpaRepository.softDeleteByStaffId(staffId, updatedBy);
	}

}
