package com.alpha.theaterService.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.theaterService.dto.CreateMovieDto;
import com.alpha.theaterService.dto.ResponseStructure;
import com.alpha.theaterService.dto.UpdateMovieDto;
import com.alpha.theaterService.entity.Movie;
import com.alpha.theaterService.exception.FailedToaddMediaException;
import com.alpha.theaterService.exception.MovieAlreadyExistException;
import com.alpha.theaterService.exception.MovieNotExistException;
import com.alpha.theaterService.repository.AdminRepository;

@Service
public class AdminService {

	@Autowired
	private AdminRepository adminrepo;
	
	@Autowired
	private ImageCompressionService imageCompressionService;

	@Autowired
	private SupabaseStorageService supabaseStorageService;
	
	@Transactional
	public ResponseEntity<ResponseStructure<Movie>> createMovie(CreateMovieDto t) {
		Optional<Movie> movieOptional = adminrepo.findByTitleIgnoreCase(t.getTitle());
		
		if(movieOptional.isPresent()) {
			throw new MovieAlreadyExistException("Movie Already Exist..");
		}
		
		Movie newMovie = new Movie();
		
		newMovie.setTitle(t.getTitle());
		newMovie.setDescription(t.getDescription());
		newMovie.setCast(t.getMovieCast());
		newMovie.setDuration(t.getDuration());
		newMovie.setLanguages(t.getLanguages());
		newMovie.setTrailerUrl(t.getTrailerUrl());
		
//		image compression
		if (t.getPosterImage() != null && !t.getPosterImage().isEmpty()) {
		    newMovie.setPosterImage(
		            imageCompressionService.compressPoster(t.getPosterImage()));
		}

		if (t.getBackdropImage() != null && !t.getBackdropImage().isEmpty()) {
		    newMovie.setBackdropImage(
		            imageCompressionService.compressBackdrop(t.getBackdropImage()));
		}

		Movie savedMovie = adminrepo.save(newMovie);

		// Upload compressed WebP artwork to object storage; keep image bytes out
		// of PostgreSQL once the corresponding upload succeeds.
		if (savedMovie.getPosterImage() != null && savedMovie.getPosterImage().length > 0) {
		    savedMovie.setPosterUrl(supabaseStorageService.uploadMovieImage(
		            savedMovie.getId(), "poster", savedMovie.getPosterImage()));
		    savedMovie.setPosterImage(null);
		}
		if (savedMovie.getBackdropImage() != null && savedMovie.getBackdropImage().length > 0) {
		    savedMovie.setBackdropUrl(supabaseStorageService.uploadMovieImage(
		            savedMovie.getId(), "backdrop", savedMovie.getBackdropImage()));
		    savedMovie.setBackdropImage(null);
		}
		if (savedMovie.getPosterUrl() != null || savedMovie.getBackdropUrl() != null) {
		    savedMovie = adminrepo.save(savedMovie);
		}
		
		ResponseStructure<Movie> rs = new ResponseStructure<Movie>();
		rs.setStatuscode(HttpStatus.CREATED.value());

        rs.setMessage("NEW Movie CREATED SUCCESSFULLY");

        rs.setData(savedMovie);

        return new ResponseEntity<ResponseStructure<Movie>>(
                rs, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseStructure<Movie>> findMovieById(Long id) {
		Optional<Movie> movieOptional = adminrepo.findById(id);
		
		if(movieOptional.isPresent()) {
			ResponseStructure<Movie> response = new ResponseStructure<>();
	        Movie movie = movieOptional.get();

	        response.setStatuscode(HttpStatus.OK.value());
	        response.setMessage("MOVIE FOUND SUCCESSFULLY");
	        response.setData(movie);
	        return new ResponseEntity<>(response, HttpStatus.OK);
	        
		}
		throw new MovieNotExistException("Movie not exist");
	}
	
//	delete movies

	public ResponseEntity<ResponseStructure<Movie>> deleteMovieById(Long id) {
		Optional<Movie> movieOptional = adminrepo.findById(id);
		
		if(movieOptional.isPresent()) {
			Movie movie = movieOptional.get();

	        adminrepo.deleteById(id);
	        ResponseStructure<Movie> rs = new ResponseStructure<>();
	        rs.setStatuscode(HttpStatus.OK.value());
	        rs.setMessage("MOVIE DELETED SUCCESSFULLY");
	        rs.setData(movie);

	        return new ResponseEntity<>(rs, HttpStatus.OK);
		}
		throw new MovieNotExistException("Movie not exist");	
	}

//	get all movies
	public ResponseEntity<ResponseStructure<List<Movie>>> getAllMovies() {
		List<Movie> allmovie = adminrepo.findAll();
		ResponseStructure<List<Movie>> rs = new ResponseStructure<>();
		
		if(allmovie.isEmpty()) {
			rs.setStatuscode(HttpStatus.NOT_FOUND.value());
			rs.setMessage("No movie Found");
			rs.setData(allmovie);
			
			  return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
		}
		rs.setStatuscode(HttpStatus.OK.value());
		rs.setMessage("All Movies Fetched Sucessfully");
		rs.setData(allmovie);
		
		  return new ResponseEntity<>(rs, HttpStatus.OK);
		
	}
//search movie 
	public ResponseStructure<List<Movie>> findMovieByName(String title) {
        List<Movie> movies = adminrepo.findByTitleContainsIgnoreCase(title);

        if (movies.isEmpty()) {
            throw new MovieNotExistException("MOVIE NOT FOUND");
        }

        ResponseStructure<List<Movie>> response = new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("MOVIES FOUND SUCCESSFULLY");
        response.setData(movies);

        return response;
    }
	
	// Update movie

	@Transactional
	public ResponseStructure<Movie> updateMovie(UpdateMovieDto dto) {

	    Movie movie = adminrepo.findById(dto.getId())
	            .orElseThrow(() ->
	                new MovieNotExistException("MOVIE NOT FOUND"));

	    if (dto.getTitle() != null) {
	        movie.setTitle(dto.getTitle());
	    }

	    if (dto.getDescription() != null) {
	        movie.setDescription(dto.getDescription());
	    }

	    if (dto.getMovieCast() != null) {
	        movie.setCast(dto.getMovieCast());
	    }

	    if (dto.getLanguages() != null) {
	        movie.setLanguages(dto.getLanguages());
	    }

	    if (dto.getDuration() != null) {
	        movie.setDuration(dto.getDuration());
	    }
	    
	    if (dto.getTrailerUrl() != null) {
	        movie.setTrailerUrl(dto.getTrailerUrl());
	    }
	    
//	    images compression
	    if (dto.getPosterImage() != null && !dto.getPosterImage().isEmpty()) {
	        byte[] compressedPoster = imageCompressionService.compressPoster(dto.getPosterImage());
	        movie.setPosterUrl(supabaseStorageService.uploadMovieImage(
	                movie.getId(), "poster", compressedPoster));
	        movie.setPosterImage(null);
	    }

	    if (dto.getBackdropImage() != null && !dto.getBackdropImage().isEmpty()) {
	        byte[] compressedBackdrop = imageCompressionService.compressBackdrop(dto.getBackdropImage());
	        movie.setBackdropUrl(supabaseStorageService.uploadMovieImage(
	                movie.getId(), "backdrop", compressedBackdrop));
	        movie.setBackdropImage(null);
	    }

	    adminrepo.save(movie);

	    ResponseStructure<Movie> response = new ResponseStructure<>();

	    response.setStatuscode(200);
	    response.setMessage("MOVIE DETAILS UPDATED SUCCESSFULLY");
	    response.setData(movie);

	    return response;
	}

	/**
	 * One-time migration of existing PostgreSQL bytea artwork to Supabase Storage.
	 * Legacy bytes are retained unless the explicit cleanup flag is enabled.
	 */
	public int migrateLegacyMovieMedia(boolean clearLegacyBytes) {
		int migrated = 0;
		for (Movie movie : adminrepo.findAll()) {
			boolean changed = false;
			byte[] poster = movie.getPosterImage();
			byte[] backdrop = movie.getBackdropImage();

			if ((movie.getPosterUrl() == null || movie.getPosterUrl().isBlank())
			        && poster != null && poster.length > 0) {
				movie.setPosterUrl(supabaseStorageService.uploadMovieImage(
				        movie.getId(), "poster", poster));
				changed = true;
			}
			if ((movie.getBackdropUrl() == null || movie.getBackdropUrl().isBlank())
			        && backdrop != null && backdrop.length > 0) {
				movie.setBackdropUrl(supabaseStorageService.uploadMovieImage(
				        movie.getId(), "backdrop", backdrop));
				changed = true;
			}
			if (clearLegacyBytes) {
				if (movie.getPosterUrl() != null && !movie.getPosterUrl().isBlank()) {
					movie.setPosterImage(null);
				}
				if (movie.getBackdropUrl() != null && !movie.getBackdropUrl().isBlank()) {
					movie.setBackdropImage(null);
				}
			}
			if (changed || clearLegacyBytes) {
				adminrepo.save(movie);
				if (changed) migrated++;
			}
		}
		return migrated;
	}
}
