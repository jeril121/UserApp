package com.userapp.request;

import jakarta.validation.constraints.NotEmpty;

public class UserRegistrationRequest {
	@NotEmpty 
    private String name;
	@NotEmpty(message = "Email is required")
    private String email;
	@NotEmpty
    private String password;
	@NotEmpty
    private String gender;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
    
    
}