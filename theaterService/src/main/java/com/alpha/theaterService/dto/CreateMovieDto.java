package com.alpha.theaterService.dto;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateMovieDto {
    
	private Long id;
	
	@Length(min=2, max=25 ,message = "length must be betwwen 2 and 25")
	private String title;
	
	@NotBlank(message = "Description is required")
	private String description;
	
	@NotBlank(message = "cast is required")
	private String movieCast;
	
	@NotNull(message = "Duration is required")
	@Positive(message = "Duration must be greater than zero")
	private double duration;
	
	@NotBlank(message = "Movie language is required")
	private String languages;
	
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
	public String getMovieCast() {
		return movieCast;
	}
	public void setMovieCast(String movieCast) {
		this.movieCast = movieCast;
	}
	public double getDuration() {
		return duration;
	}
	public void setDuration(double duration) {
		this.duration = duration;
	}
	public String getLanguages() {
		return languages;
	}
	public void setLanguages(String languages) {
		this.languages = languages;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	
	
	
	
}
