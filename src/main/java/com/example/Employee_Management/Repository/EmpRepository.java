package com.example.Employee_Management.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Employee_Management.Model.User;

@Repository
public interface EmpRepository extends JpaRepository<User, Integer> {
	Optional<User> findByUsername(String username);
	List<User> findByRole(String role);
	String findRoleByUsername(String username);

	  @Query("SELECT u.id FROM User u WHERE u.username = :username")
	    Long findIdByUsername(@Param("username") String username);
	  
	boolean existsByEmail(String email);
	Optional<User> findByEmail(String email);
	Optional<User> findById(Long id);

}
