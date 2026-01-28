package com.example.Employee_Management.Model;

import java.time.LocalDateTime;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "User_Table")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Id")
	private int id;
	@Column(name = "USER_NAME")
	private String username;
	@Column(name = "PASSWORD")
	private String password;
	@Column(name = "ROLE")
	private String role;
	@Column(name = "CREATED_AT")
	private LocalDateTime created_at;
	@Column(name = "UPDATED_AT")
	private LocalDateTime updated_at;
	@Column(name = "PROFILE_PIC")
	private String profilePic;
	public User(int id, String username, String password, String role, LocalDateTime created_at,
			LocalDateTime updated_at, String profilePic, String email, Integer version) {
		super();
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.created_at = created_at;
		this.updated_at = updated_at;
		this.profilePic = profilePic;
		this.email = email;
		this.version = version;
	}

	@Override
	public int hashCode() {
		return Objects.hash(created_at, email, id, password, profilePic, role, updated_at, username, version);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		return Objects.equals(created_at, other.created_at) && Objects.equals(email, other.email) && id == other.id
				&& Objects.equals(password, other.password) && Objects.equals(profilePic, other.profilePic)
				&& Objects.equals(role, other.role) && Objects.equals(updated_at, other.updated_at)
				&& Objects.equals(username, other.username) && Objects.equals(version, other.version);
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Column(name = "EMAIL", unique = true, nullable = false)
	private String email;

	public User(int id, String username, String password, String role, LocalDateTime created_at,
			LocalDateTime updated_at, Integer version) {
		super();
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.created_at = created_at;
		this.updated_at = updated_at;
		this.version = version;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public String getProfilePic() {
		return profilePic;
	}

	public void setProfilePic(String profilePic) {
		this.profilePic = profilePic;
	}

	public User(int id, String username, String password, String role, LocalDateTime created_at,
			LocalDateTime updated_at, String profilePic, Integer version) {
		super();
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.created_at = created_at;
		this.updated_at = updated_at;
		this.profilePic = profilePic;
		this.version = version;
	}

	@Version
	@Column(name = "VERSION")
	private Integer version;

	public User() {

	}

	public User(int id, String username, String password, String role, LocalDateTime created_at,
			LocalDateTime updated_at) {
		super();
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.created_at = created_at;
		this.updated_at = updated_at;
	}

	@Override
	public String toString() {
		return "User [id=" + id + ", username=" + username + ", password=" + password + ", role=" + role
				+ ", created_at=" + created_at + ", updated_at=" + updated_at + ", profilePic=" + profilePic
				+ ", email=" + email + ", version=" + version + ", hashCode()=" + hashCode() + ", getEmail()="
				+ getEmail() + ", getVersion()=" + getVersion() + ", getProfilePic()=" + getProfilePic() + ", getId()="
				+ getId() + ", getUsername()=" + getUsername() + ", getPassword()=" + getPassword() + ", getRole()="
				+ getRole() + ", getCreated_at()=" + getCreated_at() + ", getUpdated_at()=" + getUpdated_at()
				+ ", getClass()=" + getClass() + ", toString()=" + super.toString() + "]";
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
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

	public LocalDateTime getCreated_at() {
		return created_at;
	}

	public void setCreated_at(LocalDateTime created_at) {
		this.created_at = created_at;
	}

	public LocalDateTime getUpdated_at() {
		return updated_at;
	}

	public void setUpdated_at(LocalDateTime updated_at) {
		this.updated_at = updated_at;
	}

	@PrePersist
	protected void onCreate() {
		this.created_at = LocalDateTime.now();
		this.updated_at = LocalDateTime.now();
	}

	@PreUpdate
	protected void onUpdate() {
		this.updated_at = LocalDateTime.now();
	}
}
