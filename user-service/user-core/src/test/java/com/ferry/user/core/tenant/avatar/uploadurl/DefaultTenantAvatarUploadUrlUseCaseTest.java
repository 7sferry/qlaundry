package com.ferry.user.core.tenant.avatar.uploadurl;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarUpload;
import com.ferry.user.domain.common.exception.ForbiddenActionException;
import com.ferry.user.domain.common.exception.InvalidAvatarException;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.token.UserAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultTenantAvatarUploadUrlUseCaseTest{

	private static final String TENANT_ID = "tnt-sinar-cuci-03";
	private static final String OWNER_ID = "stf-hendra-01";
	private static final String FOLDER = "tenant/avatar/tnt-sinar-cuci-03/";

	@Mock
	AvatarStorage avatarStorage;
	@Mock
	TenantAvatarUploadUrlPresenter presenter;
	@InjectMocks
	DefaultTenantAvatarUploadUrlUseCase useCase;
	@Captor
	ArgumentCaptor<TenantAvatarUploadUrlResponse> responseCaptor;

	@Test
	void givenPlainStaff_whenRequestingUploadUrl_thenThrowsForbiddenActionException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId("stf-yuni-08").tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		TenantAvatarUploadUrlRequest request = new TenantAvatarUploadUrlRequest("image/webp", 9_000L);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(ForbiddenActionException.class)
				.hasMessage("Only super staff can change the tenant avatar"));

		then(avatarStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenMissingContentLength_whenRequestingUploadUrl_thenThrowsConstraintViolationException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		TenantAvatarUploadUrlRequest request = new TenantAvatarUploadUrlRequest("image/webp", null);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenEmptyFile_whenRequestingUploadUrl_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		TenantAvatarUploadUrlRequest request = new TenantAvatarUploadUrlRequest("image/webp", 0L);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class));

		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenSuperStaffWithWebpFile_whenRequestingUploadUrl_thenSignsAnUploadInsideTheTenantFolder(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(OWNER_ID).tenantId(TENANT_ID).role(StaffRole.SUPER_STAFF).build();
		TenantAvatarUploadUrlRequest request = new TenantAvatarUploadUrlRequest("image/webp", 9_000L);
		AvatarUpload upload = new AvatarUpload(FOLDER + "01JSINARCUCI00000000000000.webp", "https://b2.example/put?sig=sinar",
				Map.of("content-type", "image/webp", "cache-control", "private, max-age=86400"),
				Instant.parse("2026-12-07T09:10:00Z"));
		willReturn(upload).given(avatarStorage).presignUpload(FOLDER, new AvatarFile("image/webp", 9_000L));

		useCase.execute(request, principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().upload()).isEqualTo(upload));
	}

}
