package com.example.Employee_Management_System;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class EmployeeManagementSystemTests {

	@Test
	void testAddition() {
		int a= 5;
		int b = 6;
		int result = a+b;
		assertEquals(11,result);

	}
	@Test
	void testMultiplication() {
		int a= 5;
		int b = 6;
		int result = a*b;
		assertEquals(30,result);
	}
	@Test
	void testNull() {
		Integer a = null;
		assertNull(a);
	}
	@Test
	void testTrue() {
			assertTrue(2<7);
	}

	@Test
	void testFalse() {
			assertFalse(9<7);
	}
}
