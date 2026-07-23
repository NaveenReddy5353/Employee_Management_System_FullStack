package com.example.Employee_Management.Model;

import java.time.LocalDate;

public class UserAttendanceDTO {

    private Long attendanceId;
    private String username;
    private String attendanceStatus;
    private LocalDate attendanceDate;
	public Long getAttendanceId() {
		return attendanceId;
	}
	public String getUsername() {
		return username;
	}
	public String getAttendanceStatus() {
		return attendanceStatus;
	}
	public LocalDate getAttendanceDate() {
		return attendanceDate;
	}
	public void setAttendanceId(Long attendanceId) {
		this.attendanceId = attendanceId;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public void setAttendanceStatus(String attendanceStatus) {
		this.attendanceStatus = attendanceStatus;
	}
	public void setAttendanceDate(LocalDate attendanceDate) {
		this.attendanceDate = attendanceDate;
	}
	public UserAttendanceDTO(Long attendanceId, String username, String attendanceStatus, LocalDate attendanceDate) {
		super();
		this.attendanceId = attendanceId;
		this.username = username;
		this.attendanceStatus = attendanceStatus;
		this.attendanceDate = attendanceDate;
	}
	public UserAttendanceDTO() {
	}
}