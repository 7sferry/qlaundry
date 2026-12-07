/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it, vi} from 'vitest';
import type {AvatarUploadTicket} from '@/core/media/avatarImage';
import type {TenantRepository} from '../domain/TenantRepository';
import {ChangeTenantAvatarUseCase} from './ChangeTenantAvatarUseCase';
import {RemoveTenantAvatarUseCase} from './RemoveTenantAvatarUseCase';

const TICKET: AvatarUploadTicket = {
	objectKey: 'tenant/avatar/tnt-9/01JLOGO.webp',
	uploadUrl: 'https://b2.example/put?sig=logo',
	headers: {'content-type': 'image/webp', 'cache-control': 'private, max-age=86400'},
	expiresAt: 1_800_000_000_000,
};

function makeRepo(overrides: Partial<TenantRepository> = {}): TenantRepository {
	return {
		getTenant: vi.fn(),
		updateTenant: vi.fn(),
		requestAvatarUpload: vi.fn().mockResolvedValue(TICKET),
		confirmAvatar: vi.fn().mockResolvedValue('https://b2.example/logo?sig=2'),
		deleteAvatar: vi.fn().mockResolvedValue(undefined),
		...overrides,
	};
}

describe('ChangeTenantAvatarUseCase', () => {
	it('converts, uploads to the signed url and confirms the object key', async () => {
		const repo = makeRepo();
		const image = new Blob(['logo-bytes'], {type: 'image/webp'});
		const convert = vi.fn().mockResolvedValue(image);
		const upload = vi.fn().mockResolvedValue(undefined);

		const url = await new ChangeTenantAvatarUseCase(repo, convert, upload).execute(new File(['raw'], 'logo.png'));

		expect(repo.requestAvatarUpload).toHaveBeenCalledWith('image/webp', image.size);
		expect(upload).toHaveBeenCalledWith(TICKET, image);
		expect(repo.confirmAvatar).toHaveBeenCalledWith(TICKET.objectKey);
		expect(url).toBe('https://b2.example/logo?sig=2');
	});

	it('propagates a conversion error without calling the backend', async () => {
		const repo = makeRepo();
		const convert = vi.fn().mockRejectedValue(new Error('Choose an image file.'));

		await expect(new ChangeTenantAvatarUseCase(repo, convert, vi.fn()).execute(new File(['x'], 'notes.txt')))
				.rejects.toThrow('Choose an image file.');
		expect(repo.requestAvatarUpload).not.toHaveBeenCalled();
	});
});

describe('RemoveTenantAvatarUseCase', () => {
	it('delegates to repository.deleteAvatar', async () => {
		const repo = makeRepo();

		await new RemoveTenantAvatarUseCase(repo).execute();

		expect(repo.deleteAvatar).toHaveBeenCalled();
	});
});
