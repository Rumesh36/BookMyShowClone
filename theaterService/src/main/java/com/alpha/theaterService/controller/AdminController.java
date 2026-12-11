package com.alpha.theaterService.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.theaterService.dto.CreateMovieDto;
import com.alpha.theaterService.dto.ResponseStructure;
import com.alpha.theaterService.dto.UpdateMovieDto;
import com.alpha.theaterService.entity.Movie;
import com.alpha.theaterService.service.AdminService;

import jakarta.validation.Valid;

@RestController
public class AdminController {

	@Autowired
	private AdminService adminservice;
	
	@PostMapping( value = "/admin/movie/createmovie",
		    consumes = "multipart/form-data")
	public ResponseEntity<ResponseStructure<Movie>> createTheater(@ModelAttribute @Valid CreateMovieDto t){
		
		return adminservice.createMovie(t);
	}
	
	@GetMapping("/admin/movie/find")
	public ResponseEntity<ResponseStructure<Movie>>findMovie(@RequestParam Long id){
		return adminservice.findMovieById(id);
	}
	
	@GetMapping("/admin/movie/getAllMovies")
	public ResponseEntity<ResponseStructure<List<Movie>>> getAllMovies(){
		return adminservice.getAllMovies();
	}
	
	@DeleteMapping("/admin/movie/delete")
	public ResponseEntity<ResponseStructure<Movie>> deleteMovie(@RequestParam Long id){
		return adminservice.deleteMovieById(id);
	}
	
//	search movie 
	@GetMapping("/admin/movie/search")
    public ResponseEntity<ResponseStructure<List<Movie>>> findMovieByName(
            @RequestParam String title) {

        ResponseStructure<List<Movie>> response =
                adminservice.findMovieByName(title);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
	
//	update movie 
	@PutMapping(value = "/admin/movie/update",
    consumes = "multipart/form-data")
    public ResponseEntity<ResponseStructure<Movie>> updateMovie(
    		@ModelAttribute @Valid UpdateMovieDto dto) {

        ResponseStructure<Movie> response = adminservice.updateMovie(dto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
	
}
