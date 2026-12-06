package com.ferry.notification.webservice.config;

import com.ferry.common.EnumParser;
import com.ferry.notification.domain.session.SessionType;
import com.ferry.notification.domain.staff.StaffRole;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import com.ferry.utils.token.TokenParser;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class NotificationJwtAuthenticationFilter implements Filter{

	private static final String BEARER_PREFIX = "Bearer ";

	private final TokenParser tokenParser;

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException{
		HttpServletRequest req = (HttpServletRequest) request;
		String header = req.getHeader(HttpHeaders.AUTHORIZATION);
		if(header == null || !header.startsWith(BEARER_PREFIX)){
			chain.doFilter(request, response);
			return;
		}
		String accessToken = header.substring(BEARER_PREFIX.length());
		Map<String, Object> payload = tokenParser.parseToken(accessToken);
		if(payload.isEmpty()){
			chain.doFilter(request, response);
			return;
		}
		SessionType sessionType = EnumParser.parse(SessionType.class, String.valueOf(payload.get("type")))
				.orElse(null);
		StaffRole role = EnumParser.parse(StaffRole.class, String.valueOf(payload.get("role")))
				.orElse(null);
		if(sessionType == null || role == null){
			chain.doFilter(request, response);
			return;
		}
		NotificationAuthPrincipal principal = new NotificationAuthPrincipal(
				String.valueOf(payload.get("userId")),
				String.valueOf(payload.get("sub")),
				String.valueOf(payload.get("fullName")),
				String.valueOf(payload.get("tenantName")),
				String.valueOf(payload.get("tenantId")),
				timeZone(payload.get("timeZone")),
				sessionType,
				role
		);
		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, null, List.of());
		SecurityContextHolder.getContext().setAuthentication(auth);
		chain.doFilter(request, response);
	}

	private static ZoneId timeZone(Object claim){
		try{
			return claim == null ? null : ZoneId.of(claim.toString());
		}catch(DateTimeException e){
			return null;
		}
	}

}
