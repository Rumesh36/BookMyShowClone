package com.alpha.theaterService.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;

public class UpdateShowDto {

//	private Long id;
	 @FutureOrPresent(message = "Show date cannot be in the past")
	private LocalDate date;
	 
	private LocalTime time;
	
	@Positive(message = "Screen number must be greater than zero")
	private Integer screenno;
	
	public LocalDate getDate() {
		return date;
	}
	public void setDate(LocalDate date) {
		this.date = date;
	}
	public LocalTime getTime() {
		return time;
	}
	public void setTime(LocalTime time) {
		this.time = time;
	}
	public Integer getScreenno() {
		return screenno;
	}
	public void setScreenno(Integer screenno) {
		this.screenno = screenno;
	}
	
	
}
