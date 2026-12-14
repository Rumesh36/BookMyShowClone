
package com.alpha.theaterService.service;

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

        if (movieOptional.isPresent()) {
            throw new MovieAlreadyExistException("Movie Already Exist..");
        }

        Movie newMovie = new Movie();

        newMovie.setTitle(t.getTitle());
        newMovie.setDescription(t.getDescription());
        newMovie.setCast(t.getMovieCast());
        newMovie.setDuration(t.getDuration());
        newMovie.setLanguages(t.getLanguages());
        newMovie.setTrailerUrl(t.getTrailerUrl());

        // Compress images and keep bytes in local variables.
        byte[] compressedPoster = null;
        byte[] compressedBackdrop = null;

        if (t.getPosterImage() != null && !t.getPosterImage().isEmpty()) {
            compressedPoster =
                    imageCompressionService.compressPoster(t.getPosterImage());
        }

        if (t.getBackdropImage() != null && !t.getBackdropImage().isEmpty()) {
            compressedBackdrop =
                    imageCompressionService.compressBackdrop(t.getBackdropImage());
        }

        // Save movie first to generate its ID.
        Movie savedMovie = adminrepo.save(newMovie);

        // Upload compressed WebP images to Supabase Storage.
        if (compressedPoster != null && compressedPoster.length > 0) {
            savedMovie.setPosterUrl(
                    supabaseStorageService.uploadMovieImage(
                            savedMovie.getId(),
                            "poster",
                            compressedPoster
                    )
            );
        }

        if (compressedBackdrop != null && compressedBackdrop.length > 0) {
            savedMovie.setBackdropUrl(
                    supabaseStorageService.uploadMovieImage(
                            savedMovie.getId(),
                            "backdrop",
                            compressedBackdrop
                    )
            );
        }

        // Save the generated public URLs in PostgreSQL.
        if (savedMovie.getPosterUrl() != null
                || savedMovie.getBackdropUrl() != null) {
            savedMovie = adminrepo.save(savedMovie);
        }

        ResponseStructure<Movie> rs = new ResponseStructure<>();

        rs.setStatuscode(HttpStatus.CREATED.value());
        rs.setMessage("NEW Movie CREATED SUCCESSFULLY");
        rs.setData(savedMovie);

        return new ResponseEntity<>(
                rs, HttpStatus.CREATED
        );
    }

    public ResponseEntity<ResponseStructure<Movie>> findMovieById(Long id) {

        Optional<Movie> movieOptional = adminrepo.findById(id);

        if (movieOptional.isPresent()) {

            ResponseStructure<Movie> response = new ResponseStructure<>();

            Movie movie = movieOptional.get();

            response.setStatuscode(HttpStatus.OK.value());
            response.setMessage("MOVIE FOUND SUCCESSFULLY");
            response.setData(movie);

            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        throw new MovieNotExistException("Movie not exist");
    }

    // Delete movies
    public ResponseEntity<ResponseStructure<Movie>> deleteMovieById(Long id) {

        Optional<Movie> movieOptional = adminrepo.findById(id);

        if (movieOptional.isPresent()) {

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

    // Get all movies
    public ResponseEntity<ResponseStructure<List<Movie>>> getAllMovies() {

        List<Movie> allmovie = adminrepo.findAll();

        ResponseStructure<List<Movie>> rs = new ResponseStructure<>();

        if (allmovie.isEmpty()) {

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

    // Search movie
    public ResponseStructure<List<Movie>> findMovieByName(String title) {

        List<Movie> movies =
                adminrepo.findByTitleContainsIgnoreCase(title);

        if (movies.isEmpty()) {
            throw new MovieNotExistException("MOVIE NOT FOUND");
        }

        ResponseStructure<List<Movie>> response =
                new ResponseStructure<>();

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

        // Compress and upload new poster directly to Supabase.
        if (dto.getPosterImage() != null
                && !dto.getPosterImage().isEmpty()) {

            byte[] compressedPoster =
                    imageCompressionService.compressPoster(
                            dto.getPosterImage()
                    );

            movie.setPosterUrl(
                    supabaseStorageService.uploadMovieImage(
                            movie.getId(),
                            "poster",
                            compressedPoster
                    )
            );
        }

        // Compress and upload new backdrop directly to Supabase.
        if (dto.getBackdropImage() != null
                && !dto.getBackdropImage().isEmpty()) {

            byte[] compressedBackdrop =
                    imageCompressionService.compressBackdrop(
                            dto.getBackdropImage()
                    );

            movie.setBackdropUrl(
                    supabaseStorageService.uploadMovieImage(
                            movie.getId(),
                            "backdrop",
                            compressedBackdrop
                    )
            );
        }

        adminrepo.save(movie);

        ResponseStructure<Movie> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("MOVIE DETAILS UPDATED SUCCESSFULLY");
        response.setData(movie);

        return response;
    }
}
