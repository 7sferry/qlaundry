/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import type {OrderMachine} from './Machine';
import type {OrderStaff} from './OrderStaff';

export type OrderStatus =
		| 'pending'
		| 'confirmed'
		| 'picked_up'
		| 'in_progress'
		| 'ready'
		| 'out_for_delivery'
		| 'completed'
		| 'cancelled';

export type OrderPriority = 'normal' | 'express';
export type PaymentMethod = 'cash' | 'transfer' | 'qris';
export type PaymentStatus = 'unpaid' | 'partial' | 'paid';

export type ClothingType =
		| 'shirt'
		| 'pants'
		| 'dress'
		| 'jacket'
		| 'bed_linen'
		| 'towel'
		| 'uniform'
		| 'other';

export interface ClothingItem {
	type: ClothingType;
	label: string;
	quantity: number;
}

export type OrderAttachmentType = 'drop_off' | 'completion_proof';

export interface OrderAttachment {
	id: string;
	type: OrderAttachmentType;
	url: string | null;
	createdAt: string;
}

export const MAX_ORDER_PHOTOS = 3;

export const ORDER_ATTACHMENT_TYPE_LABELS: Record<OrderAttachmentType, string> = {
	drop_off: 'At drop-off',
	completion_proof: 'Proof of completion',
};

export interface AppliedPromotion {
	promotionId: string;
	code: string;
	discountAmount: number;
}

export interface Order {
	id: string;
	orderNumber: string;
	customerId?: string;
	customerName: string;
	customerPhone: string;
	customerAddress: string;
	serviceId: string;
	serviceName: string;
	items: ClothingItem[];
	quantity: number;
	weightKg?: number;
	subtotal: number;
	discount: number;
	promotions: AppliedPromotion[];
	totalPrice: number;
	priority: OrderPriority;
	paymentMethod: PaymentMethod;
	paymentStatus: PaymentStatus;
	status: OrderStatus;
	notes?: string;
	staffNotes?: string;
	createdAt: string;
	pickupDate: string;
	estimatedDelivery: string;
	completedAt?: string;
	machines?: OrderMachine[];
	staffs?: OrderStaff[];
	attachments?: OrderAttachment[];
}

export interface CreateOrderInput {
	customerId?: string;
	customerName: string;
	customerPhone: string;
	customerEmail?: string;
	customerAddress: string;
	serviceId: string;
	items: ClothingItem[];
	quantity: number;
	weightKg?: number;
	priority: OrderPriority;
	paymentMethod: PaymentMethod;
	pickupDate: string;
	estimatedDelivery: string;
	notes?: string;
	promoCodes?: string[];
	/** Skips straight to `PICKED_UP` after creation — handled server-side in one call, not by chaining status-update requests. */
	pickedUpImmediately?: boolean;
	attachmentKeys?: string[];
}

export interface UpdateOrderStatusInput {
	orderId: string;
	status: OrderStatus;
	staffNotes?: string;
	machineIds?: string[];
	staffIds?: string[];
	proofKey?: string;
}

export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
	pending: 'Pending',
	confirmed: 'Confirmed',
	picked_up: 'Picked Up',
	in_progress: 'In Progress',
	ready: 'Ready',
	out_for_delivery: 'Out for Delivery',
	completed: 'Completed',
	cancelled: 'Cancelled',
};

export const CLOTHING_TYPE_LABELS: Record<ClothingType, string> = {
	shirt: 'Shirt / Blouse',
	pants: 'Pants / Shorts',
	dress: 'Dress / Skirt',
	jacket: 'Jacket / Coat',
	bed_linen: 'Bed Linen',
	towel: 'Towel',
	uniform: 'Uniform',
	other: 'Other',
};
