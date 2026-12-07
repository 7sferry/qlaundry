package com.ferry.user.webservice.staff.detail;

import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

public record StaffDetailRestResponse(
	String description,
	String fullName,
	long createdAt,
	String username,
	String role,
	List<Email> emails,
	List<Phone> phones,
	List<Address> addresses,
	String avatarUrl,
	String tenantAvatarUrl){

	public record Email(String email){

	}

	public record Phone(String phone){

	}

	public record Address(String address){

	}

}
