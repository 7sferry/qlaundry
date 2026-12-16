package com.ferry.user.core.staff.submitotp;

import com.ferry.user.core.audit.AuthAction;
import com.ferry.user.core.audit.AuthAuditLog;
import com.ferry.user.core.audit.AuthResult;
import com.ferry.user.core.staff.constant.LoginAttemptKey;
import com.ferry.user.core.staff.constant.LoginConstant;
import com.ferry.user.core.staff.constant.PasswordConstant;
import com.ferry.user.core.tools.UserCacheManager;
import com.ferry.user.domain.staff.submitotp.FailedToSubmitOtpException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.*;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffSubmitOtpUseCaseTest{

	private static final String USERNAME = "sitiotpuser";
	private static final String OTP = "998877";
	private static final String OTP_KEY = PasswordConstant.OTP_KEY + USERNAME;
	private static final String OTP_ATTEMPT_KEY = LoginAttemptKey.otpAttempt(USERNAME);

	@Mock
	UserCacheManager cacheManager;
	@Mock
	AuthAuditLog auditLog;
	@InjectMocks
	DefaultStaffSubmitOtpUseCase useCase;
	@Mock
	StaffSubmitOtpPresenter presenter;
	@Captor
	ArgumentCaptor<String> resetTokenCaptor;

	@Test
	void givenBlankUsername_thenThrowsFailedToSubmitOtpExceptionWithConstraintViolationCause(){
		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(" ", OTP), presenter));

		thenSoftly(softly -> softly.then(thrown.getCause()).isInstanceOf(ConstraintViolationException.class));
		then(cacheManager).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenBlankOtp_thenThrowsFailedToSubmitOtpExceptionWithConstraintViolationCause(){
		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(USERNAME, " "), presenter));

		thenSoftly(softly -> softly.then(thrown.getCause()).isInstanceOf(ConstraintViolationException.class));
		then(cacheManager).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenNoOtpCached_thenThrowsFailedToSubmitOtpExceptionWithInvalidOtpMessage(){
		willReturn(Optional.empty()).given(cacheManager).get(OTP_KEY);

		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(USERNAME, OTP), presenter));

		thenSoftly(softly -> softly.then(thrown.getMessage()).isEqualTo("Invalid otp"));
		then(cacheManager).should(never()).increment(anyString(), any(Duration.class));
		then(cacheManager).should(never()).delete(anyString());
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenOtpMismatchBelowTheAttemptLimit_thenThrowsInvalidOtpAndKeepsTheOtp(){
		willReturn(Optional.of("112233")).given(cacheManager).get(OTP_KEY);
		willReturn(1L).given(cacheManager).increment(OTP_ATTEMPT_KEY, PasswordConstant.OTP_DURATION);

		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(USERNAME, OTP), presenter));

		then(auditLog).should().record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.FAILURE, USERNAME);
		thenSoftly(softly -> softly.then(thrown.getMessage()).isEqualTo("Invalid otp"));
		then(cacheManager).should(never()).delete(anyString());
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenOtpMismatchOnTheLastAllowedAttempt_thenThrowsInvalidOtpAndDeletesTheOtp(){
		willReturn(Optional.of("445566")).given(cacheManager).get(OTP_KEY);
		willReturn((long) LoginConstant.OTP_MAX_FAILED_ATTEMPTS).given(cacheManager)
				.increment(OTP_ATTEMPT_KEY, PasswordConstant.OTP_DURATION);

		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(USERNAME, OTP), presenter));

		then(cacheManager).should().delete(OTP_KEY);
		then(cacheManager).should(never()).delete(OTP_ATTEMPT_KEY);
		then(auditLog).should().record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.FAILURE, USERNAME);
		thenSoftly(softly -> softly.then(thrown.getMessage()).isEqualTo("Invalid otp"));
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenTheAttemptLimitIsExceeded_whenSubmittingTheCorrectOtp_thenThrowsInvalidOtpAndDeletesTheOtp(){
		willReturn(Optional.of(OTP)).given(cacheManager).get(OTP_KEY);
		willReturn(LoginConstant.OTP_MAX_FAILED_ATTEMPTS + 1L).given(cacheManager)
				.increment(OTP_ATTEMPT_KEY, PasswordConstant.OTP_DURATION);

		FailedToSubmitOtpException thrown = catchThrowableOfType(FailedToSubmitOtpException.class,
				() -> useCase.execute(new StaffSubmitOtpRequest(USERNAME, OTP), presenter));

		then(cacheManager).should().delete(OTP_KEY);
		then(cacheManager).should(never()).delete(OTP_ATTEMPT_KEY);
		then(cacheManager).should(never()).set(anyString(), any(Object.class), any(Duration.class));
		then(auditLog).should().record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.FAILURE, USERNAME);
		thenSoftly(softly -> softly.then(thrown.getMessage()).isEqualTo("Invalid otp"));
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenValidOtp_thenDeletesOtpAndAttemptsGeneratesResetTokenAndPresentsResponse(){
		willReturn(Optional.of(OTP)).given(cacheManager).get(OTP_KEY);
		willReturn(2L).given(cacheManager).increment(OTP_ATTEMPT_KEY, PasswordConstant.OTP_DURATION);

		useCase.execute(new StaffSubmitOtpRequest(USERNAME, OTP), presenter);

		then(cacheManager).should().delete(OTP_KEY);
		then(cacheManager).should().delete(OTP_ATTEMPT_KEY);
		then(auditLog).should().record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.SUCCESS, USERNAME);
		then(cacheManager).should().set(eq(PasswordConstant.RESET_TOKEN_KEY + USERNAME), resetTokenCaptor.capture(),
				eq(PasswordConstant.RESET_TOKEN_DURATION));
		then(presenter).should().present(new StaffSubmitOtpResponse(resetTokenCaptor.getValue()));

		thenSoftly(softly -> {
			softly.then(resetTokenCaptor.getValue()).isNotBlank();
			softly.then(resetTokenCaptor.getValue()).matches("^[0-9a-f]{64}$");
		});
	}

}
