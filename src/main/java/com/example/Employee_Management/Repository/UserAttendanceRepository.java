package com.example.Employee_Management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Employee_Management.Model.UserAttendance;

public interface UserAttendanceRepository extends JpaRepository<UserAttendance, Long> {
	List<UserAttendance> findByUser_Id(Long userId);
}
