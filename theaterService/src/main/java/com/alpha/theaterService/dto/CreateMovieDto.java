package com.alpha.theaterService.dto;

import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateMovieDto {
    
	private Long id;
	
	@Length(min=2, max=50 ,message = "length must be betwwen 2 and 50")
	private String title;
	
	@NotBlank(message = "Description is required")
	private String description;
	
	@NotBlank(message = "cast is required")
	private String movieCast;
	
	@NotNull(message = "Duration is required")
	@Positive(message = "Duration must be greater than zero")
	private Double duration;
	
	@NotBlank(message = "Movie language is required")
	private String languages;
	
//	new fields 
	@Size(max = 500, message = "Trailer URL cannot exceed 500 characters")
	@Pattern(
	    regexp = "^$|^(https?://)?(www\\.)?(youtube\\.com|youtu\\.be)/.+$",
	    message = "Please provide a valid YouTube trailer URL"
	)
	private String trailerUrl;

	private MultipartFile posterImage;

	private MultipartFile backdropImage;
	
	
	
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
	public Double getDuration() {
		return duration;
	}
	public void setDuration(Double duration) {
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
	public String getTrailerUrl() {
		return trailerUrl;
	}
	public void setTrailerUrl(String trailerUrl) {
		this.trailerUrl = trailerUrl;
	}
	public MultipartFile getPosterImage() {
		return posterImage;
	}
	public void setPosterImage(MultipartFile posterImage) {
		this.posterImage = posterImage;
	}
	public MultipartFile getBackdropImage() {
		return backdropImage;
	}
	public void setBackdropImage(MultipartFile backdropImage) {
		this.backdropImage = backdropImage;
	}
	
	
	
	
}
