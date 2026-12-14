package com.alpha.theaterService.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Movie {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long id;
	private String title;
	private String description;
	private String moviecast;
	private double duration;
	private String languages;
	
	private String trailerUrl;

	private String posterUrl;
	private String backdropUrl;

	@JsonIgnore
	@Column(columnDefinition = "bytea")
	private byte[] posterImage;

	@JsonIgnore
	@Column(columnDefinition = "bytea")
	private byte[] backdropImage;
	
	public Movie() {
		super();
	}

	public Movie(String title, String description, String moviecast, double duration, String languages) {
		super();
		this.title = title;
		this.description = description;
		this.moviecast= moviecast;
		this.duration = duration;
		this.languages = languages;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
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
		return moviecast;
	}

	public void setCast(String moviecast) {
		this.moviecast = moviecast;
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

	public String getMoviecast() {
		return moviecast;
	}

	public void setMoviecast(String moviecast) {
		this.moviecast = moviecast;
	}

	public String getTrailerUrl() {
		return trailerUrl;
	}

	public void setTrailerUrl(String trailerUrl) {
		this.trailerUrl = trailerUrl;
	}

	public String getPosterUrl() { return posterUrl; }

	public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

	public String getBackdropUrl() { return backdropUrl; }

	public void setBackdropUrl(String backdropUrl) { this.backdropUrl = backdropUrl; }

	public byte[] getPosterImage() {
		return posterImage;
	}

	public void setPosterImage(byte[] posterImage) {
		this.posterImage = posterImage;
	}

	public byte[] getBackdropImage() {
		return backdropImage;
	}

	public void setBackdropImage(byte[] backdropImage) {
		this.backdropImage = backdropImage;
	}
	
}
