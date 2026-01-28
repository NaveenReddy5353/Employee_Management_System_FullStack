package com.example.Employee_Management.Model;

public class UpdateRoleDto {
	    public String newRole;
		public UpdateRoleDto(String currentRole, String newRole) {
			super();
			this.newRole = newRole;
		}
		public String getNewRole() {
			return newRole;
		}
		public void setNewRole(String newRole) {
			this.newRole = newRole;
		}
		@Override
		public String toString() {
			return "UpdateRoleDto [newRole=" + newRole + ", getNewRole()=" + getNewRole() + ", getClass()=" + getClass()
					+ ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
		}
}
