package com.example.Employee_Management.Model;

import lombok.Data;

@Data
public class FormResponseDto {
    private String name;
    private String email;
    private String role;
    private String comments;
	public FormResponseDto(String name, String email, String role, String comments) {
		super();
		this.name = name;
		this.email = email;
		this.role = role;
		this.comments = comments;
	}
	@Override
	public String toString() {
		return "FormResponseDto [name=" + name + ", email=" + email + ", role=" + role + ", comments=" + comments
				+ ", getName()=" + getName() + ", getEmail()=" + getEmail() + ", getRole()=" + getRole()
				+ ", getComments()=" + getComments() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode()
				+ ", toString()=" + super.toString() + "]";
	}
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
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
}

