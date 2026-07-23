package com.example.Employee_Management_System.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Service.EmployeeService;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {
	@Mock
	private EmpRepository repo;
	
	@InjectMocks
	private EmployeeService service;
	
	@Test
	void testGetUserFromDatabase() {
		User user = new User();

		user.setId(1);
		user.setUsername("Naveen");
		when(repo.findById(1)).thenReturn(Optional.of(user));
		Optional<User> result =
				service.getUserFromDatabase(1);
		
		assertTrue(result.isPresent());
		System.out.println("......................."+result.get());
		assertEquals("Naveen",
		        result.get().getUsername());
		System.out.println("result,,,.... "+result.get().getUsername());
	}
	

}
