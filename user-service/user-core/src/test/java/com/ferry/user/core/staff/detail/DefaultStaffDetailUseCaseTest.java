package com.ferry.user.core.staff.detail;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.common.Username;
import com.ferry.user.domain.common.exception.InvalidUsernameException;
import com.ferry.user.domain.common.exception.NotFoundException;
import com.ferry.user.domain.staff.StaffAddressFilter;
import com.ferry.user.domain.staff.StaffEmailFilter;
import com.ferry.user.domain.staff.StaffPhoneFilter;
import com.ferry.user.domain.staff.StaffRole;
import com.ferry.user.domain.staff.detail.StaffAddressDetailProjection;
import com.ferry.user.domain.staff.detail.StaffDetailProjection;
import com.ferry.user.domain.staff.detail.StaffEmailDetailProjection;
import com.ferry.user.domain.staff.detail.StaffPhoneDetailProjection;
import com.ferry.user.domain.tenant.TenantId;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.*;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffDetailUseCaseTest{

	private static final String TENANT_ID = "tnt-semarang-06";
	private static final String USERNAME = "gunawansenior";
	private static final String STAFF_ID = "stf-303";
	private static final String FULL_NAME = "Gunawan Wibisono";

	@Mock
	StaffDetailGateway gateway;
	@Mock
	AvatarStorage avatarStorage;
	@InjectMocks
	DefaultStaffDetailUseCase useCase;
	@Mock
	StaffDetailPresenter presenter;
	@Captor
	ArgumentCaptor<StaffPhoneFilter> phoneFilterCaptor;
	@Captor
	ArgumentCaptor<StaffEmailFilter> emailFilterCaptor;
	@Captor
	ArgumentCaptor<StaffAddressFilter> addressFilterCaptor;
	@Captor
	ArgumentCaptor<StaffDetailResponse> responseCaptor;

	@Test
	void givenBlankUsername_thenThrowsConstraintViolationException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffDetailRequest(" "), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenUsernameShorterThanMinimumLength_thenThrowsInvalidUsernameException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffDetailRequest("guna"), principal, presenter))
				.isInstanceOf(InvalidUsernameException.class));

		then(gateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenStaffNotFound_thenThrowsNotFoundException(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();
		willReturn(Optional.empty()).given(gateway).findDetail(new Username(USERNAME), new TenantId(TENANT_ID));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new StaffDetailRequest(USERNAME), principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Staff Not Found"));

		then(gateway).should(never()).findByFilter(any(StaffPhoneFilter.class));
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenStaffFound_thenPresentsDetailWithPhonesEmailsAndAddresses(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();
		StaffDetailProjection detail = new StaffDetailProjection(STAFF_ID, "desc", FULL_NAME, Instant.now(), USERNAME, StaffRole.SUPER_STAFF.getValue());
		willReturn(Optional.of(detail)).given(gateway).findDetail(new Username(USERNAME), new TenantId(TENANT_ID));
		List<StaffPhoneDetailProjection> phones = List.of(new StaffPhoneDetailProjection("081234567890", STAFF_ID));
		List<StaffEmailDetailProjection> emails = List.of(new StaffEmailDetailProjection("gunawan@qlaundry.com", STAFF_ID));
		List<StaffAddressDetailProjection> addresses = List.of(new StaffAddressDetailProjection("Jl. Pandanaran No. 8", STAFF_ID));
		willReturn(phones).given(gateway).findByFilter(phoneFilterCaptor.capture());
		willReturn(emails).given(gateway).findByFilter(emailFilterCaptor.capture());
		willReturn(addresses).given(gateway).findByFilter(addressFilterCaptor.capture());

		useCase.execute(new StaffDetailRequest(USERNAME), principal, presenter);

		then(presenter).should().present(new StaffDetailResponse(detail, phones, emails, addresses, null, null));
		thenSoftly(softly -> {
			softly.then(phoneFilterCaptor.getValue().staffId()).isEqualTo(STAFF_ID);
			softly.then(emailFilterCaptor.getValue().staffId()).isEqualTo(STAFF_ID);
			softly.then(addressFilterCaptor.getValue().staffId()).isEqualTo(STAFF_ID);
		});
	}

	@Test
	void givenStaffFoundWithNoContactInfo_thenPresentsDetailWithEmptyLists(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();
		StaffDetailProjection detail = new StaffDetailProjection(STAFF_ID, "desc", FULL_NAME, Instant.now(), USERNAME, StaffRole.STAFF.getValue());
		willReturn(Optional.of(detail)).given(gateway).findDetail(new Username(USERNAME), new TenantId(TENANT_ID));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffPhoneFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffEmailFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffAddressFilter.class));

		useCase.execute(new StaffDetailRequest(USERNAME), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		StaffDetailResponse response = responseCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(response.phones()).isEmpty();
			softly.then(response.emails()).isEmpty();
			softly.then(response.addresses()).isEmpty();
		});
	}

	@Test
	void givenStaffAndTenantWithAvatars_whenFetchingDetail_thenPresentsSignedAvatarUrls(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();
		StaffDetailProjection detail = new StaffDetailProjection(STAFF_ID, "desc", FULL_NAME, Instant.now(), USERNAME, StaffRole.STAFF.getValue());
		willReturn(Optional.of(detail)).given(gateway).findDetail(new Username(USERNAME), new TenantId(TENANT_ID));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffPhoneFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffEmailFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffAddressFilter.class));
		willReturn(Optional.of("staff/avatar/tnt-semarang-06/stf-303/01JGUNAWAN000000000000000.webp")).given(gateway).findAvatarKey(STAFF_ID);
		willReturn(Optional.of("tenant/avatar/tnt-semarang-06/01JSEMARANG00000000000000.webp")).given(gateway).findTenantAvatarKey(TENANT_ID);
		willReturn("https://b2.example/gunawan.webp?sig=1").given(avatarStorage).presignDownload("staff/avatar/tnt-semarang-06/stf-303/01JGUNAWAN000000000000000.webp");
		willReturn("https://b2.example/semarang.webp?sig=2").given(avatarStorage).presignDownload("tenant/avatar/tnt-semarang-06/01JSEMARANG00000000000000.webp");

		useCase.execute(new StaffDetailRequest(USERNAME), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		StaffDetailResponse response = responseCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(response.avatarUrl()).isEqualTo("https://b2.example/gunawan.webp?sig=1");
			softly.then(response.tenantAvatarUrl()).isEqualTo("https://b2.example/semarang.webp?sig=2");
		});
	}

	@Test
	void givenNoAvatars_whenFetchingDetail_thenPresentsNullAvatarUrls(){
		UserAuthPrincipal principal = UserAuthPrincipal.builder().tenantId(TENANT_ID).build();
		StaffDetailProjection detail = new StaffDetailProjection(STAFF_ID, "desc", FULL_NAME, Instant.now(), USERNAME, StaffRole.STAFF.getValue());
		willReturn(Optional.of(detail)).given(gateway).findDetail(new Username(USERNAME), new TenantId(TENANT_ID));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffPhoneFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffEmailFilter.class));
		willReturn(List.of()).given(gateway).findByFilter(any(StaffAddressFilter.class));
		willReturn(Optional.empty()).given(gateway).findAvatarKey(STAFF_ID);
		willReturn(Optional.empty()).given(gateway).findTenantAvatarKey(TENANT_ID);

		useCase.execute(new StaffDetailRequest(USERNAME), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		then(avatarStorage).shouldHaveNoInteractions();
		StaffDetailResponse response = responseCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(response.avatarUrl()).isNull();
			softly.then(response.tenantAvatarUrl()).isNull();
		});
	}

}
