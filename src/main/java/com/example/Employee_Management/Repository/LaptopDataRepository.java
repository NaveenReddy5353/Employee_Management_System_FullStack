package com.example.Employee_Management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Employee_Management.Model.LaptopData;

public interface LaptopDataRepository extends JpaRepository<LaptopData, Long> {
	List<LaptopData> findByUsername(String username);
	}
