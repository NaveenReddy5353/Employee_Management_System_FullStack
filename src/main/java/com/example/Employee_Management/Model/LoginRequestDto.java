package com.example.Employee_Management.Model;

import java.util.Objects;

public class LoginRequestDto {
    private String username;
    private String password;
    private String role;
	@Override
	public int hashCode() {
		return Objects.hash(password, role, username);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		LoginRequestDto other = (LoginRequestDto) obj;
		return Objects.equals(password, other.password) && Objects.equals(role, other.role)
				&& Objects.equals(username, other.username);
	}
	@Override
	public String toString() {
		return "LoginRequestDto [username=" + username + ", password=" + password + ", role=" + role + ", hashCode()="
				+ hashCode() + ", getClass()=" + getClass() + ", toString()=" + super.toString() + "]";
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public LoginRequestDto(String username, String password, String role) {
		super();
		this.username = username;
		this.password = password;
		this.role = role;
	}
	public LoginRequestDto() {
		super();
		// TODO Auto-generated constructor stub
	}
}

