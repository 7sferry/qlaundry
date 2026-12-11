import {describe, expect, it, vi} from 'vitest';
import type {PromotionFilters, PromotionRepository} from '../domain/PromotionRepository';
import type {CreatePromotionInput, Promotion, PromotionStats, UpdatePromotionInput} from '../domain/Promotion';
import {promotionUseCases} from './PromotionUseCases';

const mockPromotion: Promotion = {
	id: 'promo-lebaran25',
	code: 'LEBARAN25',
	name: 'Diskon Lebaran',
	description: 'seasonal',
	type: 'cumulative_percentage',
	percentage: 25,
	combinable: true,
	usageLimit: 100,
	usedCount: 4,
	remainingUsage: 96,
	active: true,
};

const mockPromotionPage = {items: [mockPromotion], nextCursor: null, prevCursor: null};

const mockStats: PromotionStats = {totalPromotions: 8, activePromotions: 3, expiringSoon: 1, monthRedemptions: 42};

function makeRepo(): { repo: PromotionRepository; fns: Record<string, ReturnType<typeof vi.fn>> } {
	const fns = {
		getPromotions: vi.fn().mockResolvedValue(mockPromotionPage),
		createPromotion: vi.fn().mockResolvedValue(mockPromotion),
		updatePromotion: vi.fn().mockResolvedValue(mockPromotion),
		togglePromotion: vi.fn().mockResolvedValue({id: mockPromotion.id, active: false}),
		previewPromotions: vi.fn().mockResolvedValue([
			{code: mockPromotion.code, applied: true, message: 'Promotion applied', discountAmount: 25000},
		]),
		getPromotionStats: vi.fn().mockResolvedValue(mockStats),
		requestExport: vi.fn().mockResolvedValue({exportId: 'pexp_q4', expiresAt: '2026-12-11T02:00:00.000Z'}),
		getExportDownload: vi.fn().mockResolvedValue({
			url: 'https://b2.example/report/pexp_q4.csv?sig=z',
			fileName: 'promotions-2026-10-01-to-2026-12-31.csv',
			rowCount: 9,
			expiresAt: '2026-12-10T02:10:00.000Z',
		}),
	};
	return {repo: fns as unknown as PromotionRepository, fns};
}

describe('promotionUseCases', () => {
	it('getStats delegates to repository.getPromotionStats', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		const result = await useCases.getStats();

		expect(fns.getPromotionStats).toHaveBeenCalledOnce();
		expect(result).toBe(mockStats);
	});

	it('getStats propagates errors from the repository', async () => {
		const {repo, fns} = makeRepo();
		fns.getPromotionStats.mockRejectedValue(new Error('Terjadi kesalahan pada server (503). Coba lagi.'));
		const useCases = promotionUseCases(repo);

		await expect(useCases.getStats()).rejects.toThrow('Terjadi kesalahan pada server (503). Coba lagi.');
	});

	it('listPromotions passes filters through to the repository', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const filters: PromotionFilters = {search: 'Lebaran', type: 'cumulative_percentage'};

		const result = await useCases.listPromotions(filters);

		expect(fns.getPromotions).toHaveBeenCalledWith(filters);
		expect(result).toEqual(mockPromotionPage);
	});

	it('createPromotion delegates to repository.createPromotion with the input', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: CreatePromotionInput = {
			code: 'GAJIAN30',
			name: 'Diskon Gajian',
			type: 'cumulative_percentage',
			percentage: 30,
			combinable: true,
			startAt: '2026-09-01',
			endAt: '2026-09-30',
		};

		const result = await useCases.createPromotion(input);

		expect(fns.createPromotion).toHaveBeenCalledWith(input);
		expect(result).toBe(mockPromotion);
	});

	it('createPromotion rejects a percentage type with no percentage set', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: CreatePromotionInput = {
			code: 'BAD1', name: 'Bad Promo', type: 'cumulative_percentage', startAt: '2026-09-01', endAt: '2026-09-30',
		};

		await expect(useCases.createPromotion(input))
			.rejects.toThrow('Percentage must be greater than zero and at most 100.');
		expect(fns.createPromotion).not.toHaveBeenCalled();
	});

	it('createPromotion rejects a percentage over one hundred', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: CreatePromotionInput = {
			code: 'BAD2', name: 'Bad Promo', type: 'cumulative_percentage', percentage: 120,
			startAt: '2026-09-01', endAt: '2026-09-30',
		};

		await expect(useCases.createPromotion(input))
			.rejects.toThrow('Percentage must be greater than zero and at most 100.');
		expect(fns.createPromotion).not.toHaveBeenCalled();
	});

	it('createPromotion rejects a fixed_amount type with no amount set', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: CreatePromotionInput = {
			code: 'BAD3', name: 'Bad Promo', type: 'fixed_amount', startAt: '2026-09-01', endAt: '2026-09-30',
		};

		await expect(useCases.createPromotion(input)).rejects.toThrow('Fixed amount must be greater than zero.');
		expect(fns.createPromotion).not.toHaveBeenCalled();
	});

	it('createPromotion rejects an end date that is not after the start date', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: CreatePromotionInput = {
			code: 'BAD4',
			name: 'Bad Promo',
			type: 'cumulative_percentage',
			percentage: 10,
			startAt: '2026-09-30',
			endAt: '2026-09-01',
		};

		await expect(useCases.createPromotion(input)).rejects.toThrow('End date must be after the start date.');
		expect(fns.createPromotion).not.toHaveBeenCalled();
	});

	it('updatePromotion delegates to repository.updatePromotion with the input', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);
		const input: UpdatePromotionInput = {
			id: 'promo-lebaran25',
			code: 'LEBARAN25',
			name: 'Diskon Lebaran',
			type: 'cumulative_percentage',
			percentage: 25,
			combinable: true,
			active: false,
			startAt: '2026-09-01',
			endAt: '2026-09-30',
		};

		await useCases.updatePromotion(input);

		expect(fns.updatePromotion).toHaveBeenCalledWith(input);
	});

	it('togglePromotion delegates to repository.togglePromotion', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		const result = await useCases.togglePromotion('promo-lebaran25', false);

		expect(fns.togglePromotion).toHaveBeenCalledWith('promo-lebaran25', false);
		expect(result).toEqual({id: 'promo-lebaran25', active: false});
	});

	it('previewPromotions delegates to repository.previewPromotions with the picked promotions and subtotal', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		const result = await useCases.previewPromotions([mockPromotion], 100000);

		expect(fns.previewPromotions).toHaveBeenCalledWith([mockPromotion], 100000);
		expect(result).toEqual([
			{code: mockPromotion.code, applied: true, message: 'Promotion applied', discountAmount: 25000},
		]);
	});

	it('requestExport sends the range when it is valid', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		const ticket = await useCases.requestExport({from: '2026-10-01', to: '2026-12-31', format: 'xlsx', delimiter: 'comma'});

		expect(fns.requestExport).toHaveBeenCalledWith({from: '2026-10-01', to: '2026-12-31', format: 'xlsx', delimiter: 'comma'});
		expect(ticket.exportId).toBe('pexp_q4');
	});

	it('requestExport passes the CSV format and tab separator through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		await useCases.requestExport({from: '2026-08-01', to: '2026-08-31', format: 'csv', delimiter: 'tab'});

		expect(fns.requestExport).toHaveBeenCalledWith({from: '2026-08-01', to: '2026-08-31', format: 'csv', delimiter: 'tab'});
	});

	it('requestExport refuses a missing date', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		await expect(useCases.requestExport({from: '2026-10-01', to: '', format: 'xlsx', delimiter: 'comma'}))
			.rejects.toThrow('Choose both a start and an end date.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('requestExport refuses a range that ends before it starts', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		await expect(useCases.requestExport({from: '2026-12-31', to: '2026-10-01', format: 'xlsx', delimiter: 'comma'}))
			.rejects.toThrow('The start date must not be after the end date.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('requestExport refuses a range longer than 366 days', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		await expect(useCases.requestExport({from: '2025-01-01', to: '2026-01-02', format: 'xlsx', delimiter: 'comma'}))
			.rejects.toThrow('An export can cover at most 366 days.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('getExportDownload asks the repository for a signed link', async () => {
		const {repo, fns} = makeRepo();
		const useCases = promotionUseCases(repo);

		const download = await useCases.getExportDownload('pexp_q4');

		expect(fns.getExportDownload).toHaveBeenCalledWith('pexp_q4');
		expect(download.fileName).toBe('promotions-2026-10-01-to-2026-12-31.csv');
	});
});
