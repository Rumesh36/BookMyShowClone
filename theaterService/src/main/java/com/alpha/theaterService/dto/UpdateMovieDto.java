
package com.alpha.theaterService.dto;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UpdateMovieDto {

    @Positive(message = "Movie ID must be greater than zero")
    private Long id;

    @Length(min = 2, max = 30, message = "Title must be between 2 and 30 characters")
    private String title;

    private String description;

    @Length(min = 2, max = 500, message = "Movie cast must be between 2 and 500 characters")
    private String movieCast;

    @Positive(message = "Duration must be greater than zero")
    private Double duration;

    @Length(min = 2, max = 100, message = "Language must be between 2 and 100 characters")
    private String languages;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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

    
}
