package com.ferry.user.core.staff.avatar.confirm;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.Avatar;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.common.exception.InvalidAvatarException;
import com.ferry.user.domain.common.exception.NotFoundException;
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
class DefaultStaffAvatarConfirmUseCaseTest{

	private static final String TENANT_ID = "tnt-medan-04";
	private static final String STAFF_ID = "stf-robert-22";
	private static final String NEW_KEY = "staff/avatar/tnt-medan-04/stf-robert-22/01JROBERTNEW0000000000000.webp";
	private static final String OLD_KEY = "staff/avatar/tnt-medan-04/stf-robert-22/01JROBERTOLD0000000000000.webp";

	@Mock
	StaffAvatarConfirmGateway gateway;
	@Mock
	AvatarStorage avatarStorage;
	@Mock
	StaffAvatarConfirmPresenter presenter;
	@InjectMocks
	DefaultStaffAvatarConfirmUseCase useCase;
	@Captor
	ArgumentCaptor<Avatar> avatarCaptor;
	@Captor
	ArgumentCaptor<StaffAvatarConfirmResponse> responseCaptor;

	@Test
	void givenBlankObjectKey_whenConfirming_thenThrowsConstraintViolationException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffAvatarConfirmRequest(""), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenKeyInAnotherStaffFolder_whenConfirming_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarConfirmRequest request = new StaffAvatarConfirmRequest(
				"staff/avatar/tnt-medan-04/stf-budi-09/01JBUDI00000000000000000000.webp");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class)
				.hasMessage("Avatar object key does not belong to this owner"));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenKeyWithNestedPath_whenConfirming_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		StaffAvatarConfirmRequest request = new StaffAvatarConfirmRequest(
				"staff/avatar/tnt-medan-04/stf-robert-22/../stf-budi-09/01JBUDI0000000000000.webp");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidAvatarException.class));

		then(gateway).shouldHaveNoInteractions();
		then(avatarStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenNothingWasUploaded_whenConfirming_thenThrowsNotFoundException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(STAFF_ID);
		willReturn(Optional.empty()).given(avatarStorage).find(NEW_KEY);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffAvatarConfirmRequest(NEW_KEY), principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Avatar upload not found"));

		then(gateway).should(never()).save(any(Avatar.class));
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenStoredObjectIsNotWebp_whenConfirming_thenThrowsInvalidAvatarException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(STAFF_ID);
		willReturn(Optional.of(new AvatarObject("text/html", 2048, "4_zrobert_html"))).given(avatarStorage).find(NEW_KEY);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffAvatarConfirmRequest(NEW_KEY), principal, presenter))
				.isInstanceOf(InvalidAvatarException.class));

		then(gateway).should(never()).save(any(Avatar.class));
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenFirstAvatar_whenConfirming_thenSavesItAndPresentsSignedUrl(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		willReturn(Optional.empty()).given(gateway).findCurrent(STAFF_ID);
		willReturn(Optional.of(new AvatarObject("image/webp", 15_360, "4_zrobert_new"))).given(avatarStorage).find(NEW_KEY);
		willReturn("https://b2.example/robert-new.webp?sig=1").given(avatarStorage).presignDownload(NEW_KEY);

		useCase.execute(new StaffAvatarConfirmRequest(NEW_KEY), principal, presenter);

		then(gateway).should().save(avatarCaptor.capture());
		then(avatarStorage).should(never()).delete(anyString(), anyString());
		then(presenter).should().present(responseCaptor.capture());
		Avatar saved = avatarCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved.ownerId()).isEqualTo(STAFF_ID);
			softly.then(saved.objectKey()).isEqualTo(NEW_KEY);
			softly.then(saved.versionId()).isEqualTo("4_zrobert_new");
			softly.then(saved.createdBy()).isEqualTo(STAFF_ID);
			softly.then(responseCaptor.getValue().avatarUrl()).isEqualTo("https://b2.example/robert-new.webp?sig=1");
		});
	}

	@Test
	void givenExistingAvatar_whenConfirmingANewOne_thenDeletesTheOldObjectVersion(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		Instant before = Instant.parse("2026-11-20T03:00:00Z");
		Avatar current = new Avatar("01JAVATAROLD", STAFF_ID, OLD_KEY, "4_zrobert_old", 0, false, before, STAFF_ID, before, STAFF_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(STAFF_ID);
		willReturn(Optional.of(new AvatarObject("image/webp", 15_360, "4_zrobert_new"))).given(avatarStorage).find(NEW_KEY);
		willReturn("https://b2.example/robert-new.webp?sig=2").given(avatarStorage).presignDownload(NEW_KEY);

		useCase.execute(new StaffAvatarConfirmRequest(NEW_KEY), principal, presenter);

		then(gateway).should().save(any(Avatar.class));
		then(avatarStorage).should().delete(OLD_KEY, "4_zrobert_old");
		then(presenter).should().present(any(StaffAvatarConfirmResponse.class));
	}

	@Test
	void givenKeyIsAlreadyTheCurrentAvatar_whenConfirming_thenPresentsWithoutSavingOrDeleting(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().userId(STAFF_ID).tenantId(TENANT_ID).role(StaffRole.STAFF).build();
		Instant before = Instant.parse("2026-12-01T10:00:00Z");
		Avatar current = new Avatar("01JAVATARNEW", STAFF_ID, NEW_KEY, "4_zrobert_new", 0, false, before, STAFF_ID, before, STAFF_ID);
		willReturn(Optional.of(current)).given(gateway).findCurrent(STAFF_ID);
		willReturn("https://b2.example/robert-new.webp?sig=3").given(avatarStorage).presignDownload(NEW_KEY);

		useCase.execute(new StaffAvatarConfirmRequest(NEW_KEY), principal, presenter);

		then(gateway).should(never()).save(any(Avatar.class));
		then(avatarStorage).should(never()).find(anyString());
		then(avatarStorage).should(never()).delete(anyString(), anyString());
		then(presenter).should().present(new StaffAvatarConfirmResponse("https://b2.example/robert-new.webp?sig=3"));
	}

}
