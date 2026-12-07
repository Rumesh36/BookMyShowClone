package com.alpha.theaterService.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.theaterService.entity.Show;
import com.alpha.theaterService.entity.Theater;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long>{
	 boolean existsByDateAndTimeAndScreennumberAndTheater(
	            LocalDate date,
	            LocalTime time,
	            int screennumber,
	            Theater theater
	    );

	 List<Show> findByTheater(Theater theater);

	 List<Show> findByDateGreaterThanEqualAndStatusIgnoreCaseOrderByDateAscTimeAsc(LocalDate date, String status);

	 List<Show> findByTitleContainingIgnoreCaseAndLanguageIgnoreCaseAndDate(
			 String moviename,
			 String language,
			LocalDate date);
	 
	 List<Show> findByTheater_IdAndDate(long theaterId, LocalDate date);
	 
	 List<Show> findByTheater_IdAndTitleContainingIgnoreCase(
	            long theaterId, String title);
	 
	 List<Show> findByTheater_IdAndScreennumber(
		        long theaterid, int screennumber);

	 List<Show> findByDateGreaterThanEqual(LocalDate now);
	 
	 
//	 ****
	 @Query("""
			    SELECT s FROM Show s
			    WHERE s.movie.id = :movieId
			      AND UPPER(s.status) = 'ACTIVE'
			      AND (
			          s.date > :today
			          OR (s.date = :today AND s.time >= :currentTime)
			      )
			    ORDER BY s.date ASC, s.time ASC
			    """)
			List<Show> findActiveUpcomingShowsByMovie(
			        @Param("movieId") long movieId,
			        @Param("today") LocalDate today,
			        @Param("currentTime") LocalTime currentTime
			);
}
