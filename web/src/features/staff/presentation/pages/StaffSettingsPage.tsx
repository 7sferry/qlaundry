/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import React, {useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {AvatarPicker, Card, Loading, PageHeader, useToast} from '@/core/ui';
import {endSession} from '@/core/auth/endSession';
import {useAuth} from '@/features/auth/presentation/useAuth';
import {useOnceEffect} from '@/core/hooks/useOnceEffect';
import {useAvatarDraft} from '@/core/hooks/useAvatarDraft';
import {GetStaffUseCase} from '../../application/GetStaffUseCase';
import {UpdateStaffUseCase} from '../../application/UpdateStaffUseCase';
import {ChangeStaffAvatarUseCase} from '../../application/ChangeStaffAvatarUseCase';
import {RemoveStaffAvatarUseCase} from '../../application/RemoveStaffAvatarUseCase';
import {staffRepository} from '../../infrastructure/StaffRepositoryImpl';
import StaffForm from '../components/StaffForm';
import {type StaffFormData, emptyStaffForm} from '../components/staffFormData';
import type {UpdateStaffInput} from '../../domain/Staff';

const getStaffUseCase = new GetStaffUseCase(staffRepository);
const updateStaffUseCase = new UpdateStaffUseCase(staffRepository);
const changeStaffAvatarUseCase = new ChangeStaffAvatarUseCase(staffRepository);
const removeStaffAvatarUseCase = new RemoveStaffAvatarUseCase(staffRepository);

export default function StaffSettingsPage() {
	const {user, refreshProfile} = useAuth();
	const toast = useToast();
	const navigate = useNavigate();

	const [form, setForm] = useState<StaffFormData>(emptyStaffForm);
	const [original, setOriginal] = useState<StaffFormData>(emptyStaffForm);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<string | null>(null);
	const [saving, setSaving] = useState(false);
	const avatar = useAvatarDraft();

	useOnceEffect(() => {
		if (!user) return;
		getStaffUseCase.execute(user.id)
				.then((s) => {
					const data: StaffFormData = {
						username: s.username,
						password: '',
						confirmPassword: '',
						currentPassword: '',
						newPassword: '',
						confirmNewPassword: '',
						fullName: s.fullName,
						description: s.description ?? '',
						role: 'STAFF',
						email: s.emails[0] ?? '',
						phone: s.phones[0] ?? '',
						address: s.addresses[0] ?? '',
					};
					setForm(data);
					setOriginal(data);
				})
 			.catch((err) => setError(err instanceof Error ? err.message : 'Failed to load profile'))
				.finally(() => setLoading(false));
	});

	const update = (key: keyof StaffFormData) => (
			e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>,
	) => setForm((prev) => ({...prev, [key]: e.target.value}));

	const saveAvatar = async (): Promise<boolean> => {
		const {draft} = avatar;
		if (draft.kind === 'keep') return false;
		if (draft.kind === 'replace') await changeStaffAvatarUseCase.execute(draft.file);
		else await removeStaffAvatarUseCase.execute();
		avatar.reset();
		return true;
	};

	const handleSave = async (e: React.SubmitEvent<HTMLFormElement>) => {
		e.preventDefault();
		if (!user) return;
		if (form.newPassword && form.newPassword !== form.confirmNewPassword) {
			toast.error('New password and confirmation do not match.');
			return;
		}
		setSaving(true);
		try {
			if (await saveAvatar()) await refreshProfile();
			const input: UpdateStaffInput = {
				id: user.id,
				fullName: form.fullName,
				description: form.description || undefined,
				emails: form.email ? [form.email] : [],
				phones: form.phone ? [form.phone] : [],
				addresses: form.address ? [form.address] : [],
				currentPassword: form.currentPassword || undefined,
				newPassword: form.newPassword || undefined,
			};
			await updateStaffUseCase.execute(input);
			if (input.newPassword) {
				endSession();
				navigate('/login', {replace: true, state: {notice: 'Password berhasil diubah. Silakan masuk kembali.'}});
				return;
			}
			const saved: StaffFormData = {...form, currentPassword: '', newPassword: '', confirmNewPassword: ''};
			setForm(saved);
			setOriginal(saved);
			toast.success('Profile updated.');
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Terjadi kesalahan. Coba lagi.');
		} finally {
			setSaving(false);
		}
	};

	const handleCancel = () => {
		setForm(original);
		avatar.reset();
	};

	if (loading) return <Loading label="Loading profile…"/>;

	return (
			<>
				<PageHeader title="Account settings" description="Update your own profile details"/>

				<Card style={{marginTop: 24, maxWidth: 520, marginLeft: 'auto', marginRight: 'auto'}}>
					{error ? (
							<p className="muted">{error}</p>
					) : (
							<>
								<AvatarPicker
										src={avatar.previewSrc(user?.avatarUrl)}
										alt={user?.fullName ?? 'Profile photo'}
										fallback={user?.avatarInitials ?? '?'}
										busy={saving}
										onSelect={avatar.select}
										onRemove={avatar.remove}
								/>
								<StaffForm
									form={form}
									update={update}
									onSubmit={handleSave}
									onCancel={handleCancel}
									saving={saving}
									editMode
								/>
							</>
					)}
				</Card>
			</>
	);
}
