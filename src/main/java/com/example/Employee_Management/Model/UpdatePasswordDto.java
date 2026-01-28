package com.example.Employee_Management.Model;

public class UpdatePasswordDto {
	 public String currentPassword;
	    public String newPassword;
		public String getCurrentPassword() {
			return currentPassword;
		}
		public void setCurrentPassword(String currentPassword) {
			this.currentPassword = currentPassword;
		}
		public String getNewPassword() {
			return newPassword;
		}
		public void setNewPassword(String newPassword) {
			this.newPassword = newPassword;
		}
		@Override
		public String toString() {
			return "UpdatePasswordDto [currentPassword=" + currentPassword + ", newPassword=" + newPassword
					+ ", getCurrentPassword()=" + getCurrentPassword() + ", getNewPassword()=" + getNewPassword()
					+ ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString()
					+ "]";
		}
		public UpdatePasswordDto(String currentPassword, String newPassword) {
			super();
			this.currentPassword = currentPassword;
			this.newPassword = newPassword;
		}
		public UpdatePasswordDto() {
			super();
			// TODO Auto-generated constructor stub
		}
}
