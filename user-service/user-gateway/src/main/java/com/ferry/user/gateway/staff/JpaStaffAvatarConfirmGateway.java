package com.ferry.user.gateway.staff;

import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmGateway;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.gateway.staff.entity.StaffAvatarJpa;
import com.ferry.user.gateway.staff.entity.StaffJpa;
import com.ferry.user.gateway.staff.repository.StaffAvatarJpaRepository;
import com.ferry.user.gateway.staff.repository.StaffJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffAvatarConfirmGateway implements StaffAvatarConfirmGateway{
	private final StaffAvatarJpaRepository staffAvatarJpaRepository;
	private final StaffJpaRepository staffJpaRepository;
	private final IdGenerator idGenerator;

	@Override
	public Optional<Avatar> findCurrent(String staffId){
		return staffAvatarJpaRepository.findCurrent(staffId).map(StaffAvatarJpa::construct);
	}

	@Override
	public void save(Avatar avatar){
		staffAvatarJpaRepository.softDeleteByStaffId(avatar.ownerId(), avatar.createdBy());
		StaffJpa staff = staffJpaRepository.getReferenceById(avatar.ownerId());
		staffAvatarJpaRepository.save(StaffAvatarJpa.construct(idGenerator.generateId(), avatar, staff));
	}

}
