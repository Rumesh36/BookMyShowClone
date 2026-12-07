package com.alpha.theaterService.service;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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
import com.alpha.theaterService.exception.MovieNotExistException;
import com.alpha.theaterService.exception.SeatNotAvailableException;
import com.alpha.theaterService.exception.SeatNotFoundException;
import com.alpha.theaterService.exception.ShowAlreadyExistException;
import com.alpha.theaterService.exception.ShowNotExistException;
import com.alpha.theaterService.exception.TheaterAlreadyExistWithContactException;
import com.alpha.theaterService.exception.TheaterNotExistException;
import com.alpha.theaterService.repository.AdminRepository;
import com.alpha.theaterService.repository.SeatRepository;
import com.alpha.theaterService.repository.ShowRepository;
import com.alpha.theaterService.repository.TheaterRepository;

import jakarta.transaction.Transactional;

@Service
public class Theaterservice {
	 @Autowired
	    private TheaterRepository theaterRepo; 
	 @Autowired
	 private ShowRepository showrepo;
	 @Autowired
	 private AdminRepository adminrepo;
	 
	 @Autowired
	 private SeatRepository seatRepo;
	 
	 @Autowired
	 private RedisTemplate<String, String> redisTemplate;

//	 create theater
	    public ResponseEntity<ResponseStructure<Theater>> createTheaterAccount(CreateTheaterDto createTheaterDto) {

	        Optional<Theater> theaterOptional =
	                theaterRepo.findByContactNum(createTheaterDto.getContactNum());

	        if (theaterOptional.isPresent()) {
	            throw new TheaterAlreadyExistWithContactException();
	        }

	        Theater newthTheater = new Theater();

	        newthTheater.setName(createTheaterDto.getName());
	        newthTheater.setAddress(createTheaterDto.getAddress());
	        newthTheater.setCity(createTheaterDto.getCity());
	        newthTheater.setContactNum(createTheaterDto.getContactNum());
	        newthTheater.setDescription(createTheaterDto.getDescription());
	        newthTheater.setTotalscreens(createTheaterDto.getTotalscreens());
	        newthTheater.setStatus("CLOSED");
	        newthTheater.setMailid(createTheaterDto.getMailid());

	        Theater savedthTheater = theaterRepo.save(newthTheater);

	        ResponseStructure<Theater> responseStructure =
	                new ResponseStructure<Theater>();

	        responseStructure.setStatuscode(HttpStatus.CREATED.value());

	        responseStructure.setMessage("NEW THEATER CREATED SUCCESSFULLY");

	        responseStructure.setData(savedthTheater);

	        return new ResponseEntity<ResponseStructure<Theater>>(
	                responseStructure, HttpStatus.CREATED);
	    }
	    
//	    find theater

		public ResponseEntity<ResponseStructure<Theater>> getTheater(Long id) {
			Optional<Theater>theaterOptional = theaterRepo.findById(id);
			if(theaterOptional.isPresent()) {
				ResponseStructure<Theater> response = new ResponseStructure<>();
		        Theater theater = theaterOptional.get();

		        response.setStatuscode(HttpStatus.OK.value());
		        response.setMessage("Theater FOUND SUCCESSFULLY");
		        response.setData(theater);

		        return new ResponseEntity<>(response, HttpStatus.OK);

			}
			throw new TheaterNotExistException("theater not exist..");
			}

//		delete theater
		public ResponseEntity<ResponseStructure<Theater>> deleteTheater(Long id) {
			
			Optional<Theater> theaterOptional = theaterRepo.findById(id);
			if(theaterOptional.isPresent()) {
				Theater theater = theaterOptional.get();
				
				theaterRepo.deleteById(id);
				ResponseStructure<Theater> rs = new ResponseStructure<Theater>();
				rs.setStatuscode(HttpStatus.OK.value());
		        rs.setMessage("MOVIE DELETED SUCCESSFULLY");
		        rs.setData(null);

		        return new ResponseEntity<>(rs, HttpStatus.OK);
			}
			throw new TheaterNotExistException("theater not exist..");
		}

//		create shows..
		public ResponseEntity<ResponseStructure<Show>> createShow(long id, CreateShowdto t) {

		    // 1. Find theater by ID
		    Optional<Theater> optionaltheater = theaterRepo.findById(id);

		    if (!optionaltheater.isPresent()) {
		        throw new TheaterNotExistException("theater not exist exception..");
		    }

		    Theater theater = optionaltheater.get();

		    // 2. Check whether show already exists
		    boolean exists = showrepo.existsByDateAndTimeAndScreennumberAndTheater(
		            t.getDate(),
		            t.getTime(),
		            t.getScreenno(),
		            theater
		    );

		    if (exists) {
		        throw new ShowAlreadyExistException("Show already exists..");
		    }

		    // 3. Create new Show
		    Show show = new Show();
		    
		    show.setTitle(t.getTitle());
		    show.setDescription(t.getDescription());
		    show.setDate(t.getDate());
		    show.setTime(t.getTime());
		    show.setLanguage(t.getLanguage());
		    show.setDuration(t.getDuration());
		    show.setScreennumber(t.getScreenno());
		    show.setPrice(t.getPrice());
		    show.setStatus("ACTIVE");
		    
		    //to add list of seats
		    List<Seat> seats = generateSeats(t.getCapacity(), show);
		    show.setSeats(seats);

		    // 4. Find movie by ID
			    Optional<Movie> movieOptional = adminrepo.findById(t.getMovieid());

		    if (!movieOptional.isPresent()) {
		        throw new MovieNotExistException("Movie not found..");
		    }

		    Movie movie = movieOptional.get();

		    // 5. Set movie and theater
		    show.setMovie(movie);
		    show.setTheater(theater);

		    // 6. Add show to theater
		    theater.getOnplayingShows().add(show);

		    // 7. Save show
		    Show savedShow = showrepo.save(show);

		    // 8. Prepare response
		    ResponseStructure<Show> rs = new ResponseStructure<>();

		    rs.setStatuscode(HttpStatus.CREATED.value());
		    rs.setMessage("NEW SHOW CREATED SUCCESSFULLY");
		    rs.setData(savedShow);

		    return new ResponseEntity<>(rs, HttpStatus.CREATED);
		    
	     	}
		
//		generate seats function
		public List<Seat> generateSeats(int capacity,Show show){
			 if (capacity <= 0 ) {
			        throw new IllegalArgumentException(
			                "Capacity must be a positive");
			    }
			    List<Seat> seats = new ArrayList<>();
			    int catCapacity = capacity / 3;
			    int rows = catCapacity / 10;
			    String[] categories = {"SILVER", "GOLD", "DIAMOND"};
			    char row = 'A';
			    for (String category : categories) {
			        for (int i = 1; i <= rows; i++) {
			            for (int j = 1; j <= 10; j++) {
			                Seat seat = new Seat();
			                seat.setSeatno(row + String.valueOf(j));
			                seat.setCategory(category);
			                seat.setStatus("AVAILABLE");
			                seat.setShow(show);
			                seats.add(seat);
			            }
			            row++;
			        }
			    }
			    return seats;
		}
		
		
		
// Find All Shows

		public ResponseEntity<ResponseStructure<List<Show>>> findAllShows(Long theaterId) {

		    Theater theater = theaterRepo.findById(theaterId)
		            .orElseThrow(() ->
		                    new TheaterNotExistException("Theater not exist"));

		    List<Show> allshows = showrepo.findByTheater(theater);

		    ResponseStructure<List<Show>> rs = new ResponseStructure<>();

		    rs.setStatuscode(HttpStatus.OK.value());
		    rs.setMessage("All Shows Fetched Successfully");
		    rs.setData(allshows);

		    return new ResponseEntity<>(rs, HttpStatus.OK);
		}

		
// find Show by id
		public ResponseEntity<ResponseStructure<Show>> findShowsById(Long id) {
			Optional<Show> optShow = showrepo.findById(id);
			if(!optShow.isPresent()) {
				throw new ShowNotExistException("show not exists...");
			}
			Show show = optShow.get();
			ResponseStructure<Show> rs = new ResponseStructure<Show>();
			rs.setStatuscode(HttpStatus.FOUND.value());
			rs.setMessage("Show fetched succesfulyy...");
			rs.setData(show);
			return new ResponseEntity<ResponseStructure<Show>>(rs,HttpStatus.FOUND);
		}

//		update the show by id
		public ResponseEntity<ResponseStructure<Show>> updateShowById(long id, UpdateShowDto t) {
		 
			Optional<Show> optionalShow = showrepo.findById(id);
			if(!optionalShow.isPresent()) {
				throw new ShowNotExistException("show not exist exception");
			}
			
			Show updatedShow = optionalShow.get();
			updatedShow.setTime(t.getTime());
			updatedShow.setDate(t.getDate());
			updatedShow.setScreennumber(t.getScreenno());
			
			showrepo.save(updatedShow);
			ResponseStructure<Show> rs = new ResponseStructure<Show>();
			rs.setStatuscode(HttpStatus.OK.value());
			rs.setMessage("data updated successfully..");
			rs.setData(updatedShow);
			return new ResponseEntity<ResponseStructure<Show>>(rs,HttpStatus.OK);
	     	}

//		find movie by name
		public ResponseEntity<ResponseStructure<List<Movie>>> findMovieByName(String name) {
			
			List<Movie> movie =adminrepo.findByTitleContainsIgnoreCase(name);
			if(movie.isEmpty()) {
				throw new MovieNotExistException("movie not exist.");
			}
			ResponseStructure<List<Movie>> rs = new ResponseStructure<>();
			rs.setStatuscode(HttpStatus.OK.value());
			rs.setMessage("Movie fetched successfully..");
			rs.setData(movie);
			return new ResponseEntity<ResponseStructure<List<Movie>>>(rs,HttpStatus.OK);
			
	     	}

//find the list of shows		
		public ResponseEntity<ResponseStructure<List<Show>>> buyTickets(
		        String moviename, String language, LocalDate date) {

		    List<Show> shows = showrepo
		            .findByTitleContainingIgnoreCaseAndLanguageIgnoreCaseAndDate(
		                    moviename, language, date);

		    ResponseStructure<List<Show>> response = new ResponseStructure<>();
		    response.setStatuscode(HttpStatus.OK.value());
		    response.setMessage("AVAILABLE SHOWS");
		    response.setData(shows);

		    return new ResponseEntity<>(response, HttpStatus.OK);
		}

//		to find all available seats..
		public ResponseEntity<ResponseStructure<List<Seat>>> findAvailableSeats(long id, String string) {
			  if (!showrepo.existsById(id)) {
		            throw new ShowNotExistException("SHOW NOT FOUND");
		        }
			  
			  List<Seat> seats = seatRepo.findByShow_IdAndStatus(id, "AVAILABLE");
			  ResponseStructure<List<Seat>> rs = new ResponseStructure<List<Seat>>();
			  if(seats.isEmpty()) {
				  rs.setStatuscode(HttpStatus.FOUND.value());
				  rs.setMessage("No seats Available");
				  rs.setData(seats);
				  return new ResponseEntity<ResponseStructure<List<Seat>>>(
			                rs, HttpStatus.NOT_FOUND);
			  }
			  
			  rs.setStatuscode(HttpStatus.OK.value());
			    rs.setMessage("Available seats fetched successfully");
			    rs.setData(seats);

			    return new ResponseEntity<>(rs, HttpStatus.OK);
	     	}
		
		
	@Transactional
		public List<Seat> lockSeats(long showId, List<String> seatNumbers) {

			for (int i = 0; i < seatNumbers.size(); i++) {
			    seatNumbers.set(i, seatNumbers.get(i).toUpperCase());
			}
		    List<Seat> seats =
		            seatRepo.findByShow_IdAndSeatnoIn(showId, seatNumbers);

		    if (seats.size() != seatNumbers.size()) {
		        throw new SeatNotFoundException("SELECTED SEATS NOT FOUND");
		    }
		    for (Seat seat : seats) {

		    	if (!seat.getStatus().equalsIgnoreCase("AVAILABLE")) {
		    	    throw new SeatNotAvailableException(
		    	            seat.getSeatno() + " is not available");
		    	}
		    }
		    for (Seat seat : seats) {
		        seat.setStatus("LOCKED");
		    }
		    seatRepo.saveAll(seats);
		    return seats;
		}

//	update theater Account
	public ResponseEntity<ResponseStructure<Theater>> updateAccount(
	        long theaterId, UpdateTheaterDto theaterdto) {

	    Theater theater = theaterRepo.findById(theaterId)
	            .orElseThrow(() ->
	                    new TheaterNotExistException("Theater is not found"));

	    if (theaterdto.getName() != null)
	        theater.setName(theaterdto.getName());

	    if (theaterdto.getDescription() != null)
	        theater.setDescription(theaterdto.getDescription());

	    if (theaterdto.getCity() != null)
	        theater.setCity(theaterdto.getCity());

	    if (theaterdto.getContactNum() != null)
	        theater.setContactNum(theaterdto.getContactNum());

	    if (theaterdto.getMailid() != null)
	        theater.setMailid(theaterdto.getMailid());

	    if (theaterdto.getTotalscreens() != null)
	        theater.setTotalscreens(theaterdto.getTotalscreens());

	    if (theaterdto.getStatus() != null)
	        theater.setStatus(theaterdto.getStatus());

	    if (theaterdto.getAddress() != null)
	        theater.setAddress(theaterdto.getAddress());

	    theaterRepo.save(theater);

	    ResponseStructure<Theater> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("Theater Account Updated successfully");
	    rs.setData(theater);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}


// Delete Show by showid and theater id
	
	public ResponseEntity<ResponseStructure<Show>> deleteShow(long theaterId, long showId) {

	    // Check theater
	    Theater theater = theaterRepo.findById(theaterId)
	            .orElseThrow(() ->
	                    new TheaterNotExistException("Theater is not found"));

	    // Check show
	    Show show = showrepo.findById(showId)
	            .orElseThrow(() ->
	                    new ShowNotExistException("Show is not found"));

	    // checking show belongs to this theater..
	    if (show.getTheater() == null ||
	            show.getTheater().getId() != theaterId) {
	        throw new ShowNotExistException(
	                "Show does not belong to this theater");
	    }

	    // Remove show from theater's list
	    if (theater.getOnplayingShows() != null) {
	        theater.getOnplayingShows().removeIf(
	                s -> s.getId() == showId
	        );

	        theaterRepo.save(theater);
	    }

	    showrepo.delete(show);
	    
	    ResponseStructure<Show> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("Show deleted successfully");
	    rs.setData(show);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	find show by date and show id
	public ResponseStructure<List<Show>> findShowsByDate(long theaterid, LocalDate date) {

	    Theater theater = theaterRepo.findById(theaterid)
	            .orElseThrow(() -> new TheaterNotExistException("THEATER NOT FOUND"));

	    List<Show> shows = showrepo.findByTheater_IdAndDate(theaterid, date);

	    if (shows.isEmpty()) {
	        throw new ShowNotExistException("NO SHOWS FOUND ON THIS DATE");
	    }

	    ResponseStructure<List<Show>> response = new ResponseStructure<>();
	    response.setStatuscode(200);
	    response.setMessage("SHOWS FOUND SUCCESSFULLY");
	    response.setData(shows);

	    return response;
	}
//	search movie by theater id and name
	public ResponseStructure<List<Show>> findShowsByMovie(long theaterid, String title) {

	    theaterRepo.findById(theaterid)
	            .orElseThrow(() -> new TheaterNotExistException("THEATER NOT FOUND"));

	    List<Show> shows =
	            showrepo.findByTheater_IdAndTitleContainingIgnoreCase(theaterid, title);

	    if (shows.isEmpty()) {
	        throw new ShowNotExistException("NO SHOWS FOUND FOR THIS MOVIE");
	    }

	    ResponseStructure<List<Show>> response = new ResponseStructure<>();
	    response.setStatuscode(200);
	    response.setMessage("SHOWS FOUND SUCCESSFULLY");
	    response.setData(shows);

	    return response;
	}
	
	// find shows by screen

	public ResponseEntity<ResponseStructure<List<Show>>> findShowsByScreen(
	        long theaterid, int screenno) {

	    Theater theater = theaterRepo.findById(theaterid)
	            .orElseThrow(() ->
	                new TheaterNotExistException("THEATER NOT FOUND"));

	    List<Show> shows =
	            showrepo.findByTheater_IdAndScreennumber(theaterid, screenno);

	    if (shows.isEmpty()) {
	        throw new ShowNotExistException("NO SHOWS FOUND ON THIS SCREEN");
	    }

	    ResponseStructure<List<Show>> response = new ResponseStructure<>();
	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("SHOWS FOUND SUCCESSFULLY");
	    response.setData(shows);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
//	get show detailsss

	public ResponseEntity<ResponseStructure<Show>> getShowDetails(
	        long theaterid, long showid) {

	    Theater theater = theaterRepo.findById(theaterid)
	            .orElseThrow(() ->
	                new TheaterNotExistException("THEATER NOT FOUND"));

	    Show show = showrepo.findById(showid)
	            .orElseThrow(() ->
	                new ShowNotExistException("SHOW NOT FOUND"));

	    if (show.getTheater() == null ||
	            show.getTheater().getId() != theaterid) {
	        throw new ShowNotExistException(
	                "SHOW DOES NOT BELONG TO THIS THEATER");
	    }

	    ResponseStructure<Show> response = new ResponseStructure<>();
	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("SHOW DETAILS FETCHED SUCCESSFULLY");
	    response.setData(show);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}
//	cancel confirmed ticket seats 
	@Transactional
	public List<Seat> cancelBookedSeats(long showId, List<String> seatNumbers) {

	    List<Seat> seats =
	            seatRepo.findByShow_IdAndSeatnoIn(showId, seatNumbers);

	    if (seats.size() != seatNumbers.size()) {
	        throw new SeatNotFoundException("SELECTED SEATS NOT FOUND");
	    }

	    for (Seat seat : seats) {
	        seat.setStatus("AVAILABLE");
	    }

	    return seatRepo.saveAll(seats);
	   }
	
//	update show status
	public ResponseEntity<ResponseStructure<Show>> updateShowStatus(
	        long showId, String status) {

	    Show show = showrepo.findById(showId)
	            .orElseThrow(() ->
	                    new ShowNotExistException("SHOW NOT FOUND"));

	    if (status == null ||
	            (!status.equalsIgnoreCase("ACTIVE")
	            && !status.equalsIgnoreCase("INACTIVE"))) {

	        throw new IllegalArgumentException(
	                "INVALID STATUS. USE ACTIVE OR INACTIVE");
	    }

	    show.setStatus(status.toUpperCase());

	    showrepo.save(show);

	    ResponseStructure<Show> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SHOW STATUS UPDATED SUCCESSFULLY");
	    rs.setData(show);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	seat occupany startss
	public ResponseEntity<ResponseStructure<Map<String, Object>>> getShowOccupancy(long showId) {

	    Show show = showrepo.findById(showId)
	            .orElseThrow(() ->
	                    new ShowNotExistException("SHOW NOT FOUND"));

	    List<Seat> seats = show.getSeats();

	    int totalSeats = seats.size();
        
	    long bookedSeats = seats.stream()
	            .filter(seat -> "LOCKED".equalsIgnoreCase(seat.getStatus()))
	            .count();
	    
	    long availableSeat = totalSeats-bookedSeats;

	    double occupancy = totalSeats == 0
	            ? 0.0
	            : (bookedSeats * 100.0) / totalSeats;
	    
	    Map<String, Object> data = new HashMap<>();

	    data.put("totalSeats", totalSeats);
	    data.put("availableSeats", availableSeat);
	    data.put("bookedSeats", bookedSeats);
	    data.put("occupancyPercentage", occupancy);
	    
	    
	    ResponseStructure< Map<String, Object>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SHOW OCCUPANCY FETCHED SUCCESSFULLY");
	    rs.setData(data);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<List<Seat>>> getSeatLayout(long showId) {
		Show show = showrepo.findById(showId)
				.orElseThrow(()-> new ShowNotExistException("show not found"));
		
		List<Seat> seats = seatRepo.findByShow_Id(showId);

	    ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SEAT LAYOUT FETCHED SUCCESSFULLY");
	    rs.setData(seats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);

	}

//	get booked seats
	public ResponseEntity<ResponseStructure<List<Seat>>> getBookedSeats(long showId) {
		Show show = showrepo.findById(showId)
				.orElseThrow(()-> new ShowNotExistException("show not found"));
		
		List<Seat> seats = seatRepo.findByShow_IdAndStatusIgnoreCase(showId,"LOCKED");
		ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SEAT LAYOUT FETCHED SUCCESSFULLY");
	    rs.setData(seats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	get locked seats from reddis

	public ResponseEntity<ResponseStructure<List<String>>> getLockedSeats(long showId) {

	    Set<String> keys = redisTemplate.keys("lockseat:" + showId + ":*");

	    List<String> lockedSeats = new ArrayList<>();

	    if (keys != null) {
	        for (String key : keys) {
	            String[] parts = key.split(":");

	            if (parts.length == 3) {
	                lockedSeats.add(parts[2]);
	            }
	        }
	    }

	    ResponseStructure<List<String>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("LOCKED SEATS FETCHED SUCCESSFULLY");
	    rs.setData(lockedSeats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}

//	get seats with status
	public ResponseEntity<ResponseStructure<List<Seat>>> getSeatsWithStatus(long showId) {
		
		Show show = showrepo.findById(showId)
				.orElseThrow(()-> new ShowNotExistException("SHOW NOT FOUND"));
		
		List<Seat> seat = seatRepo.findByShow_Id(showId);
		ResponseStructure<List<Seat>> rs = new ResponseStructure<List<Seat>>();
		
		rs.setStatuscode(HttpStatus.OK.value());
		rs.setMessage("SEATS FETCHED SUCCESSFULLY");
		rs.setData(seat);
        return new ResponseEntity<>(rs,HttpStatus.OK);
	}

//	upcoming shows
	public ResponseEntity<ResponseStructure<List<Show>>> getUpcomingShows(LocalDate now) {

	    List<Show> shows = showrepo.findByDateGreaterThanEqual(now);

	    ResponseStructure<List<Show>> response = new ResponseStructure<>();
	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("Upcoming and present shows fetched successfully");
	    response.setData(shows);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
//	
	
	public ResponseEntity<ResponseStructure<List<MovieShowtimeDto>>>
	getMovieShowtimes(long movieId) {

	    // Check whether movie exists
	    Movie movie = adminrepo.findById(movieId)
	            .orElseThrow(() ->
	                    new MovieNotExistException("MOVIE NOT FOUND"));

	    LocalDate today = LocalDate.now();
	    LocalTime currentTime = LocalTime.now();

	    // Fetch all active present and upcoming shows
	    List<Show> shows =
	            showrepo.findActiveUpcomingShowsByMovie(
	                    movieId, today, currentTime);

	    List<MovieShowtimeDto> result = new ArrayList<>();

	    for (Show show : shows) {

	        Theater theater = show.getTheater();

	        MovieShowtimeDto dto = new MovieShowtimeDto();

	        dto.setShowId(show.getId());
	        dto.setMovieId(movie.getId());
	        dto.setMovieTitle(movie.getTitle());

	        dto.setDate(show.getDate());
	        dto.setTime(show.getTime());

	        dto.setTheaterId(theater.getId());
	        dto.setTheaterName(theater.getName());
	        dto.setCity(theater.getCity());

	        dto.setAddress(
	                theater.getAddress() != null
	                        ? theater.getAddress().getAddress()
	                        : null
	        );

	        dto.setScreenNo(show.getScreennumber());
	        dto.setLanguage(show.getLanguage());
	        dto.setPrice(show.getPrice());

	        // Count seats available in database
	        long availableSeats =
	                seatRepo.countByShow_IdAndStatusIgnoreCase(
	                        show.getId(), "AVAILABLE");

	        // Redis locks are temporary and aren't reflected in DB status
	        Set<String> lockedKeys =
	                redisTemplate.keys("lockseat:" + show.getId() + ":*");

	        long redisLockedSeats =
	                lockedKeys == null ? 0 : lockedKeys.size();

	        dto.setAvailableSeats(
	                Math.max(0, availableSeats - redisLockedSeats)
	        );

	        result.add(dto);
	    }

	    ResponseStructure<List<MovieShowtimeDto>> response =
	            new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage(
	            result.isEmpty()
	                    ? "NO UPCOMING SHOWS AVAILABLE"
	                    : "MOVIE SHOWTIMES FETCHED SUCCESSFULLY"
	    );
	    response.setData(result);

	    return ResponseEntity.ok(response);
	}
	
}


