/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import {useCallback, useEffect, useRef, useState} from 'react';
import {useNavigate, useSearchParams} from 'react-router-dom';
import {FileSpreadsheet, FileText, MoreHorizontal, Package, PackagePlus, Search, Users, WashingMachine, X,} from 'lucide-react';
import {
	Badge,
	type BadgeTone,
	Button,
	Card,
	ConfirmDialog,
	Drawer,
	Field,
	Input,
	Loading,
	PageHeader,
	Pagination,
	Select,
	useToast
} from '@/core/ui';
import {DEFAULT_PAGE_SIZE, PAGE_SIZE_OPTIONS, type SortDirection} from '@/core/pagination/Pagination';
import {formatCurrency, formatDatetime, formatRelative} from '@/core/utils/format';
import {useAuth} from '@/features/auth/presentation/useAuth';
import {useMachineOptions, useOrderExport, useOrders, useStaffOptions} from '../useOrders';
import MachinePickerModal from '../components/MachinePickerModal';
import StaffPickerModal from '../components/StaffPickerModal';
import CompleteOrderModal from '../components/CompleteOrderModal';
import OrderPhotoImage from '../components/OrderPhotoImage';
import PhotoLightbox from '../components/PhotoLightbox';
import ExportOrdersModal from '../components/ExportOrdersModal';
import type {OrderExportRange} from '../../domain/OrderExport';
import type {Order, OrderAttachment, OrderStatus} from '../../domain/Order';
import {CLOTHING_TYPE_LABELS, ORDER_ATTACHMENT_TYPE_LABELS, ORDER_STATUS_LABELS} from '../../domain/Order';
import {MACHINE_TYPE_LABELS} from '../../domain/Machine';
import type {OrderSortBy} from '../../domain/OrderRepository';

const SORT_OPTIONS: { value: string; sortBy: OrderSortBy; sortDir: SortDirection; label: string }[] = [
	{value: 'id-desc', sortBy: 'id', sortDir: 'desc', label: 'Newest first'},
	{value: 'id-asc', sortBy: 'id', sortDir: 'asc', label: 'Oldest first'},
	{value: 'name-asc', sortBy: 'name', sortDir: 'asc', label: 'Customer A→Z'},
	{value: 'name-desc', sortBy: 'name', sortDir: 'desc', label: 'Customer Z→A'},
];

type FilterStatus = 'all' | OrderStatus;

function statusTone(status: OrderStatus): BadgeTone {
	if (status === 'completed') return 'success';
	if (['in_progress', 'picked_up', 'confirmed'].includes(status)) return 'info';
	if (status === 'ready' || status === 'out_for_delivery') return 'warning';
	if (status === 'cancelled') return 'neutral';
	return 'warning';
}

const NEXT_STATUS: Partial<Record<OrderStatus, OrderStatus>> = {
	pending: 'confirmed',
	confirmed: 'picked_up',
	picked_up: 'in_progress',
	in_progress: 'ready',
	ready: 'out_for_delivery',
	out_for_delivery: 'completed',
};

const NEXT_STATUS_LABEL: Partial<Record<OrderStatus, string>> = {
	pending: 'Confirm',
	confirmed: 'Picked up',
	picked_up: 'Start process',
	in_progress: 'Mark ready',
	ready: 'Dispatch',
	out_for_delivery: 'Complete',
};

function isoDate(date: Date): string {
	const month = String(date.getMonth() + 1).padStart(2, '0');
	const day = String(date.getDate()).padStart(2, '0');
	return `${date.getFullYear()}-${month}-${day}`;
}

function defaultExportRange(from: string, to: string): OrderExportRange {
	const today = new Date();
	return {
		from: from || isoDate(new Date(today.getFullYear(), today.getMonth(), 1)),
		to: to || isoDate(today),
	};
}

function orderPhotos(order: Order): OrderAttachment[] {
	const photos = order.attachments ?? [];
	return [
		...photos.filter((photo) => photo.type === 'drop_off'),
		...photos.filter((photo) => photo.type === 'completion_proof'),
	];
}

interface MachinePickerTarget {
	order: Order;
	mode: 'start' | 'change';
}

interface StaffPickerTarget {
	order: Order;
	mode: 'start' | 'change';
	machineIds: string[];
}

export default function OrderHistoryPage() {
	const navigate = useNavigate();
	const {
		orders, loading, hasNext, hasPrev, refresh, goNext, goPrevious, loadOrder, updateStatus, completeOrder,
		changeMachines, changeStaffs, cancelOrder, viewInvoice,
	} = useOrders();
	const machineOptions = useMachineOptions();
	const staffOptions = useStaffOptions();
	const {user} = useAuth();
	const toast = useToast();
	const [pickerTarget, setPickerTarget] = useState<MachinePickerTarget | null>(null);
	const [pickerSession, setPickerSession] = useState(0);
	const [pickerSubmitting, setPickerSubmitting] = useState(false);
	const [staffTarget, setStaffTarget] = useState<StaffPickerTarget | null>(null);
	const [staffSession, setStaffSession] = useState(0);
	const [staffSubmitting, setStaffSubmitting] = useState(false);
	const [completeTarget, setCompleteTarget] = useState<Order | null>(null);
	const [completeSession, setCompleteSession] = useState(0);
	const [completing, setCompleting] = useState(false);
	const [lightboxIndex, setLightboxIndex] = useState<number | null>(null);
	const [exportRange, setExportRange] = useState<OrderExportRange | null>(null);
	const [exporting, setExporting] = useState(false);
	const {requestExport} = useOrderExport();

	const [search, setSearch] = useState('');
	const [openingInvoice, setOpeningInvoice] = useState(false);
	const [filterStatus, setFilterStatus] = useState<FilterStatus>('all');
	const [dateFrom, setDateFrom] = useState('');
	const [dateTo, setDateTo] = useState('');
	const [sortBy, setSortBy] = useState<OrderSortBy>('id');
	const [sortDir, setSortDir] = useState<SortDirection>('desc');
	const [pageSize, setPageSize] = useState(DEFAULT_PAGE_SIZE);
	const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
	const [orderToCancel, setOrderToCancel] = useState<Order | null>(null);
	const [cancelling, setCancelling] = useState(false);

	// Compares against the *last processed* filter snapshot, not a boolean "have we mounted" flag —
	// see `PromotionsPage`'s identical effect for why a boolean (with or without a self-resetting
	// cleanup) gets this wrong under React 18 StrictMode's dev-only mount double-invoke.
	const lastFiltersKey = useRef<string | undefined>(undefined);
	useEffect(() => {
		const key = JSON.stringify({search, filterStatus, dateFrom, dateTo, sortBy, sortDir, pageSize});
		if (lastFiltersKey.current === undefined || lastFiltersKey.current === key) {
			lastFiltersKey.current = key;
			return;
		}
		lastFiltersKey.current = key;
		const timer = setTimeout(() => {
			void refresh({
				search: search || undefined,
				status: filterStatus === 'all' ? undefined : filterStatus,
				from: dateFrom || undefined,
				to: dateTo || undefined,
				sortBy,
				sortDir,
				pageSize,
			});
		}, 300);
		return () => clearTimeout(timer);
	}, [search, filterStatus, dateFrom, dateTo, sortBy, sortDir, pageSize, refresh]);

	const handleSortChange = useCallback((by: OrderSortBy, dir: SortDirection) => {
		setSortBy(by);
		setSortDir(dir);
	}, []);

	const closeLightbox = useCallback(() => setLightboxIndex(null), []);

	const [searchParams, setSearchParams] = useSearchParams();
	const linkedOrderId = searchParams.get('orderId');
	const lastLinkedOrderId = useRef<string | null>(null);
	useEffect(() => {
		if (!linkedOrderId || lastLinkedOrderId.current === linkedOrderId) return;
		lastLinkedOrderId.current = linkedOrderId;
		loadOrder(linkedOrderId)
				.then(setSelectedOrder)
				.catch((err) => toast.error(err instanceof Error ? err.message : 'Failed to load order details.'))
				.finally(() => {
					lastLinkedOrderId.current = null;
					setSearchParams((params) => {
						params.delete('orderId');
						return params;
					}, {replace: true});
				});
	}, [linkedOrderId, loadOrder, setSearchParams, toast]);

	if (loading && orders.length === 0) return <Loading label="Loading orders…"/>;

	const showInDrawer = (updated: Order) =>
			setSelectedOrder((prev) => (prev?.id === updated.id ? updated : prev));

	const openOrder = (order: Order) => {
		setSelectedOrder(order);
		loadOrder(order.id)
				.then(showInDrawer)
				.catch((err) => toast.error(err instanceof Error ? err.message : 'Failed to load order details.'));
	};

	const openMachinePicker = (order: Order, mode: MachinePickerTarget['mode']) => {
		setPickerTarget({order, mode});
		setPickerSession((session) => session + 1);
		void machineOptions.load();
	};

	const openStaffPicker = (order: Order, mode: StaffPickerTarget['mode'], machineIds: string[] = []) => {
		setStaffTarget({order, mode, machineIds});
		setStaffSession((session) => session + 1);
		void staffOptions.load();
	};

	const handleAdvance = async (order: Order) => {
		const next = NEXT_STATUS[order.status];
		if (!next) return;
		if (next === 'in_progress') {
			openMachinePicker(order, 'start');
			return;
		}
		if (next === 'completed') {
			setCompleteTarget(order);
			setCompleteSession((session) => session + 1);
			return;
		}
		try {
			showInDrawer(await updateStatus({orderId: order.id, status: next}));
			toast.success(`Order ${order.orderNumber} status updated: ${ORDER_STATUS_LABELS[next]}`);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to update status.');
		}
	};

	const handleMachinesConfirm = async (machineIds: string[]) => {
		if (!pickerTarget) return;
		const {order, mode} = pickerTarget;
		if (mode === 'start') {
			setPickerTarget(null);
			openStaffPicker(order, 'start', machineIds);
			return;
		}
		setPickerSubmitting(true);
		try {
			showInDrawer(await changeMachines(order.id, machineIds));
			toast.success(`Machines updated for ${order.orderNumber}.`);
			setPickerTarget(null);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to save machines.');
		} finally {
			setPickerSubmitting(false);
		}
	};

	const handleStaffConfirm = async (staffIds: string[]) => {
		if (!staffTarget) return;
		const {order, mode, machineIds} = staffTarget;
		setStaffSubmitting(true);
		try {
			if (mode === 'start') {
				showInDrawer(await updateStatus({orderId: order.id, status: 'in_progress', machineIds, staffIds}));
				toast.success(`Order ${order.orderNumber} status updated: ${ORDER_STATUS_LABELS.in_progress}`);
			} else {
				showInDrawer(await changeStaffs(order.id, staffIds));
				toast.success(`Staff updated for ${order.orderNumber}.`);
			}
			setStaffTarget(null);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to save staff.');
		} finally {
			setStaffSubmitting(false);
		}
	};

	const handleCompleteConfirm = async (proof: File | null) => {
		if (!completeTarget) return;
		setCompleting(true);
		try {
			showInDrawer(await completeOrder(completeTarget.id, proof));
			toast.success(`Order ${completeTarget.orderNumber} status updated: ${ORDER_STATUS_LABELS.completed}`);
			setCompleteTarget(null);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to complete order.');
		} finally {
			setCompleting(false);
		}
	};

	const handleExportConfirm = async (range: OrderExportRange) => {
		setExporting(true);
		try {
			await requestExport(range);
			toast.success('Export started. You will get a notification when the file is ready.');
			setExportRange(null);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to start the export.');
		} finally {
			setExporting(false);
		}
	};

	const closeDrawer = () => {
		setSelectedOrder(null);
		setLightboxIndex(null);
	};

	const handleViewInvoice = async (order: Order) => {
		setOpeningInvoice(true);
		try {
			await viewInvoice(order);
		} catch (error) {
			toast.error(error instanceof Error ? error.message : 'Failed to generate invoice PDF.');
		} finally {
			setOpeningInvoice(false);
		}
	};

	const handleCancel = async () => {
		if (!orderToCancel) return;
		setCancelling(true);
		try {
			await cancelOrder(orderToCancel.id, 'Cancelled by operator');
			toast.success(`Order ${orderToCancel.orderNumber} cancelled.`);
			setSelectedOrder(null);
			setOrderToCancel(null);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to cancel order.');
		} finally {
			setCancelling(false);
		}
	};

	const clearFilters = () => {
		setSearch('');
		setFilterStatus('all');
		setDateFrom('');
		setDateTo('');
	};

	const hasActiveFilters = search || filterStatus !== 'all' || dateFrom || dateTo;

	return (
			<>
				<PageHeader
						title="Order history"
						description={`${orders.length} orders on this page`}
						actions={
							<div className="row" style={{gap: 8}}>
								<Button variant="ghost" onClick={() => setExportRange(defaultExportRange(dateFrom, dateTo))}>
									<FileSpreadsheet size={15}/> Export to Excel
								</Button>
								<Button onClick={() => navigate('/orders/new')}>
									<PackagePlus size={15}/> New order
								</Button>
							</div>
						}
				/>

				<Card style={{marginBottom: 20}}>
					<div className="filters-grid">
						<Field label="Search">
							<div className="input-with-icon">
								<Search size={15}/>
								<Input
										value={search}
										onChange={(e) => setSearch(e.target.value)}
										placeholder="Order no., name, phone…"
								/>
							</div>
						</Field>
						<Field label="Status">
							<Select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value as FilterStatus)}>
								<option value="all">All statuses</option>
								{Object.entries(ORDER_STATUS_LABELS).map(([k, v]) => (
									<option key={k} value={k}>{v}</option>
								))}
							</Select>
						</Field>
						<Field label="Created from" hint="Filters by order creation date">
							<Input type="date" value={dateFrom} onChange={(e) => setDateFrom(e.target.value)}/>
						</Field>
						<Field label="Created to" hint="Filters by order creation date">
							<Input type="date" value={dateTo} onChange={(e) => setDateTo(e.target.value)}/>
						</Field>
						<Field label="Sort by">
							<Select
									value={`${sortBy}-${sortDir}`}
									onChange={(e) => {
										const opt = SORT_OPTIONS.find((o) => o.value === e.target.value);
										if (opt) handleSortChange(opt.sortBy, opt.sortDir);
									}}
							>
								{SORT_OPTIONS.map((o) => (
										<option key={o.value} value={o.value}>{o.label}</option>
								))}
							</Select>
						</Field>
						<Field label="Rows per page">
							<Select value={pageSize} onChange={(e) => setPageSize(Number(e.target.value))}>
								{PAGE_SIZE_OPTIONS.map((size) => (
									<option key={size} value={size}>{size} / page</option>
								))}
							</Select>
						</Field>
						{hasActiveFilters && (
							<div style={{display: 'flex', alignItems: 'flex-end', paddingBottom: 16}}>
								<Button variant="ghost" onClick={clearFilters}>
									<X size={14}/> Reset filters
								</Button>
							</div>
						)}
					</div>
				</Card>

				<Card>
					<div className="table-wrap">
						<table className="table">
							<thead>
							<tr>
								<th>Order no.</th>
								<th>Customer</th>
								<th>Service</th>
								<th>Schedule</th>
								<th>Status</th>
								<th>Total</th>
								<th>Priority</th>
								<th/>
							</tr>
							</thead>
							<tbody>
							{orders.map((order) => (
									<tr key={order.id} className="table-row--clickable" onClick={() => openOrder(order)}>
										<td>
											<strong>{order.orderNumber}</strong>
											<span className="table-sub">{formatRelative(order.createdAt)}</span>
										</td>
										<td>
											<strong>{order.customerName}</strong>
											<span className="table-sub">{order.customerPhone}</span>
										</td>
										<td>{order.serviceName}</td>
										<td>
											<span>{formatDatetime(order.pickupDate)}</span>
											<span className="table-sub">→ {formatDatetime(order.estimatedDelivery)}</span>
										</td>
										<td>
											<Badge tone={statusTone(order.status)}>
												{ORDER_STATUS_LABELS[order.status]}
											</Badge>
										</td>
										<td>
											<strong>{formatCurrency(order.totalPrice)}</strong>
											{order.discount > 0 && (
													<span className="table-sub success-text">-{formatCurrency(order.discount)}</span>
											)}
										</td>
										<td>
											{order.priority === 'express' ? (
													<Badge tone="warning">⚡ Express</Badge>
											) : (
													<span className="muted" style={{fontSize: 12}}>Normal</span>
											)}
										</td>
										<td onClick={(e) => e.stopPropagation()}>
											<button
													className="icon-btn"
													aria-label="Detail"
													onClick={() => openOrder(order)}
											>
												<MoreHorizontal size={16}/>
											</button>
										</td>
									</tr>
							))}
							</tbody>
						</table>

						{!orders.length && (
								<div className="empty-state">
									<Package size={32}/>
									<strong>No matching orders</strong>
									<span>Try changing filters or the search term.</span>
									{hasActiveFilters && (
											<Button variant="ghost" onClick={clearFilters}>Reset filters</Button>
										)}
								</div>
						)}
					</div>

					<Pagination hasNext={hasNext} hasPrev={hasPrev} onNext={() => void goNext()} onPrev={() => void goPrevious()}
					            loading={loading}/>
				</Card>

				<Drawer
						open={!!selectedOrder}
						onClose={closeDrawer}
						title={selectedOrder ? `Order ${selectedOrder.orderNumber}` : ''}
						subtitle={selectedOrder ? ORDER_STATUS_LABELS[selectedOrder.status] : ''}
						width="520px"
						footer={
								selectedOrder && (
										<div className="row" style={{gap: 10, justifyContent: 'flex-end'}}>
											<Button
													variant="ghost"
													disabled={openingInvoice}
													onClick={() => void handleViewInvoice(selectedOrder)}
											>
												<FileText size={15}/> {openingInvoice ? 'Generating…' : 'View invoice'}
											</Button>
											{!['completed', 'cancelled'].includes(selectedOrder.status) && (
													<>
														{NEXT_STATUS[selectedOrder.status] && (
       									<Button onClick={() => void handleAdvance(selectedOrder)}>
       										{NEXT_STATUS_LABEL[selectedOrder.status]}
       									</Button>
														)}
     									<Button variant="danger" onClick={() => setOrderToCancel(selectedOrder)}>
     										Cancel
     									</Button>
													</>
											)}
										</div>
								)
						}
				>
					{selectedOrder && (
							<div className="order-detail">
								<div className="detail-section">
  							<h4>Customer information</h4>
									<div className="detail-grid">
  								<div><small>Name</small><strong>{selectedOrder.customerName}</strong></div>
  								<div><small>Telephone</small><strong>{selectedOrder.customerPhone}</strong></div>
										<div style={{gridColumn: '1/-1'}}>
  									<small>Address</small><strong>{selectedOrder.customerAddress}</strong></div>
									</div>
								</div>

								<div className="detail-section">
  							<h4>Service details</h4>
									<div className="detail-grid">
  								<div><small>Service</small><strong>{selectedOrder.serviceName}</strong></div>
										<div>
  									<small>Priority</small>
  									<strong>{selectedOrder.priority === 'express' ? '⚡ Express' : 'Normal'}</strong>
										</div>
										<div>
  									<small>Pickup</small>
											<strong>{formatDatetime(selectedOrder.pickupDate)}</strong>
										</div>
										<div>
  									<small>Estimated completion</small>
											<strong>{formatDatetime(selectedOrder.estimatedDelivery)}</strong>
										</div>
									</div>
								</div>

								{(selectedOrder.status === 'in_progress' || !!selectedOrder.machines?.length) && (
										<div className="detail-section">
											<h4>Machines</h4>
											{selectedOrder.machines === undefined ? (
													<p className="muted" style={{fontSize: 13}}>Loading machines…</p>
											) : selectedOrder.machines.length > 0 ? (
													<div className="items-list">
														{selectedOrder.machines.map((machine) => (
																<div key={machine.machineId} className="item-row item-row--view">
																	<span>{machine.name}</span>
																	<Badge tone="neutral">{MACHINE_TYPE_LABELS[machine.type]}</Badge>
																</div>
														))}
													</div>
											) : (
													<p className="muted" style={{fontSize: 13}}>No machines recorded.</p>
											)}
											{selectedOrder.status === 'in_progress' && selectedOrder.machines !== undefined && (
													<Button variant="ghost" style={{marginTop: 8}}
													        onClick={() => openMachinePicker(selectedOrder, 'change')}>
														<WashingMachine size={15}/> Change machines
													</Button>
											)}
										</div>
								)}

								{(selectedOrder.status === 'in_progress' || !!selectedOrder.staffs?.length) && (
										<div className="detail-section">
											<h4>Staff</h4>
											{selectedOrder.staffs === undefined ? (
													<p className="muted" style={{fontSize: 13}}>Loading staff…</p>
											) : selectedOrder.staffs.length > 0 ? (
													<div className="items-list">
														{selectedOrder.staffs.map((staff) => (
																<div key={staff.staffId} className="item-row item-row--view">
																	<span>{staff.name}</span>
																</div>
														))}
													</div>
											) : (
													<p className="muted" style={{fontSize: 13}}>No staff recorded.</p>
											)}
											{selectedOrder.status === 'in_progress' && selectedOrder.staffs !== undefined && (
													<Button variant="ghost" style={{marginTop: 8}}
													        onClick={() => openStaffPicker(selectedOrder, 'change')}>
														<Users size={15}/> Change staff
													</Button>
											)}
										</div>
								)}

								<div className="detail-section">
  							<h4>Garments</h4>
									<div className="items-list">
										{selectedOrder.items.map((item, idx) => (
												<div key={idx} className="item-row item-row--view">
													<span>{CLOTHING_TYPE_LABELS[item.type]}</span>
													<Badge tone="neutral">{item.quantity} pcs</Badge>
												</div>
										))}
									</div>
									{selectedOrder.weightKg && (
  									<p className="muted" style={{marginTop: 8, fontSize: 13}}>
  										Weight: <strong>{selectedOrder.weightKg} kg</strong>
  									</p>
									)}
								</div>

								{!!selectedOrder.attachments?.length && (
										<div className="detail-section">
											<h4>Photos</h4>
											{(['drop_off', 'completion_proof'] as const).map((type) => {
												const photos = orderPhotos(selectedOrder).filter((photo) => photo.type === type);
												if (photos.length === 0) return null;
												return (
														<div key={type} className="photo-group">
															<small className="photo-group__label">{ORDER_ATTACHMENT_TYPE_LABELS[type]}</small>
															<div className="photo-thumbs">
																{photos.map((photo) => (
																		<button
																				key={photo.id}
																				type="button"
																				className="photo-thumb"
																				aria-label={`Open ${ORDER_ATTACHMENT_TYPE_LABELS[type].toLowerCase()} photo`}
																				onClick={() => setLightboxIndex(orderPhotos(selectedOrder).indexOf(photo))}
																		>
																			<OrderPhotoImage key={photo.url ?? photo.id} src={photo.url}
																			                 alt={ORDER_ATTACHMENT_TYPE_LABELS[type]}/>
																		</button>
																))}
															</div>
														</div>
												);
											})}
										</div>
								)}

								<div className="detail-section">
  							<h4>Payment</h4>
									<div className="detail-grid">
										<div>
   								<small>Method</small>
											<strong>
   									{selectedOrder.paymentMethod === 'cash' ? 'Cash' :
   											selectedOrder.paymentMethod === 'transfer' ? 'Bank transfer' : 'QRIS'}
											</strong>
										</div>
										<div>
   								<small>Status</small>
											<Badge tone={
												selectedOrder.paymentStatus === 'paid' ? 'success' :
														selectedOrder.paymentStatus === 'partial' ? 'warning' : 'neutral'
											}>
   									{selectedOrder.paymentStatus === 'paid' ? 'Paid' :
   											selectedOrder.paymentStatus === 'partial' ? 'Partial' : 'Unpaid'}
											</Badge>
										</div>
   							<div><small>Subtotal</small><strong>{formatCurrency(selectedOrder.subtotal)}</strong></div>
										{selectedOrder.discount > 0 && (
												<div>
    									<small>Discount</small>
    									<strong style={{color: 'var(--success)'}}>−{formatCurrency(selectedOrder.discount)}</strong>
												</div>
										)}
										<div style={{gridColumn: '1/-1'}}>
   								<small>Total</small>
											<strong style={{fontSize: 18}}>{formatCurrency(selectedOrder.totalPrice)}</strong>
										</div>
									</div>
								</div>

  						{selectedOrder.notes && (
  								<div className="detail-section">
  									<h4>Customer notes</h4>
  									<p className="muted" style={{fontSize: 13}}>{selectedOrder.notes}</p>
  								</div>
  						)}
  						{selectedOrder.staffNotes && (
  								<div className="detail-section">
  									<h4>Staff notes</h4>
  									<p className="muted" style={{fontSize: 13}}>{selectedOrder.staffNotes}</p>
  								</div>
  						)}

								<div className="detail-section">
									<div className="status-timeline">
										{(['pending', 'confirmed', 'picked_up', 'in_progress', 'ready', 'out_for_delivery', 'completed'] as OrderStatus[]).map((s) => {
											const statuses: OrderStatus[] = ['pending', 'confirmed', 'picked_up', 'in_progress', 'ready', 'out_for_delivery', 'completed'];
											const currentIdx = statuses.indexOf(selectedOrder.status);
											const thisIdx = statuses.indexOf(s);
											const done = thisIdx <= currentIdx && selectedOrder.status !== 'cancelled';
											return (
													<div key={s} className={`timeline-step ${done ? 'timeline-step--done' : ''}`}>
														<div className="timeline-dot"/>
														<span>{ORDER_STATUS_LABELS[s]}</span>
													</div>
											);
										})}
									</div>
								</div>
							</div>
					)}
				</Drawer>

				<MachinePickerModal
						key={pickerSession}
						open={pickerTarget !== null}
						mode={pickerTarget?.mode ?? 'start'}
						orderNumber={pickerTarget?.order.orderNumber ?? ''}
						initialSelection={pickerTarget?.mode === 'change' ? pickerTarget.order.machines ?? [] : []}
						machines={machineOptions.machines}
						loading={machineOptions.loading}
						error={machineOptions.error}
						hasNext={machineOptions.hasNext}
						hasPrev={machineOptions.hasPrev}
						hasAnyMachine={machineOptions.hasAnyMachine}
						submitting={pickerSubmitting}
						onNext={() => void machineOptions.goNext()}
						onPrev={() => void machineOptions.goPrevious()}
						onTypeChange={(type) => void machineOptions.load(type)}
						onCancel={() => setPickerTarget(null)}
						onConfirm={(machineIds) => void handleMachinesConfirm(machineIds)}
				/>

				<StaffPickerModal
						key={staffSession}
						open={staffTarget !== null}
						mode={staffTarget?.mode ?? 'start'}
						orderNumber={staffTarget?.order.orderNumber ?? ''}
						currentUsername={user?.username}
						initialSelection={staffTarget?.mode === 'change' ? staffTarget.order.staffs ?? [] : []}
						staffs={staffOptions.staffs}
						loading={staffOptions.loading}
						error={staffOptions.error}
						hasNext={staffOptions.hasNext}
						hasPrev={staffOptions.hasPrev}
						submitting={staffSubmitting}
						onNext={() => void staffOptions.goNext()}
						onPrev={() => void staffOptions.goPrevious()}
						onSearch={(search) => void staffOptions.load(search)}
						onCancel={() => setStaffTarget(null)}
						onConfirm={(staffIds) => void handleStaffConfirm(staffIds)}
				/>

				{completeTarget && (
						<CompleteOrderModal
								key={completeSession}
								order={completeTarget}
								submitting={completing}
								onClose={() => setCompleteTarget(null)}
								onConfirm={(proof) => void handleCompleteConfirm(proof)}
						/>
				)}

				{exportRange && (
						<ExportOrdersModal
								initialRange={exportRange}
								submitting={exporting}
								onClose={() => setExportRange(null)}
								onConfirm={(range) => void handleExportConfirm(range)}
						/>
				)}

				<PhotoLightbox
						photos={selectedOrder ? orderPhotos(selectedOrder) : []}
						index={lightboxIndex}
						onClose={closeLightbox}
						onNavigate={setLightboxIndex}
				/>

				<ConfirmDialog
						open={orderToCancel !== null}
						title="Cancel order"
						message={`Cancel order ${orderToCancel?.orderNumber ?? ''}? This cannot be undone.`}
						confirmLabel={cancelling ? 'Cancelling…' : 'Cancel order'}
						cancelLabel="Keep order"
						busy={cancelling}
						onConfirm={() => void handleCancel()}
						onCancel={() => setOrderToCancel(null)}
				/>
			</>
	);
}
