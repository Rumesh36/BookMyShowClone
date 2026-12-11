package com.alpha.customerService.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import com.alpha.customerService.dto.BookSeatDto;
import com.alpha.customerService.dto.ConfirmTicketDto;
import com.alpha.customerService.dto.CreateCustomerDto;
import com.alpha.customerService.dto.MovieDto;
import com.alpha.customerService.dto.ResponseStructure;
import com.alpha.customerService.dto.SeatDto;
import com.alpha.customerService.dto.ShowDto;
import com.alpha.customerService.entity.Customer;
import com.alpha.customerService.entity.Ticket;
import com.alpha.customerService.exception.CustomerAlreadyExistException;
import com.alpha.customerService.exception.CustomerNotExistException;
import com.alpha.customerService.exception.MovieNotExistException;
import com.alpha.customerService.exception.NoLockedSeatsFoundException;
import com.alpha.customerService.exception.PaymentFailedException;
import com.alpha.customerService.exception.SeatNotAvailableException;
import com.alpha.customerService.exception.SeatNotFoundException;
import com.alpha.customerService.exception.TicketNotFoundException;
import com.alpha.customerService.repository.CustomerRepository;
import com.alpha.customerService.repository.TicketRepository;

import tools.jackson.databind.ObjectMapper;
@Service
public class Customerservice {

    @Autowired
    private CustomerRepository customerRepo;
    
    @Autowired
    private TicketRepository ticketRepo;
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
//    
    @Value("${theater.service.url}")
    private String theaterServiceUrl;

//    create
    public ResponseEntity<ResponseStructure<Customer>> createCustomerAccount(
            CreateCustomerDto createCustomerDto) {

        Optional<Customer> customerOptional =
                customerRepo.findByPhone(createCustomerDto.getPhone());

        if (customerOptional.isPresent()) {
            throw new CustomerAlreadyExistException("Customer already exists with this phone number");
        }

        Customer newCustomer = new Customer();

        newCustomer.setName(createCustomerDto.getName());
        newCustomer.setPhone(createCustomerDto.getPhone());
        newCustomer.setMail(createCustomerDto.getMail());
        newCustomer.setAge(createCustomerDto.getAge());
        newCustomer.setGender(createCustomerDto.getGender());

        Customer savedCustomer = customerRepo.save(newCustomer);

        ResponseStructure<Customer> responseStructure =
                new ResponseStructure<>();

        responseStructure.setStatuscode(HttpStatus.CREATED.value());
        responseStructure.setMessage("NEW CUSTOMER CREATED SUCCESSFULLY");
        responseStructure.setData(savedCustomer);

        return new ResponseEntity<>(
                responseStructure, HttpStatus.CREATED);
    }

//    find by id 
	public ResponseEntity<ResponseStructure<Customer>> findCustomer(Long id) {
	    
		Optional<Customer> customerOptional = customerRepo.findById(id);
		
		if(customerOptional.isPresent()) {
             
	        ResponseStructure<Customer> response = new ResponseStructure<>();
	        Customer customer = customerOptional.get();

	        response.setStatuscode(HttpStatus.OK.value());
	        response.setMessage("CUSTOMER FOUND SUCCESSFULLY");
	        response.setData(customer);

	        return new ResponseEntity<>(response, HttpStatus.OK);

		}
		throw new CustomerNotExistException("customer not exist..");
	}

	public ResponseEntity<ResponseStructure<Customer>> deleteCustomer(Long id) {
	    Optional<Customer> custOptional = customerRepo.findById(id);
	    
		if(custOptional.isPresent()) {
			Customer customer = custOptional.get();
			customerRepo.deleteById(id);
			
			ResponseStructure<Customer> rs = new ResponseStructure<Customer>();
			rs.setStatuscode(HttpStatus.OK.value());
			rs.setMessage("Customer deleted successfully");
			rs.setData(null);
			return new ResponseEntity<ResponseStructure<Customer>>(rs,HttpStatus.OK);
		}
		throw new CustomerNotExistException("customer not exist..");
	    
	}

	@Autowired    
	private RestTemplate restTemplate;
	
	
//	list of movies from theater service
	public ResponseEntity<ResponseStructure<List<MovieDto>>> findMovieByName(String name) {

	    String url =  theaterServiceUrl+"/findmovie?name=" + name;

	    try {
	        ResponseEntity<ResponseStructure<List<MovieDto>>> response =
	                restTemplate.exchange(
	                        url,
	                        HttpMethod.GET,
	                        null,
	                        new ParameterizedTypeReference<ResponseStructure<List<MovieDto>>>() {}
	                );

	        return response;

	    } catch (HttpClientErrorException.NotFound e) {
	        throw new MovieNotExistException("Movie not found");
	    }
	}
	
//	list of seats from theater sevice.
	
	public ResponseEntity<ResponseStructure<List<SeatDto>>> findAvailableSeats(
	        long id) {

	    String url =  theaterServiceUrl+"/shows/seats/available?id="+ id;
         
	    
	    ResponseEntity<ResponseStructure<List<SeatDto>>> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.GET,
	                    null,
	                    new ParameterizedTypeReference<ResponseStructure<List<SeatDto>>>() {}
	            );
	    
	    List<SeatDto> seats = response.getBody().getData();

	    List<SeatDto> availableSeats = new ArrayList<>();

	    for (SeatDto seat : seats) {

	        String key = getSeatKey(id, seat.getSeatno());

	        // Checking  seat is locked in Redis
	        String value = redisTemplate.opsForValue().get(key);

	        if (value == null) {
	            availableSeats.add(seat);
	        }
	    }

	    // 4. Return filtered seats
	    return ResponseEntity.ok(
	            new ResponseStructure<>(
	                    HttpStatus.OK.value(),
	                    "AVAILABLE SEATS FETCHED SUCCESSFULLY",
	                    availableSeats
	            )
	    );
	}
	
	
//	book seat 
	public ConfirmTicketDto bookSeats(long customerId, long showId, List<String> seats) {

	    //  Find customer
	    Customer customer = customerRepo.findById(customerId)
	            .orElseThrow(() ->
	                new CustomerNotExistException("CUSTOMER NOT FOUND"));

	    try {

	        // Get show details
	        String showUrl =
	        		 theaterServiceUrl+"/theater/findShow?id=" + showId;

	        ResponseEntity<ResponseStructure<ShowDto>> showResponse =
	                restTemplate.exchange(
	                        showUrl,
	                        HttpMethod.GET,
	                        null,
	                        new ParameterizedTypeReference<ResponseStructure<ShowDto>>() {}
	                );

	        ShowDto show = showResponse.getBody().getData();

	        // Get available seats from Theater Service
	        String seatUrl =
	        		 theaterServiceUrl+"/shows/seats/available?id=" + showId;
	        

	        ResponseEntity<ResponseStructure<List<SeatDto>>> seatResponse =
	                restTemplate.exchange(
	                        seatUrl,
	                        HttpMethod.GET,
	                        null,
	                        new ParameterizedTypeReference<ResponseStructure<List<SeatDto>>>() {}
	                );

	        List<SeatDto> availableSeats = seatResponse.getBody().getData();

	        //  Validate selected seats
	        for (String selectedSeat : seats) {

	            boolean found = false;

	            for (SeatDto seat : availableSeats) {

	                if (seat.getSeatno().equalsIgnoreCase(selectedSeat)) {
	                    found = true;
	                    break;
	                }
	            }

	            if (!found) {
	                throw new SeatNotAvailableException(
	                        selectedSeat + " SEAT DOES NOT EXIST OR IS NOT AVAILABLE");
	            }
	        }

	        //  Freeze seats in Redis
	        String value = "customer:" + customerId;

	        List<String> lockedKeys = new ArrayList<>();

	        try {

	            for (String seat : seats) {

	                String key = getSeatKey(showId, seat);

	                Boolean result = redisTemplate.opsForValue()
	                        .setIfAbsent(key, value, Duration.ofSeconds(30));

	                if (!Boolean.TRUE.equals(result)) {

	                    throw new SeatNotAvailableException(
	                            seat + " IS ALREADY RESERVED");
	                }

	                lockedKeys.add(key);
	            }

	            // Create ConfirmTicketDto
	            ConfirmTicketDto dto = new ConfirmTicketDto();

	            dto.setMoviename(show.getTitle());
	            dto.setDate(show.getDate());
	            dto.setTime(show.getTime());
	            dto.setLanguage(show.getLanguage());
	            dto.setNoOfSeats(seats.size());
	            dto.setSeatno(String.join(",", seats));
	            dto.setShowId(showId);

	            dto.setTicketPrice(show.getPrice());
	            dto.setConvenienceFees(0.0);
	            dto.setTheatreName("Not Available");
	            dto.setScreenNo(show.getScreennumber());

	            double totalPrice =
	                    (show.getPrice() * seats.size()) + dto.getConvenienceFees();

	            dto.setTotalPrice(totalPrice);
	            dto.setCustomer(customer.getName());
	            dto.setCustomerNo(customer.getPhone());

	            //  Store confirmation details in Redis
	            String confirmKey = "confirmticket:" + customerId;

	            String json = objectMapper.writeValueAsString(dto);

	            redisTemplate.opsForValue().set(
	                    confirmKey,
	                    json,
	                    Duration.ofSeconds(120)
	            );

	            return dto;

	        } catch (SeatNotAvailableException e) {

	            // Release locks created by this booking attempt
	            for (String key : lockedKeys) {

	                String existingValue =
	                        redisTemplate.opsForValue().get(key);

	                if (value.equals(existingValue)) {
	                    redisTemplate.delete(key);
	                }
	            }

	            throw e;

	        } catch (Exception e) {

	            // Release locks if confirmation creation fails
	            for (String key : lockedKeys) {

	                String existingValue =
	                        redisTemplate.opsForValue().get(key);

	                if (value.equals(existingValue)) {
	                    redisTemplate.delete(key);
	                }
	            }

	            throw new RuntimeException(
	                    "TICKET CONFIRMATION FAILED: " + e.getMessage());
	        }

	    } catch (SeatNotAvailableException e) {
	        throw e;
	    }
	}
	
//	helper method to get seatss
	private String getSeatKey(long showId, String seatNo) {
		
	    return "lockseat:" + showId + ":" + seatNo.toUpperCase();
	}
	
	
//	confirm ticket and pay
	public Ticket confirmTicketAndPay(long custId) {

	    String confirmKey = "confirmticket:" + custId;

	    String json = redisTemplate.opsForValue().get(confirmKey);

	    if (json == null) {
	        throw new TicketNotFoundException("TICKET CONFIRMATION EXPIRED OR NOT FOUND");
	    }

	    try {

	        ConfirmTicketDto dto =
	                objectMapper.readValue(json, ConfirmTicketDto.class);

	        String[] seats = dto.getSeatno().split(",");

	        String lockValue = "customer:" + custId;

	        //Check Redis seat locks
	        for (String seat : seats) {

	            String key = getSeatKey(dto.getShowId(), seat.trim());

	            String value = redisTemplate.opsForValue().get(key);

	            if (!lockValue.equals(value)) {
	                throw new SeatNotAvailableException(
	                        seat + " RESERVATION EXPIRED");
	            }
	        }

	     
	        boolean payment = true;

	        if (payment) {

	            Ticket ticket = new Ticket(
	                    dto.getCustomer(),
	                    dto.getSeatno(),
	                    dto.getTime(),
	                    dto.getMoviename(),
	                    dto.getScreenNo(),
	                    dto.getTotalPrice(),
	                    dto.getDate(),
	                    dto.getLanguage(),
	                    dto.getShowId(),	                  
	                    LocalDate.now(),
	                    custId, true
	                   
	            );

	            Ticket savedTicket = ticketRepo.save(ticket);

	            try {

	                // Send selected seats to Theater Service
	                List<String> seatNumbers = new ArrayList<>();

	                for (String seat : seats) {
	                    seatNumbers.add(seat.trim().toUpperCase());
	                }

	                String seatUrl =
	                		 theaterServiceUrl+"/shows/seats/lock?showId="
	                                + dto.getShowId();

	                HttpEntity<List<String>> request =
	                        new HttpEntity<>(seatNumbers);

	                restTemplate.exchange(
	                        seatUrl,
	                        HttpMethod.POST,
	                        request,
	                        String.class
	                );

	            } catch (Exception e) {

	                ticketRepo.delete(savedTicket);

	                throw e;
	            }

	            // Delete temporary Redis locks
	            for (String seat : seats) {

	                String key = getSeatKey(dto.getShowId(), seat.trim());

	                String value = redisTemplate.opsForValue().get(key);

	                if (lockValue.equals(value)) {
	                    redisTemplate.delete(key);
	                }
	            }
	            redisTemplate.delete(confirmKey);

	            return savedTicket;
	        }

	        throw new PaymentFailedException("PAYMENT FAILED");

	    } catch (SeatNotAvailableException e) {

	        throw e;

	    } catch (Exception e) {

	        throw new PaymentFailedException(
	                "PAYMENT PROCESSING FAILED: " + e.getMessage());
	    }
	}
	
//	cancel
	public ResponseEntity<ResponseStructure<List<SeatDto>>> cancelSeatSelection(long custId) {

	    String customer = "customer:" + custId;

	    // Get all locked seat keys from Redis
	    Set<String> keys = redisTemplate.keys("lockseat:*");

	    Long showId = null;

	    // Find seats locked by this customer
	    if (keys != null) {

	        for (String key : keys) {

	            String value = redisTemplate.opsForValue().get(key);

	            if (customer.equals(value)) {
	               
	                String[] parts = key.split(":");

	                showId = Long.parseLong(parts[1]);

	                // Remove seat lock
	                redisTemplate.delete(key);
	            }
	        }
	    }

	   
	    redisTemplate.delete("confirmticket:" + custId);

	    //Check whether any locked seats were found
	    if (showId == null) {
	        throw new NoLockedSeatsFoundException("NO LOCKED SEATS FOUND");
	    }

	    //Return updated available seats
	    return findAvailableSeats(showId);
	}

//	get ticket purchase
	public ResponseEntity<ResponseStructure<List<Ticket>>> getTicketPurchaseHistory(long custId) {

	    List<Ticket> tickets = ticketRepo.findByCustomerId(custId);

	    if (tickets.isEmpty()) {
	        throw new TicketNotFoundException("NO TICKET HISTORY FOUND");
	    }
	    ResponseStructure<List<Ticket>> rs = new ResponseStructure<List<Ticket>>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("History fetched successfulyy");
        rs.setData(tickets);
	    return new ResponseEntity<ResponseStructure<List<Ticket>>>(rs,HttpStatus.OK);
	}

//	find ticket
	public ResponseEntity<ResponseStructure<Ticket>> getTicket(int ticketId) {
		
		Ticket ticket = ticketRepo.findById(ticketId)
				    .orElseThrow(()-> new TicketNotFoundException("ticket not found exception"));
		
		ResponseStructure<Ticket> rs = new ResponseStructure<Ticket>();
		 rs.setStatuscode(HttpStatus.OK.value());
		 rs.setMessage("Ticket fetched successfulyy");
	     rs.setData(ticket);
		 return new ResponseEntity<ResponseStructure<Ticket>>(rs,HttpStatus.OK);
	}
	
//	upcoming moviess
	public ResponseStructure<List<Ticket>> getUpcomingTickets(long customerId) {

	    List<Ticket> tickets = ticketRepo.findByCustomerIdAndDateGreaterThanEqual(
	            customerId, LocalDate.now());

	    if (tickets.isEmpty()) {
	        throw new TicketNotFoundException("NO UPCOMING TICKETS FOUND");
	    }

	    ResponseStructure<List<Ticket>> structure = new ResponseStructure<>();
	    structure.setStatuscode(HttpStatus.OK.value());
	    structure.setMessage("UPCOMING TICKETS FOUND");
	    structure.setData(tickets);

	    return structure;
	}

//	ticket purchase status
	public ResponseEntity<ResponseStructure<Ticket>> getTicketStatus(int ticketId) {
		
		Ticket ticket = ticketRepo.findById(ticketId)
				.orElseThrow(()-> new TicketNotFoundException("Ticket not found"));
		
		ResponseStructure<Ticket> rs = new ResponseStructure<>();
		rs.setStatuscode(HttpStatus.OK.value());
		rs.setMessage("Ticket Status : ");
		rs.setData(ticket);
		
		return new ResponseEntity<>(rs,HttpStatus.OK);
	}
	
//	cancel confirm ticket 

	public ResponseEntity<ResponseStructure<Ticket>> cancelTicket(int ticketId) {

	    Ticket ticket = ticketRepo.findById(ticketId)
	            .orElseThrow(() ->
	                    new TicketNotFoundException("TICKET NOT FOUND"));

	    // Check payment status
	    if (!ticket.isPaymentStatus()) {
	        throw new TicketNotFoundException("TICKET IS NOT CONFIRMED");
	    }

	    // Check whether already cancelled
	    if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        throw new TicketNotFoundException("TICKET ALREADY CANCELLED");
	    }

	    // Get booked seat numbers
	    String[] seats = ticket.getSeatno().split(",");

	    List<String> seatNumbers = new ArrayList<>();

	    for (String seat : seats) {
	        seatNumbers.add(seat.trim().toUpperCase());
	    }

	    // Send request to Theater Service to release seats
	    String url =  theaterServiceUrl+"/shows/seats/cancel?showId="
	            + ticket.getShowId();

	    HttpEntity<List<String>> request = new HttpEntity<>(seatNumbers);

	    restTemplate.exchange(
	            url,
	            HttpMethod.PUT,
	            request,
	            new ParameterizedTypeReference<List<SeatDto>>() {}
	    );

	    //  cancellation status
	    ticket.setCancellationStatus("CANCELLED");

	    Ticket updatedTicket = ticketRepo.save(ticket);

	    ResponseStructure<Ticket> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("TICKET CANCELLED SUCCESSFULLY");
	    response.setData(updatedTicket);

	    return ResponseEntity.ok(response);
	}
	
//	get cancellation detailsss
	public ResponseEntity<ResponseStructure<Ticket>> getCancellationDetails(int ticketId) {

	    Ticket ticket = ticketRepo.findById(ticketId)
	            .orElseThrow(() ->
	                    new TicketNotFoundException("TICKET NOT FOUND"));

	    if (!ticket.isPaymentStatus()) {
	        throw new TicketNotFoundException("TICKET IS NOT CONFIRMED");
	    }

	    if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        throw new TicketNotFoundException("TICKET ALREADY CANCELLED");
	    }

	    ResponseStructure<Ticket> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("TICKET IS ELIGIBLE FOR CANCELLATION");
	    response.setData(ticket);

	    return ResponseEntity.ok(response);
	}
	
	
//	refund status
	public ResponseEntity<ResponseStructure<String>> getRefundStatus(int ticketId) {

	    Ticket ticket = ticketRepo.findById(ticketId)
	            .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

	    String refundStatus;

	    if (!ticket.isPaymentStatus()) {
	        refundStatus = "NO_REFUND";
	    }
	    else if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        refundStatus = "ELIGIBLE FOR REFUND : REFUND_NOT_INITIATED";
	    }
	    else {
	        refundStatus = "NOT_APPLICABLE";
	    }

	    ResponseStructure<String> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("REFUND STATUS FETCHED SUCCESSFULLY");
	    rs.setData(refundStatus);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
}
