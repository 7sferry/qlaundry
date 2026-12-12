/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import {env} from '@/core/config/env';
import {httpClient} from '@/core/http/httpClient';
import type {SignedUploadTicket} from '@/core/media/signedUpload';
import type {Page} from '@/core/pagination/Pagination';
import type {
	InvoiceLink,
	MachineOptionFilters,
	OrderFilters,
	OrderRepository,
	StaffOptionFilters,
} from '../domain/OrderRepository';
import type {MachineOption, MachineType, OrderMachine} from '../domain/Machine';
import type {OrderStaff, StaffOption} from '../domain/OrderStaff';
import {UNKNOWN_STAFF_NAME} from '../domain/OrderStaff';
import type {OrderExportDownload, OrderExportRequest, OrderExportTicket} from '../domain/OrderExport';
import type {
	ClothingType,
	CreateOrderInput,
	Order,
	OrderAttachment,
	OrderAttachmentType,
	OrderPriority,
	OrderStatus,
	PaymentMethod,
	PaymentStatus,
	UpdateOrderStatusInput,
} from '../domain/Order';
import {CLOTHING_TYPE_LABELS} from '../domain/Order';
import type {LaundryService, ServiceCategory, ServiceUnit} from '../domain/Service';
import {ORDER_ENDPOINTS} from './orderEndpoints';

/**
 * order-service speaks exact enum names (`IN_PROGRESS`) and epoch millis; the UI speaks lower_snake and ISO
 * strings. Both translations live here so nothing above the infrastructure layer knows the wire format.
 */
interface OrderApiItem {
	id: string;
	orderNumber: string;
	customerId: string | null;
	customerName: string;
	customerPhone: string;
	customerEmail: string | null;
	customerAddress: string | null;
	serviceId: string;
	serviceName: string;
	unit: string;
	unitPrice: number;
	quantity: number;
	weightKg: number | null;
	subtotal: number;
	discount: number;
	promotions: { promotionId: string; code: string; discountAmount: number }[];
	totalPrice: number;
	priority: string;
	paymentMethod: string;
	paymentStatus: string;
	status: string;
	notes: string | null;
	staffNotes?: string | null;
	pickupAt: number;
	estimatedDeliveryAt: number;
	completedAt?: number | null;
	createdAt: number;
	items: { type: string; label: string | null; quantity: number }[];
	machines?: OrderMachineApiItem[];
	staffs?: OrderStaffApiItem[];
	attachments?: OrderAttachmentApiItem[];
}

interface OrderAttachmentApiItem {
	attachmentId: string;
	type: string;
	url: string | null;
	createdAt: number;
}

interface OrderMachineApiItem {
	machineId: string;
	name: string;
	type: string;
}

interface OrderStaffApiItem {
	staffId: string;
}

interface StaffNamesApiResponse {
	staffs: { staffId: string; fullName: string }[];
}

interface StaffListApiResponse {
	staffs: { staffId: string; username: string; fullName: string }[];
	nextCursor: string | null;
	prevCursor: string | null;
}

interface MachineListApiResponse {
	machines: {
		id: string;
		name: string;
		type: string;
		inUse: boolean;
		currentOrderNumber: string | null;
	}[];
	nextCursor: string | null;
	prevCursor: string | null;
}

interface OrderListApiResponse {
	orders: OrderApiItem[];
	nextCursor: string | null;
	prevCursor: string | null;
}

interface InvoiceLinkApiResponse {
	token: string;
	expiresAt: number;
}

interface OrderExportApiResponse {
	exportId: string;
	status: string;
	from: string;
	to: string;
	expiresAt: number;
}

interface OrderExportDownloadApiResponse {
	url: string;
	expiresAt: number;
	fileName: string;
	rowCount: number;
}

interface ServiceListApiResponse {
	services: {
		id: string;
		name: string;
		description: string | null;
		pricePerUnit: number;
		unit: string;
		category: string;
		estimatedHours: number;
		expressHours: number | null;
		expressMultiplier: number | null;
		popular: boolean;
		active: boolean;
	}[];
	nextCursor: string | null;
}

/** Every transition has its own endpoint — the URL is the intent, so there is no generic "set status" call. */
const STATUS_ENDPOINT: Partial<Record<OrderStatus, string>> = {
	confirmed: ORDER_ENDPOINTS.confirm,
	picked_up: ORDER_ENDPOINTS.pickup,
	in_progress: ORDER_ENDPOINTS.process,
	ready: ORDER_ENDPOINTS.ready,
	out_for_delivery: ORDER_ENDPOINTS.deliver,
	completed: ORDER_ENDPOINTS.complete,
	cancelled: ORDER_ENDPOINTS.cancel,
};

function toIso(epochMillis: number): string {
	return new Date(epochMillis).toISOString();
}

function toEpochMillis(date: string): number {
	return new Date(date).getTime();
}

function toOrder(item: OrderApiItem): Order {
	return {
		id: item.id,
		orderNumber: item.orderNumber,
		customerId: item.customerId ?? undefined,
		customerName: item.customerName,
		customerPhone: item.customerPhone,
		customerAddress: item.customerAddress ?? '',
		serviceId: item.serviceId,
		serviceName: item.serviceName,
		items: item.items.map((i) => {
			const type = i.type.toLowerCase() as ClothingType;
			return {type, label: i.label ?? CLOTHING_TYPE_LABELS[type], quantity: i.quantity};
		}),
		quantity: item.quantity,
		weightKg: item.weightKg ?? undefined,
		subtotal: item.subtotal,
		discount: item.discount,
		promotions: item.promotions,
		totalPrice: item.totalPrice,
		priority: item.priority.toLowerCase() as OrderPriority,
		paymentMethod: item.paymentMethod.toLowerCase() as PaymentMethod,
		paymentStatus: item.paymentStatus.toLowerCase() as PaymentStatus,
		status: item.status.toLowerCase() as OrderStatus,
		notes: item.notes ?? undefined,
		staffNotes: item.staffNotes ?? undefined,
		createdAt: toIso(item.createdAt),
		pickupDate: toIso(item.pickupAt),
		estimatedDelivery: toIso(item.estimatedDeliveryAt),
		completedAt: item.completedAt ? toIso(item.completedAt) : undefined,
		machines: item.machines?.map(toOrderMachine),
		attachments: item.attachments?.map(toOrderAttachment),
	};
}

function toOrderAttachment(item: OrderAttachmentApiItem): OrderAttachment {
	return {
		id: item.attachmentId,
		type: item.type.toLowerCase() as OrderAttachmentType,
		url: item.url,
		createdAt: toIso(item.createdAt),
	};
}

function toOrderMachine(item: OrderMachineApiItem): OrderMachine {
	return {machineId: item.machineId, name: item.name, type: item.type.toLowerCase() as MachineType};
}

function buildMachineOptionQuery(filters?: MachineOptionFilters): string {
	const params = new URLSearchParams({activeOnly: 'true', sortBy: 'NAME', sortDir: 'ASC'});
	if (filters?.type) params.set('type', filters.type.toUpperCase());
	if (filters?.after) params.set('after', filters.after);
	if (filters?.before) params.set('before', filters.before);
	if (filters?.pageSize) params.set('pageSize', String(filters.pageSize));
	return `?${params.toString()}`;
}

/**
 * `OrderListSortBy` (backend) doesn't have a plain `NAME` member — orders have no "name" of their own,
 * only a customer name snapshot, so the enum member is `CUSTOMER_NAME`. Every other list's sort-by-name
 * enum (staff/customer/service/promotion) does happen to be `NAME`, which is what the shared `SortBy`
 * value `'name'` blindly uppercases to — order-service is the one real exception, so it needs its own
 * explicit mapping instead of relying on that coincidence. Sending the wrong enum name fails Spring's
 * binding with a 400 and no application-level log line (see CLAUDE.md).
 */
const ORDER_SORT_BY: Record<string, string> = {name: 'CUSTOMER_NAME'};

function buildOrderQuery(filters?: OrderFilters): string {
	const params = new URLSearchParams();
	if (filters?.status) params.set('status', filters.status.toUpperCase());
	if (filters?.priority) params.set('priority', filters.priority.toUpperCase());
	if (filters?.search) params.set('orderNumber', filters.search);
	if (filters?.from) params.set('from', String(toEpochMillis(filters.from)));
	if (filters?.to) params.set('to', String(toEpochMillis(filters.to)));
	if (filters?.after) params.set('after', filters.after);
	if (filters?.before) params.set('before', filters.before);
	if (filters?.sortBy) params.set('sortBy', ORDER_SORT_BY[filters.sortBy] ?? filters.sortBy.toUpperCase());
	if (filters?.sortDir) params.set('sortDir', filters.sortDir.toUpperCase());
	if (filters?.pageSize) params.set('pageSize', String(filters.pageSize));
	const query = params.toString();
	return query ? `?${query}` : '';
}

function buildStaffOptionQuery(filters?: StaffOptionFilters): string {
	const params = new URLSearchParams({sortBy: 'NAME', sortDir: 'ASC'});
	if (filters?.search) params.set('fullName', filters.search);
	if (filters?.after) params.set('after', filters.after);
	if (filters?.before) params.set('before', filters.before);
	if (filters?.pageSize) params.set('pageSize', String(filters.pageSize));
	return `?${params.toString()}`;
}

async function resolveOrderStaffs(items: OrderStaffApiItem[]): Promise<OrderStaff[]> {
	if (items.length === 0) return [];
	const params = new URLSearchParams({staffIds: items.map((item) => item.staffId).join(',')});
	const res = await httpClient.get<StaffNamesApiResponse>(`${ORDER_ENDPOINTS.staffNames}?${params.toString()}`);
	const names = new Map(res.staffs.map((s) => [s.staffId, s.fullName]));
	return items.map((item) => ({staffId: item.staffId, name: names.get(item.staffId) ?? UNKNOWN_STAFF_NAME}));
}

function toService(s: ServiceListApiResponse['services'][number]): LaundryService {
	return {
		id: s.id,
		name: s.name,
		description: s.description ?? '',
		pricePerUnit: s.pricePerUnit,
		unit: s.unit.toLowerCase() as ServiceUnit,
		estimatedHours: s.estimatedHours,
		express: s.expressHours != null && s.expressMultiplier != null
			? {hours: s.expressHours, multiplier: s.expressMultiplier}
			: null,
		popular: s.popular,
		active: s.active,
		category: s.category.toLowerCase() as ServiceCategory,
	};
}

export class OrderRepositoryImpl implements OrderRepository {
	async getOrders(filters?: OrderFilters): Promise<Page<Order>> {
		const res = await httpClient.get<OrderListApiResponse>(`${ORDER_ENDPOINTS.list}${buildOrderQuery(filters)}`);
		return {items: res.orders.map(toOrder), nextCursor: res.nextCursor, prevCursor: res.prevCursor};
	}

	async getOrderById(id: string): Promise<Order> {
		const res = await httpClient.get<OrderApiItem>(`${ORDER_ENDPOINTS.detail}?orderId=${encodeURIComponent(id)}`);
		return {...toOrder(res), staffs: res.staffs ? await resolveOrderStaffs(res.staffs) : undefined};
	}

	async getInvoiceLink(id: string): Promise<InvoiceLink> {
		const res = await httpClient.get<InvoiceLinkApiResponse>(
				`${ORDER_ENDPOINTS.invoiceLink}?orderId=${encodeURIComponent(id)}`);
		return {
			url: `${env.apiBaseUrl}${ORDER_ENDPOINTS.invoicePdf}?token=${encodeURIComponent(res.token)}`,
			expiresAt: res.expiresAt,
		};
	}

	// The service picker on order creation needs every active service, not one page of it, so this walks
	// `/service/list` to exhaustion the same way CustomerRepositoryImpl.fetchTotals walks `/order/list`.
	async getServices(): Promise<LaundryService[]> {
		const services: LaundryService[] = [];
		let cursor: string | undefined;
		for (;;) {
			const params = new URLSearchParams({activeOnly: 'true'});
			if (cursor) params.set('after', cursor);
			const res = await httpClient.get<ServiceListApiResponse>(`${ORDER_ENDPOINTS.serviceList}?${params.toString()}`);
			services.push(...res.services.map(toService));
			if (!res.nextCursor) break;
			cursor = res.nextCursor;
		}
		return services;
	}

	async createOrder(input: CreateOrderInput): Promise<Order> {
		// pricing is the backend's job — quantity/weight go up, the priced order comes back
		const res = await httpClient.post<OrderApiItem>(ORDER_ENDPOINTS.create, {
			customerId: input.customerId,
			customerName: input.customerName,
			customerPhone: input.customerPhone,
			customerEmail: input.customerEmail,
			customerAddress: input.customerAddress,
			serviceId: input.serviceId,
			items: input.items.map((i) => ({
				type: i.type.toUpperCase(),
				label: i.label,
				quantity: i.quantity,
			})),
			quantity: input.quantity,
			weightKg: input.weightKg,
			discount: 0,
			priority: input.priority.toUpperCase(),
			paymentMethod: input.paymentMethod.toUpperCase(),
			pickupAt: toEpochMillis(input.pickupDate),
			estimatedDeliveryAt: toEpochMillis(input.estimatedDelivery),
			notes: input.notes,
			promoCodes: input.promoCodes,
			pickedUpImmediately: input.pickedUpImmediately,
			attachmentKeys: input.attachmentKeys,
		});
		return toOrder(res);
	}

	async updateOrderStatus(input: UpdateOrderStatusInput): Promise<Order> {
		const endpoint = STATUS_ENDPOINT[input.status];
		if (!endpoint) {
			throw new Error(`No endpoint moves an order to ${input.status}`);
		}
		// the transition endpoints answer with the status fields only, so re-read the order for the full shape
		await httpClient.patch<{ id: string }>(endpoint, {
			orderId: input.orderId,
			staffNotes: input.staffNotes,
			...(input.status === 'in_progress'
				? {machineIds: input.machineIds ?? [], staffIds: input.staffIds ?? []}
				: {}),
			...(input.status === 'completed' && input.proofKey ? {proofKey: input.proofKey} : {}),
		});
		return this.getOrderById(input.orderId);
	}

	async cancelOrder(id: string, reason?: string): Promise<Order> {
		return this.updateOrderStatus({orderId: id, status: 'cancelled', staffNotes: reason});
	}

	async getMachineOptions(filters?: MachineOptionFilters): Promise<Page<MachineOption>> {
		const res = await httpClient.get<MachineListApiResponse>(
				`${ORDER_ENDPOINTS.machineList}${buildMachineOptionQuery(filters)}`);
		return {
			items: res.machines.map((m) => ({
				id: m.id,
				name: m.name,
				type: m.type.toLowerCase() as MachineType,
				inUse: m.inUse,
				currentOrderNumber: m.currentOrderNumber,
			})),
			nextCursor: res.nextCursor,
			prevCursor: res.prevCursor,
		};
	}

	async changeMachines(orderId: string, machineIds: string[]): Promise<Order> {
		await httpClient.patch<{ id: string }>(ORDER_ENDPOINTS.assignMachines, {orderId, machineIds});
		return this.getOrderById(orderId);
	}

	async getStaffOptions(filters?: StaffOptionFilters): Promise<Page<StaffOption>> {
		const res = await httpClient.get<StaffListApiResponse>(
				`${ORDER_ENDPOINTS.staffList}${buildStaffOptionQuery(filters)}`);
		return {
			items: res.staffs.map((s) => ({id: s.staffId, username: s.username, fullName: s.fullName})),
			nextCursor: res.nextCursor,
			prevCursor: res.prevCursor,
		};
	}

	async changeStaffs(orderId: string, staffIds: string[]): Promise<Order> {
		await httpClient.patch<{ id: string }>(ORDER_ENDPOINTS.assignStaffs, {orderId, staffIds});
		return this.getOrderById(orderId);
	}

	async requestAttachmentUpload(contentType: string, contentLength: number): Promise<SignedUploadTicket> {
		return httpClient.post<SignedUploadTicket>(ORDER_ENDPOINTS.attachmentUploadUrl, {contentType, contentLength});
	}

	async requestExport(request: OrderExportRequest): Promise<OrderExportTicket> {
		const res = await httpClient.post<OrderExportApiResponse>(ORDER_ENDPOINTS.export, {
			from: request.from,
			to: request.to,
			format: request.format.toUpperCase(),
			delimiter: request.delimiter.toUpperCase(),
			...(request.serviceIds.length > 0 ? {serviceIds: request.serviceIds} : {}),
		});
		return {exportId: res.exportId, expiresAt: toIso(res.expiresAt)};
	}

	async getExportDownload(exportId: string): Promise<OrderExportDownload> {
		const res = await httpClient.get<OrderExportDownloadApiResponse>(
				`${ORDER_ENDPOINTS.exportDownload}?kind=ORDER&exportId=${encodeURIComponent(exportId)}`);
		return {
			url: res.url,
			fileName: res.fileName,
			rowCount: res.rowCount,
			expiresAt: toIso(res.expiresAt),
		};
	}
}

export const orderRepository = new OrderRepositoryImpl();
