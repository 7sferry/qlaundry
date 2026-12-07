package com.ferry.user.core.tenant.avatar.confirm;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.common.exception.InvalidAvatarException;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultTenantAvatarConfirmUseCaseTest{

	private static final String TENANT_ID = "tnt-bersih-jaya-12";
	private static final String OWNER_ID = "stf-wulan-02";
	private static final String NEW_KEY = "tenant/avatar/tnt-bersih-jaya-12/01JBERSIHNEW00000000000000.webp";
	private static final String OLD_KEY = "tenant/avatar/tnt-bersih-jaya-12/01JBERSIHOLD00000000000000.webp";

	@Mock
	TenantAvatarConfirmGateway gateway;
	@Mock
	AvatarStorage avatarStorage;
	@Mock
	TenantAvatarConfirmPresenter presenter;
	@InjectMocks
	DefaultTenantAvatarConfirmUseCase useCase;
	@Captor
	ArgumentCaptor<Avatar> avatarCaptor;
	@Captor
	ArgumentCaptor<TenantAvatarConfirmResponse> responseCaptor;

	@Test
	void givenPlainStaff_whenConfirming_thenThrowsForbiddenActionException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId("stf-agus-19").tenantId(TENANT_ID).role(StaffRole.STAFF).build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new TenantAvatarConfirmRequest(NEW_KEY), principal, presenter))
				.isInstanceOf(ForbiddenActionException.class));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenKeyOfAnotherTenant_whenConfirming_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		TenantAvatarConfirmRequest request = new TenantAvatarConfirmRequest("tenant/avatar/tnt-rival-99/01JRIVAL000000000000000000.webp");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenNothingWasUploaded_whenConfirming_thenThrowsNotFoundException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(TENANT_ID);
		willReturn(Optional.empty()).given(avatarStorage).find(NEW_KEY);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new TenantAvatarConfirmRequest(NEW_KEY), principal, presenter))
				.isInstanceOf(NotFoundException.class));

		then(gateway).should(never()).save(any(Avatar.class));
	}

	@Test
	void givenExistingTenantAvatar_whenConfirmingANewOne_thenSavesAndDeletesTheOldObjectVersion(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		Instant before = Instant.parse("2026-09-02T01:00:00Z");
		Avatar current = new Avatar("01JBERSIHAVATAR", TENANT_ID, OLD_KEY, "4_zbersih_old", 0, false, before, OWNER_ID, before, OWNER_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(TENANT_ID);
		willReturn(Optional.of(new AvatarObject("image/webp", 22_000, "4_zbersih_new"))).given(avatarStorage).find(NEW_KEY);
		willReturn("https://b2.example/bersih.webp?sig=9").given(avatarStorage).presignDownload(NEW_KEY);

		useCase.execute(new TenantAvatarConfirmRequest(NEW_KEY), principal, presenter);

		then(gateway).should().save(avatarCaptor.capture());
		then(avatarStorage).should().delete(OLD_KEY, "4_zbersih_old");
		then(presenter).should().present(responseCaptor.capture());
		Avatar saved = avatarCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved.ownerId()).isEqualTo(TENANT_ID);
			softly.then(saved.objectKey()).isEqualTo(NEW_KEY);
			softly.then(saved.versionId()).isEqualTo("4_zbersih_new");
			softly.then(saved.createdBy()).isEqualTo(OWNER_ID);
			softly.then(responseCaptor.getValue().avatarUrl()).isEqualTo("https://b2.example/bersih.webp?sig=9");
		});
	}

	@Test
	void givenKeyIsAlreadyTheCurrentAvatar_whenConfirming_thenPresentsWithoutSavingOrDeleting(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		Instant before = Instant.parse("2026-12-05T12:00:00Z");
		Avatar current = new Avatar("01JBERSIHAVATAR", TENANT_ID, NEW_KEY, "4_zbersih_new", 0, false, before, OWNER_ID, before, OWNER_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(TENANT_ID);
		willReturn("https://b2.example/bersih.webp?sig=10").given(avatarStorage).presignDownload(NEW_KEY);

		useCase.execute(new TenantAvatarConfirmRequest(NEW_KEY), principal, presenter);

		then(gateway).should(never()).save(any(Avatar.class));
		then(avatarStorage).should(never()).delete(anyString(), anyString());
		then(presenter).should().present(new TenantAvatarConfirmResponse("https://b2.example/bersih.webp?sig=10"));
	}

}
