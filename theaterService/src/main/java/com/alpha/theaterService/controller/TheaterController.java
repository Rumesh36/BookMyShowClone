package com.alpha.theaterService.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import com.alpha.theaterService.dto.CreateShowdto;
import com.alpha.theaterService.dto.CreateTheaterDto;
import com.alpha.theaterService.dto.MovieShowtimeDto;
import com.alpha.theaterService.dto.ResponseStructure;
import com.alpha.theaterService.dto.UpdateShowDto;
import com.alpha.theaterService.dto.UpdateTheaterDto;
import com.alpha.theaterService.entity.Movie;
import com.alpha.theaterService.entity.Seat;
import com.alpha.theaterService.entity.Show;
import com.alpha.theaterService.entity.Theater;
import com.alpha.theaterService.service.AdminService;
import com.alpha.theaterService.service.Theaterservice;

import jakarta.validation.Valid;
@RestController
public class TheaterController {

    @Autowired 
    private Theaterservice tser;
    
    @Autowired
    private AdminService adminservice;

    @PostMapping("/theater/createAccount")
    public ResponseEntity<ResponseStructure<Theater>> create(
            @RequestBody @Valid CreateTheaterDto t) {

        return tser.createTheaterAccount(t);
    }
    
    @GetMapping("/theater/getTheaters")
    public ResponseEntity<ResponseStructure<Theater>> getTheater(@RequestParam Long id){
    	
    	return tser.getTheater(id);
    }
    
    @DeleteMapping("/theater/deleteTheater")
    public ResponseEntity<ResponseStructure<Theater>>deleteTheater(@RequestParam Long id){
    	return tser.deleteTheater(id);
    }
    
    @GetMapping("/theater/movie/getAllMovies")
	public ResponseEntity<ResponseStructure<List<Movie>>> getAllMovies(){
		return adminservice.getAllMovies();
	}
    
    @PostMapping("/theater/createNewShow")
    public ResponseEntity<ResponseStructure<Show>> createNewShow(@RequestParam Long id,@RequestBody @Valid CreateShowdto t){
    	return tser.createShow(id,t);
    }
    
    @GetMapping("/theater/findAllShow")
    public ResponseEntity<ResponseStructure<List<Show>>> findPlayingShows(@RequestParam Long theaterId){
    	return tser.findAllShows(theaterId);
    }
    
    @GetMapping("/theater/findShow")
    public ResponseEntity<ResponseStructure<Show>> findShowsByid(@RequestParam Long id){
    	return tser.findShowsById(id);
    }
    
    @PatchMapping("/theater/updateshow")
    public ResponseEntity<ResponseStructure<Show>> updateShowById(@RequestParam long id,@RequestBody @Valid UpdateShowDto t){
    	return tser.updateShowById(id,t);
    }
    
//    customer to find movie by name
    @GetMapping("/findmovie")
    public ResponseEntity<ResponseStructure<List<Movie>>> findMovieByName(@RequestParam String name){
    	return tser.findMovieByName(name);
    }
    
    @GetMapping("/customer/shows/upcoming")
    public ResponseEntity<ResponseStructure<List<Show>>> getUpcomingShows() {
        return tser.getUpcomingShows(LocalDate.now());
    }
    
    @GetMapping("/customer/buytickets")
    public ResponseEntity<ResponseStructure<List<Show>>> buytickets(@RequestParam String moviename,@RequestParam String language,@RequestParam LocalDate date){
    	return tser.buyTickets(moviename,language, date);
    }
    

    @GetMapping("/shows/seats/available")
    public ResponseEntity<ResponseStructure<List<Seat>>> getAvailableSeats(@RequestParam long id) {
        return tser. findAvailableSeats(id, "AVAILABLE");
    }
    
//    freezee seats 
    @PostMapping("/shows/seats/lock")
    public ResponseEntity<List<Seat>> lockSeats(
            @RequestParam long showId,
            @RequestBody List<String> seatNumbers) {

        List<Seat> seats = tser.lockSeats(showId, seatNumbers);

        return ResponseEntity.ok(seats);
    }
    
//    update theater
    @PatchMapping("/theater/updateAccount")
    public ResponseEntity<ResponseStructure<Theater>> updateAccount(
    		@RequestParam long theaterId,
    		@RequestBody @Valid UpdateTheaterDto theaterdto){
    	
    	return tser.updateAccount(theaterId,theaterdto);
    }
    
//    delete show by theater id and showid
    @DeleteMapping("/theater/show/delete")
    public ResponseEntity<ResponseStructure<Show>> deleteShow(
            @RequestParam long theaterid,
            @RequestParam long showid) {

        return tser.deleteShow(theaterid, showid);
    }
    
//    search show by date and show id
    @GetMapping("/theater/show/findByDate")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByDate(
            @RequestParam long theaterid,
            @RequestParam LocalDate date) {
        ResponseStructure<List<Show>> response =
                tser.findShowsByDate(theaterid, date);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
//    search movie by theater id and name
    @GetMapping("/theater/show/findByMovie")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByMovie(
            @RequestParam long theaterid,
            @RequestParam String title) {

        ResponseStructure<List<Show>> response =
                tser.findShowsByMovie(theaterid, title);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }    
    
//    find by screen no and theater
    @GetMapping("/theater/show/findByScreen")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByScreen(
            @RequestParam long theaterid,
            @RequestParam int screenno) {

        return tser.findShowsByScreen(theaterid, screenno);
    }
    
//    get show deatils
    
    @GetMapping("/theater/show/getShowDetails")
    public ResponseEntity<ResponseStructure<Show>> getShowDetails(
            @RequestParam long theaterid,
            @RequestParam long showid) {

        return tser.getShowDetails(theaterid, showid);
    }
    
//    cancel confirm ticket seats 
    @PutMapping("/shows/seats/cancel")
    public ResponseEntity<List<Seat>> cancelBookedSeats(
            @RequestParam long showId,
            @RequestBody List<String> seatNumbers) {

        return ResponseEntity.ok(
                tser.cancelBookedSeats(showId, seatNumbers));
    }
    
//    update show status
    @PatchMapping("/theater/show/updateStatus")
    public ResponseEntity<ResponseStructure<Show>> updateShowStatus(
            @RequestParam long showId,
            @RequestParam String status) {

        return tser.updateShowStatus(showId, status);
    }
    
//    seat occupancy stats
    @GetMapping("/theater/show/occupancy")
    public ResponseEntity<ResponseStructure<Map<String, Object>>> getShowOccupancy(
            @RequestParam long showId) {

        return tser.getShowOccupancy(showId);
    }
    
//   complete seat layout
    @GetMapping("/theater/show/seatLayout")
    public ResponseEntity<ResponseStructure<List<Seat>>> getSeatLayout(
            @RequestParam long showId) {

        return tser.getSeatLayout(showId);
    }
    
//  booked seats
    @GetMapping("/theater/show/bookedSeats")
    public ResponseEntity<ResponseStructure<List<Seat>>> getBookesSeats(
            @RequestParam long showId) {

        return tser.getBookedSeats(showId);
    }
    
//    get locked seats from redis 
    @GetMapping("/theater/show/lockedSeats")
    public ResponseEntity<ResponseStructure<List<String>>> getLockedSeats(
            @RequestParam long showId) {

        return tser	.getLockedSeats(showId);
    }
    
//    get seats with status
    @GetMapping("/theater/show/seatStatus")
    public ResponseEntity<ResponseStructure<List<Seat>>> getSeatsWithStatus(@RequestParam long showId){
    	
    	return tser.getSeatsWithStatus(showId);
    }
    
    
    @GetMapping("/customer/shows/byMovie")
    public ResponseEntity<ResponseStructure<List<MovieShowtimeDto>>>
    getMovieShowtimes(@RequestParam long movieId) {

        return tser.getMovieShowtimes(movieId);
    }
    
//    movie images and poster
    @GetMapping("/theater/movie/{id}/poster")
    public ResponseEntity<byte[]> getMoviePoster(@PathVariable Long id) {

        Movie movie = adminservice.findMovieById(id).getBody().getData();

        if (movie.getPosterImage() == null) {
            return ResponseEntity.notFound().build();
        }

        String contentType = new Tika().detect(movie.getPosterImage());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(movie.getPosterImage());
    }
    
    
    @GetMapping("/theater/movie/{id}/backdrop")
    public ResponseEntity<byte[]> getMovieBackdrop(@PathVariable Long id) {

        Movie movie = adminservice.findMovieById(id).getBody().getData();

        if (movie.getBackdropImage() == null) {
            return ResponseEntity.notFound().build();
        }

        String contentType = new Tika().detect(movie.getBackdropImage());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(movie.getBackdropImage());
    }
}