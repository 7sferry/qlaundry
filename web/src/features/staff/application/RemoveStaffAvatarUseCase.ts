/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {StaffRepository} from '../domain/StaffRepository';

export class RemoveStaffAvatarUseCase {
	private readonly repository: StaffRepository;

	constructor(repository: StaffRepository) {
		this.repository = repository;
	}

	execute(): Promise<void> {
		return this.repository.deleteAvatar();
	}
}
