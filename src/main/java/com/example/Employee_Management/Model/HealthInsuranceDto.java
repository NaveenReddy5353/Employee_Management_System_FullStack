package com.example.Employee_Management.Model;

public class HealthInsuranceDto {

	private String name;
	private Integer age;
	private String gender;
	private String email;
	private String nomineeName;
	private String nomineeRelationship;
	private String nomineeContact;

	public HealthInsuranceDto() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNomineeName() {
		return nomineeName;
	}

	public void setNomineeName(String nomineeName) {
		this.nomineeName = nomineeName;
	}

	public String getNomineeRelationship() {
		return nomineeRelationship;
	}

	public void setNomineeRelationship(String nomineeRelationship) {
		this.nomineeRelationship = nomineeRelationship;
	}

	public String getNomineeContact() {
		return nomineeContact;
	}

	public void setNomineeContact(String nomineeContact) {
		this.nomineeContact = nomineeContact;
	}

	@Override
	public String toString() {
		return "HealthInsuranceDto [name=" + name + ", age=" + age + ", gender=" + gender + ", email=" + email
				+ ", nomineeName=" + nomineeName + ", nomineeRelationship=" + nomineeRelationship + ", nomineeContact="
				+ nomineeContact + "]";
	}
}
