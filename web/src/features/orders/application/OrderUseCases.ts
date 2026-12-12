/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import {PHOTO_CONTENT_TYPE, PHOTO_MAX_BYTES, type PhotoConverter, toPhotoWebp} from '@/core/media/photoImage';
import {putToSignedUrl, type SignedUploader} from '@/core/media/signedUpload';
import type {MachineOptionFilters, OrderFilters, OrderRepository, StaffOptionFilters} from '../domain/OrderRepository';
import type {CreateOrderInput, Order, UpdateOrderStatusInput} from '../domain/Order';
import {MAX_ORDER_PHOTOS} from '../domain/Order';
import {
	exportRangeDays,
	ORDER_EXPORT_MAX_RANGE_DAYS,
	ORDER_EXPORT_MAX_SERVICES,
	type OrderExportRequest,
} from '../domain/OrderExport';

export const orderUseCases = (
		repository: OrderRepository,
		convert: PhotoConverter = toPhotoWebp,
		upload: SignedUploader = putToSignedUrl,
) => {
	const uploadPhoto = async (file: File): Promise<string> => {
		const image = await convert(file);
		if (image.size > PHOTO_MAX_BYTES) {
			throw new Error('A photo is still too large after resizing. Try another image.');
		}
		const ticket = await repository.requestAttachmentUpload(PHOTO_CONTENT_TYPE, image.size);
		await upload(ticket, image);
		return ticket.objectKey;
	};

	const placeOrder = async (input: CreateOrderInput, photos: File[] = []): Promise<Order> => {
		if (photos.length > MAX_ORDER_PHOTOS) {
			throw new Error(`An order can have at most ${MAX_ORDER_PHOTOS} photos.`);
		}
		if (photos.length === 0) return repository.createOrder(input);
		const attachmentKeys = await Promise.all(photos.map(uploadPhoto));
		return repository.createOrder({...input, attachmentKeys});
	};

	const completeOrder = async (orderId: string, proof: File | null = null): Promise<Order> => {
		const proofKey = proof ? await uploadPhoto(proof) : undefined;
		return repository.updateOrderStatus({orderId, status: 'completed', ...(proofKey ? {proofKey} : {})});
	};

	const requestExport = async (request: OrderExportRequest) => {
		if (!request.from || !request.to) {
			throw new Error('Choose both a start and an end date.');
		}
		if (request.from > request.to) {
			throw new Error('The start date must not be after the end date.');
		}
		if (exportRangeDays(request) > ORDER_EXPORT_MAX_RANGE_DAYS) {
			throw new Error(`An export can cover at most ${ORDER_EXPORT_MAX_RANGE_DAYS} days.`);
		}
		if (request.serviceIds.length > ORDER_EXPORT_MAX_SERVICES) {
			throw new Error(`An export can filter at most ${ORDER_EXPORT_MAX_SERVICES} services.`);
		}
		return repository.requestExport(request);
	};

	return {
		listOrders: (filters?: OrderFilters) => repository.getOrders(filters),
		getOrderById: (id: string) => repository.getOrderById(id),
		getInvoiceLink: (id: string) => repository.getInvoiceLink(id),
		listServices: () => repository.getServices(),
		placeOrder,
		completeOrder,
		updateStatus: (input: UpdateOrderStatusInput) => repository.updateOrderStatus(input),
		cancelOrder: (id: string, reason?: string) => repository.cancelOrder(id, reason),
		listMachineOptions: (filters?: MachineOptionFilters) => repository.getMachineOptions(filters),
		changeMachines: (orderId: string, machineIds: string[]) => repository.changeMachines(orderId, machineIds),
		listStaffOptions: (filters?: StaffOptionFilters) => repository.getStaffOptions(filters),
		changeStaffs: (orderId: string, staffIds: string[]) => repository.changeStaffs(orderId, staffIds),
		requestExport,
		getExportDownload: (exportId: string) => repository.getExportDownload(exportId),
	};
};
