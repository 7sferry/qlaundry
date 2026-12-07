package com.ferry.user.webservice.config;

import com.ferry.user.core.tenant.resendconfirmation.TenantResendConfirmationResponse;
import com.ferry.user.domain.common.exception.*;
import com.ferry.user.domain.staff.forgottenpassword.FailedToResetPasswordException;
import com.ferry.user.domain.staff.login.FailedToLoginException;
import com.ferry.user.domain.staff.login.LoginChallenge;
import com.ferry.user.domain.staff.login.LoginChallengeRequiredException;
import com.ferry.user.domain.staff.refresh.ExpiredSessionException;
import com.ferry.user.domain.staff.registration.TurnstileVerificationException;
import com.ferry.user.domain.staff.submitotp.FailedToSubmitOtpException;
import com.ferry.user.domain.tenant.confirmregistration.FailedToConfirmTenantException;
import com.ferry.user.domain.tenant.resendconfirmation.FailedToResendConfirmationException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@RestControllerAdvice
@Slf4j
public class UserWebExceptionHandler{

	@ExceptionHandler(ExpiredSessionException.class)
	ProblemDetail handleExpiredSession(ExpiredSessionException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, e.getMessage());
	}

	@ExceptionHandler({InvalidUsernameException.class, TurnstileVerificationException.class,
			InvalidPasswordException.class, InvalidUserStateException.class,
			InvalidAvatarException.class, ConstraintViolationException.class})
	ProblemDetail handleBadRequest(RuntimeException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail handleUnreadableBody(HttpMessageNotReadableException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"Request body is malformed or carries a value outside the accepted set");
	}

	@ExceptionHandler(NotFoundException.class)
	ProblemDetail handleNotFoundRequest(RuntimeException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(PasswordPolicyException.class)
	ProblemDetail handlePasswordPolicy(PasswordPolicyException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
	}

	@ExceptionHandler(LoginChallengeRequiredException.class)
	ProblemDetail handleLoginChallengeRequired(LoginChallengeRequiredException e){
		log.atWarn().log(e::getMessage);
		String detail = e.challenge() == LoginChallenge.OTP
				? "A one-time code sent to your email is required to sign in"
				: "Captcha verification is required to sign in";
		ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.PRECONDITION_REQUIRED, detail);
		body.setProperty("challenge", e.challenge().name());
		return body;
	}

	@ExceptionHandler(FailedToLoginException.class)
	ProblemDetail handleLoginError(FailedToLoginException e){
		log.atWarn().setCause(e).log(e::getMessage);
		ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Incorrect username or password");
		if(e.challenge() != null){
			body.setProperty("challenge", e.challenge().name());
		}
		return body;
	}

	@ExceptionHandler(FailedToResetPasswordException.class)
	ProblemDetail handleResetPasswordError(FailedToResetPasswordException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Failed to Reset Password. Please try again.");
	}

	@ExceptionHandler(FailedToSubmitOtpException.class)
	ProblemDetail handleSubmitOtpError(FailedToSubmitOtpException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid OTP.");
	}

	@ExceptionHandler(FailedToConfirmTenantException.class)
	ProblemDetail handleConfirmTenantError(FailedToConfirmTenantException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid or expired confirmation link.");
	}

	@ExceptionHandler(AvatarStorageException.class)
	ProblemDetail handleAvatarStorage(AvatarStorageException e){
		log.atError().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Avatar storage is unavailable. Please try again.");
	}

	@ExceptionHandler(ForbiddenActionException.class)
	ProblemDetail handleForbidden(ForbiddenActionException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
	}

	@ExceptionHandler(Throwable.class)
	ProblemDetail handleError(Throwable e){
		log.atError().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Error");
	}

}
