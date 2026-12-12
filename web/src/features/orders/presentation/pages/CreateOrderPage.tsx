/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import React, {useCallback, useEffect, useMemo, useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {
	ArrowRight,
	Check,
	GripVertical,
	Mail,
	MapPin,
	Minus,
	Phone,
	Plus,
	Search,
	Sparkles,
	Tag,
	Truck,
	User2,
	WashingMachine,
	X,
	Zap,
} from 'lucide-react';
import {
	Badge,
	Button,
	Card,
	DateTimePicker,
	Field,
	Input,
	Modal,
	PageHeader,
	Pagination,
	Select,
	Textarea,
	useToast,
} from '@/core/ui';
import {formatCurrency} from '@/core/utils/format';
import {usePlaceOrder, useServices} from '../useOrders';
import {usePhotoDrafts} from '../usePhotoDrafts';
import PhotoTiles from '../components/PhotoTiles';
import {MAX_ORDER_PHOTOS} from '../../domain/Order';
import {useCreateCustomer, useCustomerSearch} from '@/features/customers/presentation/useCustomers';
import type {Customer} from '@/features/customers/domain/Customer';
import {usePromotions} from '@/features/promotions/presentation/usePromotions';
import {usePromotionPreview} from '@/features/promotions/presentation/usePromotionPreview';
import {hasPromotionEnded, hasPromotionStarted, type Promotion} from '@/features/promotions/domain/Promotion';
import type {ClothingItem, ClothingType, PaymentMethod} from '../../domain/Order';
import {CLOTHING_TYPE_LABELS} from '../../domain/Order';

const CLOTHING_TYPES: ClothingType[] = [
	'shirt', 'pants', 'dress', 'jacket', 'bed_linen', 'towel', 'uniform', 'other',
];

const PAYMENT_METHODS: PaymentMethod[] = ['cash'];

function toLocalDatetimeValue(d: Date): string {
	const pad = (n: number) => String(n).padStart(2, '0');
	return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

function nowLocalDatetime(): string {
	return toLocalDatetimeValue(new Date());
}

function startOfTodayLocalDatetime(): string {
	const d = new Date();
	d.setHours(0, 0, 0, 0);
	return toLocalDatetimeValue(d);
}

function addHoursLocalDatetime(datetime: string, hours: number): string {
	return toLocalDatetimeValue(new Date(new Date(datetime).getTime() + hours * 3_600_000));
}

function initials(fullName: string): string {
	return fullName.split(' ').slice(0, 2).map((n) => n[0]).join('').toUpperCase();
}

export default function CreateOrderPage() {
	const navigate = useNavigate();
	const toast = useToast();
	const {placeOrder} = usePlaceOrder();
	const photos = usePhotoDrafts(MAX_ORDER_PHOTOS);
	const {createCustomer} = useCreateCustomer();
	const {services, loading: servicesLoading} = useServices();
	const {matches: customerMatches, searching: searchingCustomers, hasNext, hasPrev, search, goNext, goPrevious} =
		useCustomerSearch();
	const {
		promotions, loading: promotionsLoading,
		hasNext: promoHasNext, hasPrev: promoHasPrev, goNext: promoGoNext, goPrevious: promoGoPrevious,
	} = usePromotions();

	const [selectedServiceId, setSelectedServiceId] = useState('');
	const [priority, setPriority] = useState<'normal' | 'express'>('normal');
	const [paymentMethod, setPaymentMethod] = useState<'cash' | 'transfer' | 'qris'>('cash');
	const [items, setItems] = useState<ClothingItem[]>([
		{type: 'shirt', label: 'Shirt / Blouse', quantity: 0},
	]);
	const [weightKg, setWeightKg] = useState<number | ''>('');
	const [submitting, setSubmitting] = useState(false);
	const [pickedUpImmediately, setPickedUpImmediately] = useState(false);
	const [success, setSuccess] = useState(false);
	const [phoneSearch, setPhoneSearch] = useState('');
	const [nameSearch, setNameSearch] = useState('');
	const [searchModalOpen, setSearchModalOpen] = useState(false);
	const [selectedCustomerId, setSelectedCustomerId] = useState<string | undefined>(undefined);
	const [registerPromptOpen, setRegisterPromptOpen] = useState(false);
	// An ordered array, not a map keyed by code, for two reasons: the picker is paginated (see usePromotions())
	// so a code selected on one page must not vanish from this list/the preview/the removable chip list the
	// moment the user pages away from wherever it happened to be shown — and the order itself is meaningful,
	// since it is what the backend chains the discount basis on for stacked codes (drag the chips to reorder).
	const [selectedPromotions, setSelectedPromotions] = useState<Promotion[]>([]);
	// A separate in-progress copy for the picker modal — checking boxes only edits this draft, so
	// `/promotion/preview` (keyed on the committed list) doesn't re-fire on every single click while the
	// user is still deciding; it only sees the result once they click Done and the draft is committed.
	const [draftPromotions, setDraftPromotions] = useState<Promotion[]>([]);
	const [draggedPromoIndex, setDraggedPromoIndex] = useState<number | null>(null);
	const [promoModalOpen, setPromoModalOpen] = useState(false);
	const [form, setForm] = useState({
		customerName: '',
		customerPhone: '',
		customerEmail: '',
		customerAddress: '',
		pickupDate: nowLocalDatetime(),
		estimatedDelivery: '',
		notes: '',
	});

	const update = (key: keyof typeof form) => (
		e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>,
	) => setForm((prev) => ({...prev, [key]: e.target.value}));

	// Editing a customer field by hand after picking a match means the order no longer maps 1:1
	// to that customer record, so the link is dropped and the fields become a plain walk-in entry.
	const updateCustomerField = (key: 'customerName' | 'customerPhone' | 'customerEmail' | 'customerAddress') => (
		e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>,
	) => {
		setSelectedCustomerId(undefined);
		setForm((prev) => ({...prev, [key]: e.target.value}));
	};

	const service = useMemo(
		() => services.find((s) => s.id === selectedServiceId),
		[services, selectedServiceId],
	);
	const express = priority === 'express' ? service?.express ?? null : null;
	const turnaroundHours = service ? express?.hours ?? service.estimatedHours : 0;

	const totalQty = useMemo(
		() => items.reduce((sum, i) => sum + i.quantity, 0),
		[items],
	);

	const subtotal = useMemo(() => {
		if (!service) return 0;
		const qty = service.unit === 'kg' ? Number(weightKg) || 0 : totalQty;
		return Math.round(service.pricePerUnit * (express?.multiplier ?? 1) * qty);
	}, [service, weightKg, totalQty, express]);

	const selectedPromoCodes = useMemo(() => selectedPromotions.map((p) => p.code), [selectedPromotions]);
	const draftPromoSet = useMemo(() => new Set(draftPromotions.map((p) => p.code)), [draftPromotions]);

	const anyNonCombinableDrafted = useMemo(
		() => draftPromotions.some((p) => !p.combinable),
		[draftPromotions],
	);

	// Mirrors the backend's own eligibility checks (`PromotionDomain.rejectionAt`/`rejectionFor`) for the ones
	// this page can already evaluate client-side, so a doomed pick is caught here instead of surfacing as a
	// 400 on submit. Stacking/redemption-order maths still only happen server-side — this is eligibility only.
	const promoEligibilityIssue = useCallback((promo: Promotion): string | null => {
		// usePromotions() already filters out not-yet-started/expired promotions, but this stays as a
		// defensive second check — a selected code auto-drops via the effect below the instant it goes
		// stale (clock skew, a stale fetch, etc.) rather than assuming the list is always current.
		if (!hasPromotionStarted(promo)) return 'not started yet';
		if (hasPromotionEnded(promo)) return 'expired';
		if (promo.remainingUsage !== undefined && promo.remainingUsage <= 0) return 'usage limit reached';
		if (promo.minSubtotal && subtotal < promo.minSubtotal) {
			return `needs a subtotal of at least ${formatCurrency(promo.minSubtotal)}`;
		}
		return null;
	}, [subtotal]);

	const promoDisabledReason = useCallback((promo: Promotion): string | null => {
		if (draftPromoSet.has(promo.code)) return null;
		const eligibilityIssue = promoEligibilityIssue(promo);
		if (eligibilityIssue) return eligibilityIssue;
		if (anyNonCombinableDrafted) return 'cannot combine with the selected code';
		if (!promo.combinable && draftPromotions.length > 0) return 'cannot be combined with other codes';
		return null;
	}, [draftPromoSet, draftPromotions.length, anyNonCombinableDrafted, promoEligibilityIssue]);

	// Checkboxes in the picker only ever edit the draft — see `draftPromotions` above.
	const toggleDraftPromo = (promo: Promotion) =>
		setDraftPromotions((prev) => (
			prev.some((p) => p.code === promo.code)
				? prev.filter((p) => p.code !== promo.code)
				: [...prev, promo]
		));

	const openPromoModal = () => {
		setDraftPromotions(selectedPromotions);
		setPromoModalOpen(true);
	};

	// Closing via the X/backdrop discards the draft — only "Done" commits it. Without this, checking a box
	// and then dismissing the modal any other way would silently keep the pick.
	const cancelPromoModal = () => setPromoModalOpen(false);

	const confirmPromoModal = () => {
		setSelectedPromotions(draftPromotions);
		setPromoModalOpen(false);
	};

	// The chip's own remove button acts immediately on the committed list — there is no "Done" step once
	// a code is already applied outside the picker.
	const removeSelectedPromo = (promo: Promotion) =>
		setSelectedPromotions((prev) => prev.filter((p) => p.code !== promo.code));

	const reorderPromo = (fromIndex: number, toIndex: number) =>
		setSelectedPromotions((prev) => {
			if (fromIndex === toIndex) return prev;
			const next = [...prev];
			const [moved] = next.splice(fromIndex, 1);
			next.splice(toIndex, 0, moved);
			return next;
		});

	// A selected code can go stale without the user touching it — e.g. lowering the quantity drops the
	// subtotal below its minSubtotal, or it simply expires while the form is open. Drop it automatically
	// rather than letting a doomed promoCodes entry ride along to submit. Re-checked against the promotion
	// snapshot captured at selection time, not the current page's `promotions` — the selected one may no
	// longer even be on the visible page. Filtering (not rebuilding) preserves the user's chosen order.
	useEffect(() => {
		setSelectedPromotions((prev) => prev.filter((promo) => !promoEligibilityIssue(promo)));
	}, [subtotal, promoEligibilityIssue]);

	useEffect(() => {
		setDraftPromotions((prev) => prev.filter((promo) => !promoEligibilityIssue(promo)));
	}, [subtotal, promoEligibilityIssue]);

	// Real, server-computed discount — chained in the exact order the chips are arranged in, via
	// `/promotion/preview`, which runs the same rules `/internal/promotion/redemption` does at order time.
	const {results: promoPreviews, totalDiscount: estimatedDiscount, loading: previewLoading} =
		usePromotionPreview(selectedPromotions, subtotal);

	const promoPreviewByCode = useMemo(
		() => new Map(promoPreviews.map((p) => [p.code, p])),
		[promoPreviews],
	);

	const total = Math.max(0, subtotal - estimatedDiscount);

	const autoDelivery = useCallback(
		(pickup: string) => {
			if (!service || !pickup) return '';
			return addHoursLocalDatetime(pickup, turnaroundHours);
		},
		[service, turnaroundHours],
	);

	const resetEstimatedDelivery = () => setForm((prev) => ({...prev, estimatedDelivery: ''}));

	const handlePickupChange = (val: string) => {
		setForm((prev) => ({...prev, pickupDate: val, estimatedDelivery: ''}));
	};

	const addItem = () =>
		setItems((prev) => [...prev, {type: 'shirt', label: CLOTHING_TYPE_LABELS.shirt, quantity: 1}]);

	const removeItem = (idx: number) =>
		setItems((prev) => prev.filter((_, i) => i !== idx));

	const updateItem = (idx: number, field: keyof ClothingItem, value: string | number) =>
		setItems((prev) =>
			prev.map((item, i) => {
				if (i !== idx) return item;
				if (field === 'type') {
					const t = value as ClothingType;
					return {...item, type: t, label: CLOTHING_TYPE_LABELS[t]};
				}
				return {...item, [field]: value};
			}),
		);

	// Phone takes priority when both fields are filled — it is the more specific lookup (exact match
	// on the blind index) while name is a prefix search likely to return more results.
	const searchCustomers = async () => {
		const phone = phoneSearch.trim();
		const name = nameSearch.trim();
		if (!phone && !name) return;
		setSearchModalOpen(true);
		await search(phone ? {phone} : {name});
	};

	const selectCustomer = (customer: Customer) => {
		setForm((prev) => ({
			...prev,
			customerName: customer.fullName,
			customerPhone: customer.phone,
			customerEmail: customer.email ?? '',
			customerAddress: customer.address,
		}));
		setSelectedCustomerId(customer.id);
		setSearchModalOpen(false);
		setPhoneSearch('');
		setNameSearch('');
	};

	const clearSelectedCustomer = () => setSelectedCustomerId(undefined);

	const submit = (e: React.SubmitEvent<HTMLFormElement>) => {
		e.preventDefault();
		if (!service) return;
		if (!selectedCustomerId) {
			setRegisterPromptOpen(true);
			return;
		}
		void submitOrder(selectedCustomerId);
	};

	const registerAndSubmit = async () => {
		setRegisterPromptOpen(false);
		setSubmitting(true);
		try {
			const customer = await createCustomer({
				fullName: form.customerName,
				phone: form.customerPhone,
				email: form.customerEmail.trim() || undefined,
				address: form.customerAddress,
			});
			setSelectedCustomerId(customer.id);
			await submitOrder(customer.id);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Gagal mendaftarkan pelanggan. Coba lagi.');
			setSubmitting(false);
		}
	};

	const continueAsNonMember = () => {
		setRegisterPromptOpen(false);
		void submitOrder(undefined);
	};

	const submitOrder = async (customerId: string | undefined) => {
		if (!service) return;
		setSubmitting(true);
		try {
			await placeOrder({
				customerId,
				customerName: form.customerName,
				customerPhone: form.customerPhone,
				customerEmail: form.customerEmail.trim() || undefined,
				customerAddress: form.customerAddress,
				serviceId: service.id,
				items,
				quantity: totalQty,
				weightKg: weightKg === '' ? undefined : Number(weightKg),
				priority: express ? 'express' : 'normal',
				paymentMethod,
				pickupDate: form.pickupDate,
				estimatedDelivery: form.estimatedDelivery || autoDelivery(form.pickupDate),
				notes: form.notes,
				promoCodes: selectedPromoCodes.length > 0 ? selectedPromoCodes : undefined,
				pickedUpImmediately,
			}, photos.files);
			setSuccess(true);
			setTimeout(() => navigate('/orders/history'), 1200);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Gagal membuat order. Coba lagi.');
			setSubmitting(false);
		}
	};

	if (servicesLoading) {
		return (
			<div className="center-box">
				<WashingMachine size={28} className="spin"/>
				<span>Loading services…</span>
			</div>
		);
	}

	if (success) {
		return (
			<div className="center-box" style={{flexDirection: 'column', gap: 16, paddingTop: 80}}>
				<div className="success-circle"><Check size={32}/></div>
				<h2>Order created successfully!</h2>
				<p className="muted">Redirecting to order history…</p>
			</div>
		);
	}

	return (
		<>
			<PageHeader
				title="Create new order"
				description="Fill in the details below to schedule the laundry service."
			/>

			<form onSubmit={submit}>
				<div className="order-layout">
					<div className="stack">
						<Card title="1. Choose service" subtitle="Select the required care type.">
							<div className="service-grid">
								{services.map((s) => (
									<button
										key={s.id}
										type="button"
										className={`service-card ${service?.id === s.id ? 'service-card--selected' : ''}`}
										onClick={() => {
											setSelectedServiceId(s.id);
											if (!s.express) setPriority('normal');
											resetEstimatedDelivery();
										}}
									>
										<div className="service-card__top">
											<span className="service-card__icon"><Sparkles size={16}/></span>
											{s.popular && <Badge tone="info">Popular</Badge>}
										</div>
										<strong>{s.name}</strong>
										<p>{s.description}</p>
										<div className="row row--between mt-16">
                      <span className="service-card__price">
                        {formatCurrency(s.pricePerUnit)}<small> / {s.unit}</small>
                      </span>
											<span className="muted" style={{fontSize: 11}}>
												~{s.estimatedHours}h{s.express && ` · ⚡ ~${s.express.hours}h`}
											</span>
										</div>
									</button>
								))}
							</div>

							<div className="priority-row mt-16">
                <span className="field__label" style={{fontSize: 13, fontWeight: 600, color: 'var(--text-muted)'}}>
                  Work priority
                </span>
								<div className="priority-toggle">
									<button
										type="button"
										className={`priority-btn ${express ? '' : 'priority-btn--active'}`}
										onClick={() => {
											setPriority('normal');
											resetEstimatedDelivery();
										}}
									>
										<WashingMachine size={14}/> Normal
									</button>
									<button
										type="button"
										className={`priority-btn priority-btn--express ${express ? 'priority-btn--active priority-btn--express-active' : ''}`}
										disabled={!!service && !service.express}
										title={service && !service.express ? 'This service does not offer express' : undefined}
										onClick={() => {
											setPriority('express');
											resetEstimatedDelivery();
										}}
									>
										<Zap size={14}/> Express
										{service?.express && (
											<Badge tone="warning">×{service.express.multiplier}</Badge>
										)}
									</button>
								</div>
							</div>
						</Card>

						<Card title="2. Customer details" subtitle="Enter or look up the customer.">
							<div className="form-grid">
								<Field label="Find by phone number" htmlFor="phoneSearch">
									<div className="input-with-icon">
										<Phone size={16}/>
										<Input
											id="phoneSearch"
											type="tel"
											value={phoneSearch}
											onChange={(e) => setPhoneSearch(e.target.value)}
											placeholder="07XXXXXXXXX"
										/>
									</div>
								</Field>
								<Field label="Find by name" htmlFor="nameSearch">
									<div className="input-with-icon">
										<User2 size={16}/>
										<Input
											id="nameSearch"
											value={nameSearch}
											onChange={(e) => setNameSearch(e.target.value)}
											placeholder="Start typing a name…"
										/>
									</div>
								</Field>
							</div>

							<Button type="button" variant="ghost"
							        disabled={searchingCustomers || (!phoneSearch.trim() && !nameSearch.trim())}
							        onClick={() => void searchCustomers()} style={{marginBottom: 16}}>
								<Search size={15}/> Search customer
							</Button>

							{selectedCustomerId && (
								<div className="customer-linked-chip">
									<Check size={13}/> Linked to an existing customer
									<button type="button" onClick={clearSelectedCustomer}>
										<X size={13}/> Clear
									</button>
								</div>
							)}

							<div className="form-grid">
								<Field label="Customer name" htmlFor="custName">
									<div className="input-with-icon">
										<User2 size={16}/>
										<Input
											id="custName"
											required
											value={form.customerName}
											onChange={updateCustomerField('customerName')}
											placeholder="Full name"
										/>
									</div>
								</Field>
								<Field label="Telephone" htmlFor="custPhone">
									<div className="input-with-icon">
										<Phone size={16}/>
										<Input
											id="custPhone"
											type="tel"
											required
											value={form.customerPhone}
											onChange={updateCustomerField('customerPhone')}
											placeholder="07XXXXXXXXX"
										/>
									</div>
								</Field>
							</div>
							<Field label="Email" htmlFor="custEmail" hint="Optional — the customer is emailed when the order is completed">
								<div className="input-with-icon">
									<Mail size={16}/>
									<Input
										id="custEmail"
										type="email"
										value={form.customerEmail}
										onChange={updateCustomerField('customerEmail')}
										placeholder="name@example.com"
									/>
								</div>
							</Field>
							<Field label="Pickup address" htmlFor="custAddr">
								<div className="input-with-icon">
									<MapPin size={16}/>
									<Input
										id="custAddr"
										required
										value={form.customerAddress}
										onChange={updateCustomerField('customerAddress')}
										placeholder="e.g. 10 High Street, City"
									/>
								</div>
							</Field>
						</Card>

						<Card title="3. Garment details" subtitle="Add garment types and quantities.">
							<div className="items-list">
								{items.map((item, idx) => (
									<div key={idx} className="item-row">
										<Select
											value={item.type}
											onChange={(e) => updateItem(idx, 'type', e.target.value)}
											style={{flex: 1}}
										>
											{CLOTHING_TYPES.map((t) => (
												<option key={t} value={t}>{CLOTHING_TYPE_LABELS[t]}</option>
											))}
										</Select>
										<div className="quantity-control" style={{width: 140}}>
											<button
												type="button"
												onClick={() => updateItem(idx, 'quantity', Math.max(1, item.quantity - 1))}
											>
												<Minus size={14}/>
											</button>
											<Input
												type="number"
												min={1}
												max={99}
												value={item.quantity}
												onChange={(e) => updateItem(idx, 'quantity', Number(e.target.value))}
											/>
											<button
												type="button"
												onClick={() => updateItem(idx, 'quantity', Math.min(99, item.quantity + 1))}
											>
												<Plus size={14}/>
											</button>
										</div>
										{items.length > 1 && (
											<button type="button" className="icon-btn icon-btn--danger"
											        onClick={() => removeItem(idx)}>
												×
											</button>
										)}
									</div>
								))}
							</div>
							<Button type="button" variant="ghost" onClick={addItem} style={{marginTop: 10}}>
								<Plus size={14}/> Add garment type
							</Button>

							<Field label="Estimated weight (kg)" htmlFor="weight"
							       hint={service?.unit === 'kg'
								       ? 'Required for per-kg services — recalculated at weighing'
								       : 'Optional — for reference only, this service is not priced by weight'}>
								<Input
									id="weight"
									type="number"
									required={service?.unit === 'kg'}
									step="0.1"
									min="0.1"
									value={weightKg}
									onChange={(e) => setWeightKg(e.target.value === '' ? '' : Number(e.target.value))}
									placeholder="e.g. 3.5"
									style={{maxWidth: 160}}
								/>
							</Field>

							<Field label="Special notes" htmlFor="notes" hint="Optional — instructions for the team">
								<Textarea
									id="notes"
									value={form.notes}
									onChange={update('notes')}
									placeholder="e.g. separate whites, no softener"
									rows={2}
								/>
							</Field>
						</Card>

						<Card title="4. Schedule & payment" subtitle="Choose the dates and payment method.">
							<div className="form-grid">
								<Field label="Pickup date & time" htmlFor="pickup">
									<DateTimePicker
										id="pickup"
										label="pickup date and time"
										value={form.pickupDate}
										onChange={handlePickupChange}
										min={startOfTodayLocalDatetime()}
										clearable={false}
									/>
								</Field>
								<Field label="Estimated completion" htmlFor="delivery">
									<DateTimePicker
										id="delivery"
										label="estimated completion"
										value={form.estimatedDelivery || autoDelivery(form.pickupDate)}
										onChange={(val) => setForm((prev) => ({...prev, estimatedDelivery: val}))}
										min={form.pickupDate}
										clearable={false}
									/>
								</Field>
							</div>

							<Field label="Payment method">
								<div className="payment-grid">
									{PAYMENT_METHODS.map((method) => (
										<button
											key={method}
											type="button"
											className={`payment-btn ${paymentMethod === method ? 'payment-btn--active' : ''}`}
											onClick={() => setPaymentMethod(method)}
										>
											{method === 'cash' && '💵'}
											{method === 'transfer' && '🏦'}
											{method === 'qris' && '📱'}
											<span>{method === 'cash' ? 'Cash' : method === 'transfer' ? 'Bank transfer' : 'QRIS'}</span>
										</button>
									))}
								</div>
							</Field>
						</Card>

						<Card title="5. Promotions" subtitle="Optionally apply one or more promo codes.">
							<Button type="button" variant="ghost" disabled={promotionsLoading}
							        onClick={openPromoModal}>
								<Tag size={15}/> Select promotions
							</Button>

							{selectedPromotions.length > 0 && (
								<div className="promo-chip-list">
									{selectedPromotions.map((promo, index) => {
										const preview = promoPreviewByCode.get(promo.code);
										const rejected = !!preview && !preview.applied;
										return (
											<span
												key={promo.code}
												className={`promo-chip ${rejected ? 'promo-chip--rejected' : ''}`}
												draggable
												onDragStart={() => setDraggedPromoIndex(index)}
												onDragEnd={() => setDraggedPromoIndex(null)}
												onDragOver={(e) => e.preventDefault()}
												onDrop={(e) => {
													e.preventDefault();
													if (draggedPromoIndex !== null) reorderPromo(draggedPromoIndex, index);
												}}
												title={rejected ? preview.message : undefined}
											>
												<GripVertical size={11} className="promo-chip__handle"/>
												{promo.code}
												{preview?.applied && (
													<span className="promo-chip__amount">
                              −{formatCurrency(preview.discountAmount)}
                            </span>
												)}
												<button type="button" onClick={() => removeSelectedPromo(promo)}>
													<X size={12}/>
												</button>
											</span>
										);
									})}
								</div>
							)}
							{previewLoading && (
								<p className="muted" style={{fontSize: 12, marginTop: 8}}>Calculating discount…</p>
							)}
						</Card>

						<Card title="6. Photos" subtitle={`Optional — up to ${MAX_ORDER_PHOTOS} photos of the garments at drop-off.`}
						      actions={<span className="muted photo-count">{photos.drafts.length}/{MAX_ORDER_PHOTOS}</span>}>
							<PhotoTiles
								photos={photos.drafts}
								max={MAX_ORDER_PHOTOS}
								disabled={submitting}
								onAdd={(files) => {
									if (photos.add(files) > 0) toast.error(`Some files were skipped. An order takes up to ${MAX_ORDER_PHOTOS} images.`);
								}}
								onRemove={photos.remove}
							/>
						</Card>
					</div>

					<aside className="stack" style={{position: 'sticky', top: 80, alignSelf: 'start'}}>
						<Card title="Order summary">
							{service && (
								<div className="summary-service">
									<div className="order-icon"><WashingMachine size={18}/></div>
									<div>
										<strong>{service.name}</strong>
										<span>
                      {express ? '⚡ Express' : 'Normal'} · ~{turnaroundHours}h
                    </span>
									</div>
								</div>
							)}

							<div className="summary-line">
								<span>Unit price</span>
								<span>
                  {service ? `${formatCurrency(service.pricePerUnit * (express?.multiplier ?? 1))} / ${service.unit}` : '—'}
                </span>
							</div>
							<div className="summary-line">
								<span>Quantity</span>
								<span>
                  {service?.unit === 'kg' ? `${Number(weightKg) || 0} kg` : `${totalQty} pcs`}
                </span>
							</div>
							<div className="summary-line">
								<span>Subtotal</span>
								<span>{formatCurrency(subtotal)}</span>
							</div>
							{estimatedDiscount > 0 && (
								<div className="summary-line">
									<span>Promo discount</span>
									<span className="promo-success">−{formatCurrency(estimatedDiscount)}</span>
								</div>
							)}
							<div className="summary-line">
								<span>Pickup & delivery</span>
								<span className="summary-free">Free</span>
							</div>

							<div className="summary-total">
								<span>Total</span>
								<span>{formatCurrency(total)}</span>
							</div>

							<div style={{
								marginTop: 6,
								color: 'var(--text-muted)',
								fontSize: 12,
								display: 'flex',
								alignItems: 'center',
								gap: 6
							}}>
								<Truck size={13}/>
								{paymentMethod === 'cash' ? 'Pay cash at pickup' : paymentMethod === 'transfer' ? 'Transfer to outlet account' : 'Scan QRIS at outlet'}
							</div>

							<label className="row" style={{gap: 6, fontSize: 13, marginTop: 14, cursor: 'pointer'}}>
								<input
									type="checkbox"
									checked={pickedUpImmediately}
									onChange={(e) => setPickedUpImmediately(e.target.checked)}
								/>
								Mark as picked up immediately
							</label>

							<Button block type="submit" disabled={submitting || !service || !form.customerName}
							        style={{marginTop: 12}}>
								{submitting ? 'Creating order…' : <><Check size={16}/> Create order <ArrowRight
									size={16}/></>}
							</Button>
						</Card>

						<Card className="help-card">
							<p className="muted" style={{fontSize: 13}}>Need help? Contact our team.</p>
							<a href="tel:+6281234567890"
							   style={{
								   display: 'inline-flex',
								   alignItems: 'center',
								   gap: 6,
								   marginTop: 8,
								   fontSize: 14
							   }}>
								<Phone size={14}/> 0812-3456-7890
							</a>
						</Card>
					</aside>
				</div>
			</form>

			<Modal open={registerPromptOpen} onClose={() => setRegisterPromptOpen(false)} title="Register customer?" size="sm">
				<p className="muted" style={{fontSize: 13}}>
					{form.customerName || 'This customer'} is not a registered member. Register them first so their orders
					are linked to a customer record?
				</p>
				<Button block type="button" style={{marginTop: 16}} onClick={() => void registerAndSubmit()}>
					Yes, register and create order
				</Button>
				<Button block type="button" variant="ghost" style={{marginTop: 8}} onClick={continueAsNonMember}>
					No, continue as non-member
				</Button>
			</Modal>

			<Modal open={searchModalOpen} onClose={() => setSearchModalOpen(false)} title="Select a customer" size="sm">
				{searchingCustomers ? (
					<div className="center-box" style={{padding: '24px 0', minHeight: 0}}>
						<WashingMachine size={22} className="spin"/>
						<span>Searching…</span>
					</div>
				) : customerMatches.length > 0 ? (
					<>
						<div className="customer-match-list">
							{customerMatches.map((c) => (
								<button key={c.id} type="button" className="customer-match"
								        onClick={() => selectCustomer(c)}>
									<div className="customer-avatar">{initials(c.fullName)}</div>
									<div className="customer-match__info">
										<strong>{c.fullName}</strong>
										<span>{c.phone}{c.address ? ` · ${c.address}` : ''}</span>
									</div>
								</button>
							))}
						</div>
						{(hasNext || hasPrev) && (
							<Pagination
								hasNext={hasNext} hasPrev={hasPrev}
								onNext={() => void goNext()} onPrev={() => void goPrevious()}
								loading={searchingCustomers}
							/>
						)}
					</>
				) : (
					<p className="muted" style={{fontSize: 13}}>
						No matching customer found — you can still fill in the details manually for a walk-in order.
					</p>
				)}
			</Modal>

			<Modal open={promoModalOpen} onClose={cancelPromoModal} title="Select promotions" size="sm">
				{promotionsLoading && promotions.length === 0 ? (
					<div className="center-box" style={{padding: '24px 0', minHeight: 0}}>
						<WashingMachine size={22} className="spin"/>
						<span>Loading promotions…</span>
					</div>
				) : promotions.length > 0 ? (
					<>
						<div className="promo-option-list">
							{promotions.map((promo) => {
								const disabledReason = promoDisabledReason(promo);
								const checked = draftPromoSet.has(promo.code);
								return (
									<label
										key={promo.code}
										className={`promo-option ${disabledReason ? 'promo-option--disabled' : ''}`}
									>
										<input
											type="checkbox"
											checked={checked}
											disabled={disabledReason !== null}
											onChange={() => toggleDraftPromo(promo)}
										/>
										<div className="promo-option__info">
											<strong>{promo.code} — {promo.name}</strong>
											<span>
                        {promo.percentage ? `${promo.percentage}% off` : formatCurrency(promo.amount ?? 0) + ' off'}
												{promo.minSubtotal ? ` · min. ${formatCurrency(promo.minSubtotal)}` : ''}
												{disabledReason ? ` · ${disabledReason}` : ''}
                      </span>
										</div>
									</label>
								);
							})}
						</div>
						{(promoHasNext || promoHasPrev) && (
							<Pagination
								hasNext={promoHasNext} hasPrev={promoHasPrev}
								onNext={() => void promoGoNext()} onPrev={() => void promoGoPrevious()}
								loading={promotionsLoading}
							/>
						)}
					</>
				) : (
					<p className="muted" style={{fontSize: 13}}>No active promotions right now.</p>
				)}
				<Button block type="button" style={{marginTop: 16}} onClick={confirmPromoModal}>
					Done
				</Button>
			</Modal>
		</>
	);
}
