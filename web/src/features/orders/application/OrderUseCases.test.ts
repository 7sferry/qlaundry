import {describe, expect, it, vi} from 'vitest';
import type {MachineOptionFilters, OrderRepository, StaffOptionFilters} from '../domain/OrderRepository';
import type {CreateOrderInput, Order, UpdateOrderStatusInput} from '../domain/Order';
import type {LaundryService} from '../domain/Service';
import type {MachineOption} from '../domain/Machine';
import type {SignedUploadTicket} from '@/core/media/signedUpload';
import {PHOTO_CONTENT_TYPE, PHOTO_MAX_BYTES} from '@/core/media/photoImage';
import {orderUseCases} from './OrderUseCases';

const mockOrder: Order = {
	id: 'ord_1',
	orderNumber: 'QL-001',
	customerName: 'Budi',
	customerPhone: '08123456789',
	customerAddress: 'Jl. Test 1',
	serviceId: 'svc_1',
	serviceName: 'Cuci Reguler',
	items: [],
	quantity: 3,
	subtotal: 30_000,
	discount: 0,
	promotions: [],
	totalPrice: 30_000,
	priority: 'normal',
	paymentMethod: 'cash',
	paymentStatus: 'unpaid',
	status: 'pending',
	createdAt: '2024-07-14T08:00:00Z',
	pickupDate: '2024-07-14T10:00:00Z',
	estimatedDelivery: '2024-07-15T10:00:00Z',
};

const mockService: LaundryService = {
	id: 'svc_1',
	name: 'Cuci Reguler',
	description: 'Cuci standar',
	pricePerUnit: 10_000,
	unit: 'kg',
	estimatedHours: 24,
	express: {hours: 14, multiplier: 1.5},
	popular: true,
	active: true,
	category: 'wash',
};

const mockOrderPage = {items: [mockOrder], nextCursor: null, prevCursor: null};

const mockInvoiceLink = {url: 'https://localhost:8100/api/public/invoice/pdf?token=abc.def', expiresAt: 1_720_000_000_000};

const mockMachineOption: MachineOption = {
	id: 'mch_1',
	name: 'Mesin Cuci 1',
	type: 'washer',
	inUse: true,
	currentOrderNumber: 'INV-20261016-ABC123',
};

const mockMachinePage = {items: [mockMachineOption], nextCursor: 'next', prevCursor: null};

const mockOrderWithMachines: Order = {
	...mockOrder,
	status: 'in_progress',
	machines: [{machineId: 'mch_1', name: 'Mesin Cuci 1', type: 'washer'}],
};

const mockStaffPage = {
	items: [{id: 'stf_1', username: 'siti', fullName: 'Siti Aminah'}],
	nextCursor: null,
	prevCursor: null,
};

const mockOrderWithStaffs: Order = {
	...mockOrder,
	status: 'in_progress',
	staffs: [{staffId: 'stf_1', name: 'Siti Aminah'}],
};

const mockTicket: SignedUploadTicket = {
	objectKey: 'order/attachment/tnt_1/photo.webp',
	uploadUrl: 'https://b2.example/put?sig=x',
	headers: {'Content-Type': 'image/webp'},
	expiresAt: 1_765_000_000_000,
};

let ticketCount = 0;

const placeInput: CreateOrderInput = {
	customerName: 'Rina',
	customerPhone: '+6281234500011',
	customerAddress: 'Jl. Melati 3',
	serviceId: 'svc_1',
	items: [],
	quantity: 2,
	priority: 'normal',
	paymentMethod: 'cash',
	pickupDate: '2026-12-07T10:00:00Z',
	estimatedDelivery: '2026-12-08T10:00:00Z',
};

function photo(name: string): File {
	return new File(['raw'], name, {type: 'image/jpeg'});
}

function makeRepo(): { repo: OrderRepository; fns: Record<string, ReturnType<typeof vi.fn>> } {
	const fns = {
		getOrders: vi.fn().mockResolvedValue(mockOrderPage),
		getOrderById: vi.fn().mockResolvedValue(mockOrder),
		getInvoiceLink: vi.fn().mockResolvedValue(mockInvoiceLink),
		getServices: vi.fn().mockResolvedValue([mockService]),
		createOrder: vi.fn().mockResolvedValue(mockOrder),
		updateOrderStatus: vi.fn().mockResolvedValue(mockOrder),
		cancelOrder: vi.fn().mockResolvedValue(mockOrder),
		getMachineOptions: vi.fn().mockResolvedValue(mockMachinePage),
		changeMachines: vi.fn().mockResolvedValue(mockOrderWithMachines),
		getStaffOptions: vi.fn().mockResolvedValue(mockStaffPage),
		changeStaffs: vi.fn().mockResolvedValue(mockOrderWithStaffs),
		requestAttachmentUpload: vi.fn().mockImplementation(async () => ({
			...mockTicket,
			objectKey: `order/attachment/tnt_1/photo-${++ticketCount}.webp`,
		})),
		requestExport: vi.fn().mockResolvedValue({exportId: 'exp_nov', expiresAt: '2026-12-08T03:00:00.000Z'}),
		getExportDownload: vi.fn().mockResolvedValue({
			url: 'https://b2.example/report/exp_nov.xlsx?sig=y',
			fileName: 'orders-2026-11-01-to-2026-11-30.xlsx',
			rowCount: 842,
			expiresAt: '2026-12-07T03:10:00.000Z',
		}),
	};
	return {repo: fns as unknown as OrderRepository, fns};
}

describe('orderUseCases', () => {
	it('listOrders delegates to repository.getOrders', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.listOrders();

		expect(fns.getOrders).toHaveBeenCalledOnce();
		expect(result).toEqual(mockOrderPage);
	});

	it('getOrderById delegates to repository.getOrderById', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.getOrderById('ord_1');

		expect(fns.getOrderById).toHaveBeenCalledWith('ord_1');
		expect(result).toBe(mockOrder);
	});

	it('getInvoiceLink delegates to repository.getInvoiceLink', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.getInvoiceLink('ord_1');

		expect(fns.getInvoiceLink).toHaveBeenCalledWith('ord_1');
		expect(result).toBe(mockInvoiceLink);
	});

	it('listServices delegates to repository.getServices', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.listServices();

		expect(fns.getServices).toHaveBeenCalledOnce();
		expect(result).toEqual([mockService]);
	});

	it('placeOrder delegates to repository.createOrder with the input', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const input: CreateOrderInput = {
			customerName: 'Budi',
			customerPhone: '08123456789',
			customerAddress: 'Jl. Test 1',
			serviceId: 'svc_1',
			items: [],
			quantity: 3,
			priority: 'normal',
			paymentMethod: 'cash',
			pickupDate: '2024-07-14T10:00:00Z',
			estimatedDelivery: '2024-07-15T10:00:00Z',
		};

		await useCases.placeOrder(input);

		expect(fns.createOrder).toHaveBeenCalledWith(input);
	});

	it('updateStatus delegates to repository.updateOrderStatus', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const input: UpdateOrderStatusInput = {orderId: 'ord_1', status: 'confirmed'};

		await useCases.updateStatus(input);

		expect(fns.updateOrderStatus).toHaveBeenCalledWith(input);
	});

	it('cancelOrder delegates to repository.cancelOrder with id and reason', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await useCases.cancelOrder('ord_1', 'Customer request');

		expect(fns.cancelOrder).toHaveBeenCalledWith('ord_1', 'Customer request');
	});

	it('updateStatus passes the picked machine ids through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const input: UpdateOrderStatusInput = {orderId: 'ord_1', status: 'in_progress', machineIds: ['mch_1', 'mch_2']};

		await useCases.updateStatus(input);

		expect(fns.updateOrderStatus).toHaveBeenCalledWith(input);
	});

	it('listMachineOptions passes the filters through to repository.getMachineOptions', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const filters: MachineOptionFilters = {type: 'dryer', after: 'cursor-1'};

		const result = await useCases.listMachineOptions(filters);

		expect(fns.getMachineOptions).toHaveBeenCalledWith(filters);
		expect(result).toEqual(mockMachinePage);
	});

	it('changeMachines delegates to repository.changeMachines, an empty list included', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.changeMachines('ord_1', []);

		expect(fns.changeMachines).toHaveBeenCalledWith('ord_1', []);
		expect(result).toBe(mockOrderWithMachines);
	});

	it('changeMachines propagates repository errors', async () => {
		const {repo, fns} = makeRepo();
		fns.changeMachines.mockRejectedValue(new Error('Machine Mesin Cuci 1 is in use by INV-20261016-ABC123'));
		const useCases = orderUseCases(repo);

		await expect(useCases.changeMachines('ord_1', ['mch_1']))
				.rejects.toThrow('Machine Mesin Cuci 1 is in use by INV-20261016-ABC123');
	});

	it('updateStatus passes the picked staff ids through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const input: UpdateOrderStatusInput = {
			orderId: 'ord_1',
			status: 'in_progress',
			machineIds: ['mch_1'],
			staffIds: ['stf_1', 'stf_2'],
		};

		await useCases.updateStatus(input);

		expect(fns.updateOrderStatus).toHaveBeenCalledWith(input);
	});

	it('listStaffOptions passes the filters through to repository.getStaffOptions', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const filters: StaffOptionFilters = {search: 'sit', after: 'cursor-1'};

		const result = await useCases.listStaffOptions(filters);

		expect(fns.getStaffOptions).toHaveBeenCalledWith(filters);
		expect(result).toEqual(mockStaffPage);
	});

	it('changeStaffs delegates to repository.changeStaffs, an empty list included', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const result = await useCases.changeStaffs('ord_1', []);

		expect(fns.changeStaffs).toHaveBeenCalledWith('ord_1', []);
		expect(result).toBe(mockOrderWithStaffs);
	});

	it('changeStaffs propagates repository errors', async () => {
		const {repo, fns} = makeRepo();
		fns.changeStaffs.mockRejectedValue(new Error('Staff can only be changed while the order is in progress'));
		const useCases = orderUseCases(repo);

		await expect(useCases.changeStaffs('ord_1', ['stf_1']))
				.rejects.toThrow('Staff can only be changed while the order is in progress');
	});
	it('placeOrder without photos sends the input untouched and uploads nothing', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn();
		const upload = vi.fn();
		const useCases = orderUseCases(repo, convert, upload);

		await useCases.placeOrder(placeInput, []);

		expect(convert).not.toHaveBeenCalled();
		expect(fns.requestAttachmentUpload).not.toHaveBeenCalled();
		expect(fns.createOrder).toHaveBeenCalledWith(placeInput);
	});

	it('placeOrder converts and uploads each photo, then creates the order with their keys', async () => {
		const {repo, fns} = makeRepo();
		const converted = new Blob(['webp'], {type: PHOTO_CONTENT_TYPE});
		const convert = vi.fn().mockResolvedValue(converted);
		const upload = vi.fn().mockResolvedValue(undefined);
		const useCases = orderUseCases(repo, convert, upload);
		ticketCount = 0;

		await useCases.placeOrder(placeInput, [photo('front.jpg'), photo('back.jpg')]);

		expect(convert).toHaveBeenCalledTimes(2);
		expect(fns.requestAttachmentUpload).toHaveBeenCalledWith(PHOTO_CONTENT_TYPE, converted.size);
		expect(upload).toHaveBeenCalledTimes(2);
		expect(fns.createOrder).toHaveBeenCalledWith({
			...placeInput,
			attachmentKeys: ['order/attachment/tnt_1/photo-1.webp', 'order/attachment/tnt_1/photo-2.webp'],
		});
	});

	it('placeOrder rejects more than three photos before uploading anything', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn();
		const useCases = orderUseCases(repo, convert, vi.fn());

		await expect(useCases.placeOrder(placeInput, [photo('a.jpg'), photo('b.jpg'), photo('c.jpg'), photo('d.jpg')]))
				.rejects.toThrow('An order can have at most 3 photos.');
		expect(convert).not.toHaveBeenCalled();
		expect(fns.createOrder).not.toHaveBeenCalled();
	});

	it('placeOrder refuses a photo that is still too large after resizing', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn().mockResolvedValue(new Blob([new Uint8Array(PHOTO_MAX_BYTES + 1)], {type: PHOTO_CONTENT_TYPE}));
		const useCases = orderUseCases(repo, convert, vi.fn());

		await expect(useCases.placeOrder(placeInput, [photo('huge.jpg')]))
				.rejects.toThrow('A photo is still too large after resizing. Try another image.');
		expect(fns.requestAttachmentUpload).not.toHaveBeenCalled();
		expect(fns.createOrder).not.toHaveBeenCalled();
	});

	it('placeOrder does not create the order when an upload fails', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn().mockResolvedValue(new Blob(['webp'], {type: PHOTO_CONTENT_TYPE}));
		const upload = vi.fn().mockRejectedValue(new Error('Photo upload failed (403). Try again.'));
		const useCases = orderUseCases(repo, convert, upload);

		await expect(useCases.placeOrder(placeInput, [photo('front.jpg')]))
				.rejects.toThrow('Photo upload failed (403). Try again.');
		expect(fns.createOrder).not.toHaveBeenCalled();
	});

	it('completeOrder without a proof completes the order without uploading', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn();
		const useCases = orderUseCases(repo, convert, vi.fn());

		await useCases.completeOrder('ord_1', null);

		expect(convert).not.toHaveBeenCalled();
		expect(fns.updateOrderStatus).toHaveBeenCalledWith({orderId: 'ord_1', status: 'completed'});
	});

	it('completeOrder uploads the proof and sends its key with the completion', async () => {
		const {repo, fns} = makeRepo();
		const convert = vi.fn().mockResolvedValue(new Blob(['webp'], {type: PHOTO_CONTENT_TYPE}));
		const upload = vi.fn().mockResolvedValue(undefined);
		const useCases = orderUseCases(repo, convert, upload);
		ticketCount = 0;

		await useCases.completeOrder('ord_1', photo('handover.jpg'));

		expect(upload).toHaveBeenCalledOnce();
		expect(fns.updateOrderStatus).toHaveBeenCalledWith({
			orderId: 'ord_1',
			status: 'completed',
			proofKey: 'order/attachment/tnt_1/photo-1.webp',
		});
	});

	it('requestExport sends the range when it is valid', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const ticket = await useCases.requestExport({from: '2026-11-01', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds: []});

		expect(fns.requestExport).toHaveBeenCalledWith({from: '2026-11-01', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds: []});
		expect(ticket.exportId).toBe('exp_nov');
	});

	it('requestExport passes the CSV format and tab separator through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await useCases.requestExport({from: '2026-10-01', to: '2026-10-31', format: 'csv', delimiter: 'tab', serviceIds: []});

		expect(fns.requestExport).toHaveBeenCalledWith(
				{from: '2026-10-01', to: '2026-10-31', format: 'csv', delimiter: 'tab', serviceIds: []});
	});

	it('requestExport refuses a range that ends before it starts', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await expect(useCases.requestExport({from: '2026-11-30', to: '2026-11-01', format: 'xlsx', delimiter: 'comma', serviceIds: []}))
				.rejects.toThrow('The start date must not be after the end date.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('requestExport accepts a range of exactly 366 days', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await useCases.requestExport({from: '2025-12-02', to: '2026-12-02', format: 'xlsx', delimiter: 'comma', serviceIds: []});

		expect(fns.requestExport).toHaveBeenCalledWith({from: '2025-12-02', to: '2026-12-02', format: 'xlsx', delimiter: 'comma', serviceIds: []});
	});

	it('requestExport refuses a range longer than 366 days', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await expect(useCases.requestExport({from: '2025-12-01', to: '2026-12-02', format: 'xlsx', delimiter: 'comma', serviceIds: []}))
				.rejects.toThrow('An export can cover at most 366 days.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('requestExport refuses a missing date', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await expect(useCases.requestExport({from: '', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds: []}))
				.rejects.toThrow('Choose both a start and an end date.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('requestExport passes the chosen services through', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		await useCases.requestExport(
				{from: '2026-11-01', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds: ['svc_wash', 'svc_iron']});

		expect(fns.requestExport).toHaveBeenCalledWith(
				{from: '2026-11-01', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds: ['svc_wash', 'svc_iron']});
	});

	it('requestExport refuses more than 50 services', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);
		const serviceIds = Array.from({length: 51}, (_, i) => `svc_${i}`);

		await expect(useCases.requestExport({from: '2026-11-01', to: '2026-11-30', format: 'xlsx', delimiter: 'comma', serviceIds}))
				.rejects.toThrow('An export can filter at most 50 services.');
		expect(fns.requestExport).not.toHaveBeenCalled();
	});

	it('getExportDownload asks the repository for a signed link', async () => {
		const {repo, fns} = makeRepo();
		const useCases = orderUseCases(repo);

		const download = await useCases.getExportDownload('exp_nov');

		expect(fns.getExportDownload).toHaveBeenCalledWith('exp_nov');
		expect(download.fileName).toBe('orders-2026-11-01-to-2026-11-30.xlsx');
	});
});
