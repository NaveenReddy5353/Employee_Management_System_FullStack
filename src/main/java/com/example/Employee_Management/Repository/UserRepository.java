package com.example.Employee_Management.Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import com.example.Employee_Management.Model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

	@Query("SELECT u.id FROM User u WHERE u.username = :username")
	Long findIdByUsername(@Param("username") String username);

	@Query("SELECT u FROM User u WHERE u.username = :username")
	Optional<User> findByUsername(String username);

	

}
