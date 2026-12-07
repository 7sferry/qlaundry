package com.ferry.user.core.staff.avatar.uploadurl;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarUpload;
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
class DefaultStaffAvatarUploadUrlUseCaseTest{

	private static final String TENANT_ID = "tnt-bandung-11";
	private static final String STAFF_ID = "stf-angel-07";
	private static final String FOLDER = "staff/avatar/tnt-bandung-11/stf-angel-07/";

	@Mock
	AvatarStorage avatarStorage;
	@Mock
	StaffAvatarUploadUrlPresenter presenter;
	@InjectMocks
	DefaultStaffAvatarUploadUrlUseCase useCase;
	@Captor
	ArgumentCaptor<StaffAvatarUploadUrlResponse> responseCaptor;

	@Test
	void givenBlankContentType_whenRequestingUploadUrl_thenThrowsConstraintViolationException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarUploadUrlRequest request = new StaffAvatarUploadUrlRequest(" ", 4096L);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(avatarStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenPngContentType_whenRequestingUploadUrl_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarUploadUrlRequest request = new StaffAvatarUploadUrlRequest("image/png", 4096L);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class)
				.hasMessage("Avatar must be a WebP image"));

		then(avatarStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenFileLargerThanTheLimit_whenRequestingUploadUrl_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarUploadUrlRequest request = new StaffAvatarUploadUrlRequest("image/webp", AvatarFile.MAX_BYTES + 1);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class));

		then(avatarStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenSmallWebpFile_whenRequestingUploadUrl_thenSignsAnUploadInsideTheStaffFolder(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarUploadUrlRequest request = new StaffAvatarUploadUrlRequest("image/webp", 18_432L);
		AvatarUpload upload = new AvatarUpload(FOLDER + "01JANGEL0000000000000000000.webp", "https://b2.example/put?sig=angel",
				Map.of("content-type", "image/webp"), Instant.parse("2026-12-07T08:05:00Z"));
		willReturn(upload).given(avatarStorage).presignUpload(FOLDER, new AvatarFile("image/webp", 18_432L));

		useCase.execute(request, principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().upload()).isEqualTo(upload));
	}

}
