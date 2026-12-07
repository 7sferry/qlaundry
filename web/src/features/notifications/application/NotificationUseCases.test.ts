/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it, vi} from 'vitest';
import type {NotificationRepository, NotificationStreamHandlers} from '../domain/NotificationRepository';
import type {StaffNotification} from '../domain/Notification';
import {notificationUseCases} from './NotificationUseCases';

const mockNotification: StaffNotification = {
	id: 'ntf_gorden_1',
	type: 'order_staff_assigned',
	referenceId: 'ord_gorden_1',
	referenceNumber: 'INV-20261206-5MN7PQ',
	actorName: 'Dewi Lestari',
	selfAssigned: false,
	read: false,
	createdAt: '2026-12-06T03:15:00.000Z',
};

const mockPage = {items: [mockNotification], nextCursor: 'cursor-older', prevCursor: null};

function makeRepo(): { repo: NotificationRepository; fns: Record<string, ReturnType<typeof vi.fn>> } {
	const fns = {
		getNotifications: vi.fn().mockResolvedValue(mockPage),
		getUnreadCount: vi.fn().mockResolvedValue(4),
		markRead: vi.fn().mockResolvedValue(undefined),
		markAllRead: vi.fn().mockResolvedValue(undefined),
		subscribe: vi.fn().mockResolvedValue(undefined),
	};
	return {repo: fns as unknown as NotificationRepository, fns};
}

describe('notificationUseCases', () => {
	it('listNotifications passes the cursor and page size through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = notificationUseCases(repo);

		const result = await useCases.listNotifications({after: 'cursor-newer', pageSize: 10});

		expect(fns.getNotifications).toHaveBeenCalledWith({after: 'cursor-newer', pageSize: 10});
		expect(result).toEqual(mockPage);
	});

	it('getUnreadCount returns the repository count', async () => {
		const {repo} = makeRepo();

		await expect(notificationUseCases(repo).getUnreadCount()).resolves.toBe(4);
	});

	it('markRead delegates a real id', async () => {
		const {repo, fns} = makeRepo();

		await notificationUseCases(repo).markRead('ntf_gorden_1');

		expect(fns.markRead).toHaveBeenCalledWith('ntf_gorden_1');
	});

	it('markRead rejects a blank id without calling the repository', async () => {
		const {repo, fns} = makeRepo();

		await expect(notificationUseCases(repo).markRead('  ')).rejects.toThrow('Notification id is required.');
		expect(fns.markRead).not.toHaveBeenCalled();
	});

	it('markAllRead delegates to the repository', async () => {
		const {repo, fns} = makeRepo();

		await notificationUseCases(repo).markAllRead();

		expect(fns.markAllRead).toHaveBeenCalledOnce();
	});

	it('subscribe hands the handlers and abort signal to the repository', async () => {
		const {repo, fns} = makeRepo();
		const handlers: NotificationStreamHandlers = {onOpen: vi.fn(), onNotification: vi.fn(), onEvicted: vi.fn()};
		const controller = new AbortController();

		await notificationUseCases(repo).subscribe(handlers, controller.signal);

		expect(fns.subscribe).toHaveBeenCalledWith(handlers, controller.signal);
	});

	it('errors from the repository propagate', async () => {
		const {repo, fns} = makeRepo();
		fns.getUnreadCount.mockRejectedValue(new Error('Terjadi kesalahan pada server (503). Coba lagi.'));

		await expect(notificationUseCases(repo).getUnreadCount())
				.rejects.toThrow('Terjadi kesalahan pada server (503). Coba lagi.');
	});
});
