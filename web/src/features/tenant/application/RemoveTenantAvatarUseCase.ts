/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {TenantRepository} from '../domain/TenantRepository';

export class RemoveTenantAvatarUseCase {
	private readonly repository: TenantRepository;

	constructor(repository: TenantRepository) {
		this.repository = repository;
	}

	execute(): Promise<void> {
		return this.repository.deleteAvatar();
	}
}
