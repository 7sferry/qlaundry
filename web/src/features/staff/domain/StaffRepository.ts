/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import type {Page, PaginationParams} from '@/core/pagination/Pagination';
import type {AvatarUploadTicket} from '@/core/media/avatarImage';
import type {CreateStaffInput, Staff, StaffStats, UpdateStaffInput} from './Staff';

export type StaffSortBy = 'id' | 'name';

export interface StaffFilters extends PaginationParams<StaffSortBy> {
	search?: string;
}

export interface StaffRepository {
	getStaffList(filters?: StaffFilters): Promise<Page<Staff>>;

	getStaffById(id: string): Promise<Staff>;

	createStaff(input: CreateStaffInput): Promise<Staff>;

	updateStaff(input: UpdateStaffInput): Promise<Staff>;

	deleteStaff(id: string): Promise<void>;

	getStaffStats(): Promise<StaffStats>;

	requestAvatarUpload(contentType: string, contentLength: number): Promise<AvatarUploadTicket>;

	confirmAvatar(objectKey: string): Promise<string>;

	deleteAvatar(): Promise<void>;
}
