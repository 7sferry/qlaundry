package com.ferry.user.core.staff.submitotp;

import com.ferry.user.core.audit.AuthAction;
import com.ferry.user.core.audit.AuthAuditLog;
import com.ferry.user.core.audit.AuthResult;
import com.ferry.user.core.staff.constant.LoginAttemptKey;
import com.ferry.user.core.staff.constant.LoginConstant;
import com.ferry.user.core.staff.constant.PasswordConstant;
import com.ferry.user.core.tools.UserCacheManager;
import com.ferry.user.domain.common.Username;
import com.ferry.user.domain.staff.submitotp.FailedToSubmitOtpException;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffSubmitOtpUseCase implements StaffSubmitOtpUseCase {
	private static final int RESET_TOKEN_BYTES = 32;

	private final UserCacheManager cacheManager;
	private final AuthAuditLog auditLog;

	@Override
	public void execute(StaffSubmitOtpRequest request, StaffSubmitOtpPresenter presenter){
		String subject = request.username();
		try{
			request.validate();
			Username username = new Username(request.username());
			String otpKey = PasswordConstant.OTP_KEY + username.value();
			String otpAttemptKey = LoginAttemptKey.otpAttempt(LoginAttemptKey.normalize(username.value()));
			String otp = cacheManager.get(otpKey)
					.orElseThrow(() -> new FailedToSubmitOtpException("Invalid otp"));
			long attempts = cacheManager.increment(otpAttemptKey, PasswordConstant.OTP_DURATION);
			if(attempts > LoginConstant.OTP_MAX_FAILED_ATTEMPTS){
				cacheManager.delete(otpKey);
				throw new FailedToSubmitOtpException("Invalid otp");
			}
			if(!MessageDigest.isEqual(otp.getBytes(StandardCharsets.UTF_8), request.otp().getBytes(StandardCharsets.UTF_8))){
				if(attempts == LoginConstant.OTP_MAX_FAILED_ATTEMPTS){
					cacheManager.delete(otpKey);
				}
				throw new FailedToSubmitOtpException("Invalid otp");
			}
			cacheManager.delete(otpKey);
			cacheManager.delete(otpAttemptKey);
			String resetToken = generateResetToken();
			cacheManager.set(PasswordConstant.RESET_TOKEN_KEY + username.value(), resetToken,
					PasswordConstant.RESET_TOKEN_DURATION);
			auditLog.record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.SUCCESS, subject);
			presenter.present(new StaffSubmitOtpResponse(resetToken));
		} catch (FailedToSubmitOtpException e){
			auditLog.record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.FAILURE, subject);
			throw e;
		} catch (Exception e){
			auditLog.record(AuthAction.STAFF_SUBMIT_OTP, AuthResult.FAILURE, subject);
			throw new FailedToSubmitOtpException(e);
		}
	}

	private String generateResetToken(){
		byte[] tokenBytes = new byte[RESET_TOKEN_BYTES];
		PasswordConstant.getRandom().nextBytes(tokenBytes);
		return HexFormat.of().formatHex(tokenBytes);
	}

}
