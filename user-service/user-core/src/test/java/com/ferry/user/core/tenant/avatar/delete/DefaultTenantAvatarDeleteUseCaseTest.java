package com.ferry.user.core.tenant.avatar.delete;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultTenantAvatarDeleteUseCaseTest{

	private static final String TENANT_ID = "tnt-kilat-wash-05";
	private static final String OWNER_ID = "stf-rina-03";
	private static final String KEY = "tenant/avatar/tnt-kilat-wash-05/01JKILATWASH00000000000000.webp";

	@Mock
	TenantAvatarDeleteGateway gateway;
	@Mock
	AvatarStorage avatarStorage;
	@Mock
	TenantAvatarDeletePresenter presenter;
	@InjectMocks
	DefaultTenantAvatarDeleteUseCase useCase;

	@Test
	void givenPlainStaff_whenDeleting_thenThrowsForbiddenActionException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId("stf-tono-11").tenantId(TENANT_ID).role(StaffRole.STAFF).build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(principal, presenter))
				.isInstanceOf(ForbiddenActionException.class));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenNoTenantAvatar_whenDeleting_thenThrowsNotFoundException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(TENANT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Avatar Not Found"));

		then(gateway).should(never()).softDelete(anyString(), anyString());
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenTenantAvatar_whenDeleting_thenSoftDeletesRowAndDeletesObjectVersion(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		Instant before = Instant.parse("2026-08-18T04:45:00Z");
		Avatar current = new Avatar("01JKILATAVATAR", TENANT_ID, KEY, "4_zkilat_v3", 2, false, before, OWNER_ID, before, OWNER_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(TENANT_ID);

		useCase.execute(principal, presenter);

		then(gateway).should().softDelete(TENANT_ID, OWNER_ID);
		then(avatarStorage).should().delete(KEY, "4_zkilat_v3");
		then(presenter).should().present(new TenantAvatarDeleteResponse(KEY));
	}

}
