/************************
 * Made by [MR Ferry™]  *
 * on Oktober 2026      *
 ************************/

export const ORDER_ENDPOINTS = {
	list: '/order/list',
	detail: '/order/detail',
	create: '/order/create',
	confirm: '/order/confirm',
	pickup: '/order/pickup',
	process: '/order/process',
	ready: '/order/ready',
	deliver: '/order/deliver',
	complete: '/order/complete',
	cancel: '/order/cancel',
	assignMachines: '/order/assignMachines',
	assignStaffs: '/order/assignStaffs',
	attachmentUploadUrl: '/order/attachment/uploadUrl',
	invoiceLink: '/invoice/link',
	invoicePdf: '/public/invoice/pdf',
	export: '/analytics/export/order',
	exportDownload: '/analytics/export/order/download',
	serviceList: '/service/list',
	machineList: '/machine/list',
	staffList: '/staff/list',
	staffNames: '/staff/names',
} as const;
