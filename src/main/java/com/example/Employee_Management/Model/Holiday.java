package com.example.Employee_Management.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "holiday_master")
public class Holiday {

    public Holiday() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "holiday_date", nullable = false, unique = true)
    private LocalDate holidayDate;

    @Column(name = "holiday_name", nullable = false)
    private String holidayName;
    @Column(name = "applicable_for")
    private String applicableFor; 
    // ALL / EMPLOYEE / HR / MANAGER / CONTRACT

    @Column(name = "location")
    private String location; 
    // INDIA / HYDERABAD / BANGALORE etc.

    @Column(name = "is_optional")
    private Boolean optional; 
    // true = Optional Holiday, false = Mandatory

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getHolidayDate() {
		return holidayDate;
	}

	public void setHolidayDate(LocalDate holidayDate) {
		this.holidayDate = holidayDate;
	}

	public String getHolidayName() {
		return holidayName;
	}

	public void setHolidayName(String holidayName) {
		this.holidayName = holidayName;
	}

	public String getApplicableFor() {
		return applicableFor;
	}

	public void setApplicableFor(String applicableFor) {
		this.applicableFor = applicableFor;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public Boolean getOptional() {
		return optional;
	}

	public void setOptional(Boolean optional) {
		this.optional = optional;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	@Override
	public int hashCode() {
		return Objects.hash(applicableFor, createdAt, holidayDate, holidayName, id, location, optional,
				updatedAt);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Holiday other = (Holiday) obj;
		return Objects.equals(applicableFor, other.applicableFor) && Objects.equals(createdAt, other.createdAt)&& Objects.equals(holidayDate, other.holidayDate)
				&& Objects.equals(holidayName, other.holidayName) && Objects.equals(id, other.id)
				&& Objects.equals(location, other.location) && Objects.equals(optional, other.optional)
				&& Objects.equals(updatedAt, other.updatedAt);
	}

	@Override
	public String toString() {
		return "Holiday [id=" + id + ", holidayDate=" + holidayDate + ", holidayName=" + holidayName  + ", applicableFor=" + applicableFor + ", location=" + location + ", optional=" + optional
				+ ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + ", getId()=" + getId()
				+ ", getHolidayDate()=" + getHolidayDate() + ", getHolidayName()=" + getHolidayName() + ", getApplicableFor()=" + getApplicableFor()
				+ ", getLocation()=" + getLocation() + ", getOptional()=" + getOptional() + ", getCreatedAt()="
				+ getCreatedAt() + ", getUpdatedAt()=" + getUpdatedAt() + ", hashCode()=" + hashCode() + ", getClass()="
				+ getClass() + ", toString()=" + super.toString() + "]";
	}

	public Holiday(Long id, LocalDate holidayDate, String holidayName, String description, String applicableFor,
			String location, Boolean optional, LocalDateTime createdAt, LocalDateTime updatedAt) {
		super();
		this.id = id;
		this.holidayDate = holidayDate;
		this.holidayName = holidayName;
		this.applicableFor = applicableFor;
		this.location = location;
		this.optional = optional;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

    // getters & setters
}
