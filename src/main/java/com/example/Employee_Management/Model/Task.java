package com.example.Employee_Management.Model;

import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "TASK_TABLE")
public class Task {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;

    @Column(name = "TASK_NAME", nullable = false)
    private String taskName;
    
    @CreationTimestamp
    @Column(name = "CREATED_DATE", nullable = false, updatable = false)
    private LocalDate createdDate;

    @Column(name = "DUE_DATE", nullable = false)
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public LocalDate getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}

	@Override
	public String toString() {
		return "Task [taskId=" + taskId + ", taskName=" + taskName + ", createdDate=" + createdDate + ", dueDate="
				+ dueDate + ", user=" + user + ", getTaskId()=" + getTaskId() + ", getTaskName()=" + getTaskName()
				+ ", getDueDate()=" + getDueDate() + ", getUser()=" + getUser() + ", getCreatedDate()="
				+ getCreatedDate() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + ", toString()="
				+ super.toString() + "]";
	}

	public Task(Long taskId, String taskName, LocalDate dueDate, User user) {
		super();
		this.taskId = taskId;
		this.taskName = taskName;
		this.dueDate = dueDate;
		this.user = user;
	}

	public Task() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Task(Long taskId, String taskName, LocalDate createdDate, LocalDate dueDate, User user) {
		super();
		this.taskId = taskId;
		this.taskName = taskName;
		this.createdDate = createdDate;
		this.dueDate = dueDate;
		this.user = user;
	}

}
