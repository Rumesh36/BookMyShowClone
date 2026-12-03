package com.alpha.theaterService.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.hibernate.validator.constraints.Length;

import com.alpha.theaterService.entity.Seat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
public class CreateShowdto {

	@Length(min=2,message="show title length must be greater than 2")
	private String title;
	
	@NotBlank(message = "Description is required")
	private String description;
	
	@NotNull(message = "Show date is required")
	@FutureOrPresent(message = "Show date cannot be in the past")
	private LocalDate date;
	
    @NotNull(message = "Show time is required")
	private LocalTime time;
    
    @NotBlank(message = "Language is required")
	private String language;
    
    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be greater than zero")
	private double duration;
    
    @NotNull(message = "Screen number is required")
    @Positive(message = "Screen number must be greater than zero")
	private int screenno;
    
    @NotNull(message = "Movie ID is required")
    @Positive(message = "Movie ID must be greater than zero")
	private Long movieid;
    
    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price cannot be negative")
	private Double price;
    
    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than zero")
	private int capacity;
	
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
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
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public double getDuration() {
		return duration;
	}
	public void setDuration(double duration) {
		this.duration = duration;
	}
	public int getScreenno() {
		return screenno;
	}
	public void setScreenno(int screenno) {
		this.screenno = screenno;
	}
	public Long getMovieid() {
		return movieid;
	}
	public void setMovieid(Long movieid) {
		this.movieid = movieid;
	}
	public Double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public int getCapacity() {
		return capacity;
	}
	public void setCapacity(int capacity) {
		this.capacity = capacity;
	}
	
	
}
