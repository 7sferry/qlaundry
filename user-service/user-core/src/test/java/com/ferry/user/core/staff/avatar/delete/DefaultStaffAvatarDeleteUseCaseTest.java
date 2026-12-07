package com.ferry.user.core.staff.avatar.delete;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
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
class DefaultStaffAvatarDeleteUseCaseTest{

	private static final String TENANT_ID = "tnt-malang-02";
	private static final String STAFF_ID = "stf-dewi-15";
	private static final String KEY = "staff/avatar/tnt-malang-02/stf-dewi-15/01JDEWI00000000000000000000.webp";

	@Mock
	StaffAvatarDeleteGateway gateway;
	@Mock
	AvatarStorage avatarStorage;
	@Mock
	StaffAvatarDeletePresenter presenter;
	@InjectMocks
	DefaultStaffAvatarDeleteUseCase useCase;

	@Test
	void givenNoAvatar_whenDeleting_thenThrowsNotFoundException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(STAFF_ID);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Avatar Not Found"));

		then(gateway).should(never()).softDelete(anyString(), anyString());
		then(avatarStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenCurrentAvatar_whenDeleting_thenSoftDeletesRowAndDeletesObjectVersion(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		Instant before = Instant.parse("2026-10-14T06:30:00Z");
		Avatar current = new Avatar("01JDEWIAVATAR", STAFF_ID, KEY, "4_zdewi_v1", 0, false, before, STAFF_ID, before, STAFF_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(STAFF_ID);

		useCase.execute(principal, presenter);

		then(gateway).should().softDelete(STAFF_ID, STAFF_ID);
		then(avatarStorage).should().delete(KEY, "4_zdewi_v1");
		then(presenter).should().present(new StaffAvatarDeleteResponse(KEY));
	}

}
