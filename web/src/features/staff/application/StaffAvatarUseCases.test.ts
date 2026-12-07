/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it, vi} from 'vitest';
import type {AvatarUploadTicket} from '@/core/media/avatarImage';
import type {StaffRepository} from '../domain/StaffRepository';
import {ChangeStaffAvatarUseCase} from './ChangeStaffAvatarUseCase';
import {RemoveStaffAvatarUseCase} from './RemoveStaffAvatarUseCase';

const TICKET: AvatarUploadTicket = {
	objectKey: 'staff/avatar/tnt-1/stf-1/01JAVATAR.webp',
	uploadUrl: 'https://b2.example/put?sig=1',
	headers: {'content-type': 'image/webp'},
	expiresAt: 1_800_000_000_000,
};

function makeRepo(overrides: Partial<StaffRepository> = {}): StaffRepository {
	return {
		requestAvatarUpload: vi.fn().mockResolvedValue(TICKET),
		confirmAvatar: vi.fn().mockResolvedValue('https://b2.example/get?sig=2'),
		deleteAvatar: vi.fn().mockResolvedValue(undefined),
		...overrides,
	} as unknown as StaffRepository;
}

describe('ChangeStaffAvatarUseCase', () => {
	it('converts, uploads to the signed url and confirms the object key', async () => {
		const repo = makeRepo();
		const image = new Blob(['webp-bytes'], {type: 'image/webp'});
		const convert = vi.fn().mockResolvedValue(image);
		const upload = vi.fn().mockResolvedValue(undefined);
		const file = new File(['raw'], 'me.jpg', {type: 'image/jpeg'});

		const url = await new ChangeStaffAvatarUseCase(repo, convert, upload).execute(file);

		expect(convert).toHaveBeenCalledWith(file);
		expect(repo.requestAvatarUpload).toHaveBeenCalledWith('image/webp', image.size);
		expect(upload).toHaveBeenCalledWith(TICKET, image);
		expect(repo.confirmAvatar).toHaveBeenCalledWith(TICKET.objectKey);
		expect(url).toBe('https://b2.example/get?sig=2');
	});

	it('rejects an image that is still too large and requests nothing', async () => {
		const repo = makeRepo();
		const convert = vi.fn().mockResolvedValue(new Blob([new Uint8Array(300 * 1024)], {type: 'image/webp'}));
		const upload = vi.fn();

		await expect(new ChangeStaffAvatarUseCase(repo, convert, upload).execute(new File(['x'], 'big.png')))
				.rejects.toThrow('The photo is still too large after resizing. Try another image.');
		expect(repo.requestAvatarUpload).not.toHaveBeenCalled();
		expect(upload).not.toHaveBeenCalled();
	});

	it('does not confirm when the upload fails', async () => {
		const repo = makeRepo();
		const convert = vi.fn().mockResolvedValue(new Blob(['webp'], {type: 'image/webp'}));
		const upload = vi.fn().mockRejectedValue(new Error('Photo upload failed (403). Try again.'));

		await expect(new ChangeStaffAvatarUseCase(repo, convert, upload).execute(new File(['x'], 'me.png')))
				.rejects.toThrow('Photo upload failed (403). Try again.');
		expect(repo.confirmAvatar).not.toHaveBeenCalled();
	});
});

describe('RemoveStaffAvatarUseCase', () => {
	it('delegates to repository.deleteAvatar', async () => {
		const repo = makeRepo();

		await new RemoveStaffAvatarUseCase(repo).execute();

		expect(repo.deleteAvatar).toHaveBeenCalled();
	});

	it('propagates repository errors', async () => {
		const repo = makeRepo({deleteAvatar: vi.fn().mockRejectedValue(new Error('Avatar Not Found'))});

		await expect(new RemoveStaffAvatarUseCase(repo).execute()).rejects.toThrow('Avatar Not Found');
	});
});
