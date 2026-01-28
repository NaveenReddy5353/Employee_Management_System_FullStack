package com.example.Employee_Management.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Employee_Management.Model.Holiday;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    List<Holiday> findByLocation(String location);

    List<Holiday> findByApplicableFor(String applicableFor);

    List<Holiday> findByHolidayDateBetween(LocalDate start, LocalDate end);
}

