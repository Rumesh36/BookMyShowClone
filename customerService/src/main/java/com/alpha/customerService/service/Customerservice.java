package com.alpha.customerService.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import com.alpha.customerService.dto.BookSeatDto;
import com.alpha.customerService.dto.CreateCustomerDto;
import com.alpha.customerService.dto.MovieDto;
import com.alpha.customerService.dto.ResponseStructure;
import com.alpha.customerService.dto.SeatDto;
import com.alpha.customerService.dto.ShowDto;
import com.alpha.customerService.entity.Customer;
import com.alpha.customerService.entity.Ticket;
import com.alpha.customerService.exception.CustomerAlreadyExistException;
import com.alpha.customerService.exception.CustomerNotExistException;
import com.alpha.customerService.exception.SeatNotAvailableException;
import com.alpha.customerService.exception.SeatNotFoundException;
import com.alpha.customerService.exception.TicketNotFoundException;
import com.alpha.customerService.repository.CustomerRepository;
import com.alpha.customerService.repository.TicketRepository;

@Service
public class Customerservice {

    @Autowired
    private CustomerRepository customerRepo;
    
    @Autowired
    private TicketRepository ticketRepo;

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
			rs.setData(customer);
			return new ResponseEntity<ResponseStructure<Customer>>(rs,HttpStatus.OK);
		}
		throw new CustomerNotExistException("customer not exist..");
	    
	}

	@Autowired    
	private RestTemplate restTemplate;
	
	
//	list of movies from theater service
	public  ResponseEntity<ResponseStructure<List<MovieDto>>>findMovieByName(String name) {
		String url="http://localhost:8080/findmovie?name="+name;

	    ResponseEntity<ResponseStructure<List<MovieDto>>> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.GET,
	                    null,
	                    new ParameterizedTypeReference<ResponseStructure<List<MovieDto>>>() {}
	            );

	    return response;
	}
	
//	list of seats from theater sevice.

	public ResponseEntity<ResponseStructure<List<SeatDto>>> findAvailableSeats(long id, String status) {

	    String url = "http://localhost:8080/shows/seats/available?id=" + id;

	    ResponseEntity<ResponseStructure<List<SeatDto>>> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.GET,
	                    null,
	                    new ParameterizedTypeReference<ResponseStructure<List<SeatDto>>>() {}
	            );

	    return response;
	}
	
//	book seat
	public Ticket bookSeats(long customerId, long showId, List<String> seats) {

	    // 1. Find customer
	    Customer customer = customerRepo.findById(customerId)
	            .orElseThrow(() ->
	                new CustomerNotExistException("CUSTOMER NOT FOUND"));

	    try {

	        // 2. Get show details
	        String showUrl = "http://localhost:8080/theater/findShow?id=" + showId;

	        ResponseEntity<ResponseStructure<ShowDto>> showResponse =
	                restTemplate.exchange(
	                        showUrl,
	                        HttpMethod.GET,
	                        null,
	                        new ParameterizedTypeReference<ResponseStructure<ShowDto>>() {}
	                );

	        ShowDto show = showResponse.getBody().getData();

	        // 3. Lock selected seats
	        String seatUrl = "http://localhost:8080/shows/seats/lock?showId=" + showId;

	        ResponseEntity<List<SeatDto>> seatResponse =
	                restTemplate.exchange(
	                        seatUrl,
	                        HttpMethod.POST,
	                        new HttpEntity<>(seats),
	                        new ParameterizedTypeReference<List<SeatDto>>() {}
	                );

	        List<SeatDto> lockedSeats = seatResponse.getBody();

	        Ticket ticket = new Ticket(
	                customer.getName(),
	                String.join(",", seats),
	                show.getTime(),
	                show.getTitle(),
	                show.getScreenno(),
	                show.getPrice() * seats.size(),
	                show.getDate(),
	                show.getLanguage(),
	                LocalDate.now(),
	                false
	        );

	        // 5. Save ticket
	        return ticketRepo.save(ticket);

	    } catch (HttpClientErrorException.Conflict e) {

	        throw new SeatNotAvailableException(
	                "SELECTED SEAT IS NOT AVAILABLE");

	    } catch (HttpClientErrorException.NotFound e) {

	        throw new SeatNotFoundException(
	                "SELECTED SEATS NOT FOUND");
	    }
	}
		public Ticket bookTicketPayment(long ticketId) {

		    Ticket ticket = ticketRepo.findById((int) ticketId)
		            .orElseThrow(() ->
		                new TicketNotFoundException("TICKET NOT FOUND"));

		    // Simulated payment
		    boolean paymentSuccess = true;

		    if (paymentSuccess) {
		        ticket.setPaymentStatus(paymentSuccess);
		    }

		    return ticketRepo.save(ticket);
		}
	}
