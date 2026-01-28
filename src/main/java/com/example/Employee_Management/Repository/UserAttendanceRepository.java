package com.example.Employee_Management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Employee_Management.Model.UserAttendance;

public interface UserAttendanceRepository extends JpaRepository<UserAttendance, Long> {
}
