package com.alpha.customerService.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.alpha.customerService.dto.BookSeatDto;
import com.alpha.customerService.dto.ConfirmTicketDto;
import com.alpha.customerService.dto.CreateCustomerDto;
import com.alpha.customerService.dto.MovieDto;
import com.alpha.customerService.dto.ResponseStructure;
import com.alpha.customerService.dto.SeatDto;
import com.alpha.customerService.entity.Customer;
import com.alpha.customerService.entity.Ticket;
import com.alpha.customerService.service.Customerservice;

import jakarta.validation.Valid;


@RestController
public class CustomerController {

	@Autowired
	private Customerservice cs;
	
	@PostMapping("/customer/createaccount")
	public ResponseEntity<ResponseStructure<Customer>> createCustomer(@RequestBody
		@Valid CreateCustomerDto t ) {
		
		return cs.createCustomerAccount(t);
	}
	
	@GetMapping("/customer/find")
	public ResponseEntity<ResponseStructure<Customer>> findCustomer(@RequestParam Long id){
		
		return cs.findCustomer(id);
	}
	
	@DeleteMapping("/customer/delete")
	public ResponseEntity<ResponseStructure<Customer>> deleteCustomer(@RequestParam Long id){
		return cs.deleteCustomer(id);
	}
	
//	find movie by name 
	 @GetMapping("/customer/findmovie")
	    public  ResponseEntity<ResponseStructure<List<MovieDto>>> findMovieByName(@RequestParam String name){
		 
	    	return cs.findMovieByName(name);
	    }
	
//	 available seats / select seats
	 @GetMapping("/customer/shows/seats/available")
	    public ResponseEntity<ResponseStructure<List<SeatDto>>> getAvailableSeats(@RequestParam long id) {
	        return cs. findAvailableSeats(id);
	    }
	 
//	 book seats / freezee
	 @PostMapping("/customer/bookseat")
	    public ResponseEntity<ConfirmTicketDto> bookSeats(@RequestBody @Valid BookSeatDto dto) {

		 ConfirmTicketDto result = cs.bookSeats(
	                dto.getCustomerid(),
	                dto.getShowid(),
	                dto.getSeat()
	        );

	        return ResponseEntity.ok(result);
	    }
	  
//	 book ticket and pay
	    @PutMapping("/customer/confirmticket/pay")
	    public ResponseEntity<Ticket> bookTicketPayment(
	            @RequestParam long custid) {

	        Ticket ticket = cs. confirmTicketAndPay(custid);

	        return ResponseEntity.ok(ticket);
	    }
	    
//	    cancel
	    @DeleteMapping("/customer/cancelSeatSelection")
	    public ResponseEntity<ResponseStructure<List<SeatDto>>> cancelSeatSelection(
	            @RequestParam long custId) {
	    	
	               return cs.cancelSeatSelection(custId);
	    }
	    
	    
//	    ticket purchase history
	    @GetMapping("/customer/ticketpurchase/history")
	    public ResponseEntity<ResponseStructure<List<Ticket>>> ticketPurchaseHistory(@RequestParam Long custId){
	    	return cs.getTicketPurchaseHistory(custId);
	    }
	    
//	get ticket by ticket id    
	    @GetMapping("/customer/ticketpurchase/find")
	    public ResponseEntity<ResponseStructure<Ticket>>getTicket(@RequestParam int ticketId){
	    	return cs.getTicket(ticketId);
	    }
	    
	    
//	 find Upcoming movies ticket
	    @GetMapping("/customer/ticketpurchase/upcoming")
	    public ResponseEntity<ResponseStructure<List<Ticket>>> getUpcomingTickets(
	            @RequestParam long customerId) {

	        ResponseStructure<List<Ticket>> tickets = cs.getUpcomingTickets(customerId);

	        return ResponseEntity.ok(tickets);
	    }
	    
//	  ticket status
	    @GetMapping("/customer/ticketpurchase/status")
	    public ResponseEntity<ResponseStructure<Ticket>> getTicketStatus(@RequestParam int ticketId){
	    	
	    	return cs.getTicketStatus(ticketId);
	    }
	    
//	    cancel confirmed ticket 
	    @DeleteMapping("/customer/ticket/cancel")
	    public ResponseEntity<ResponseStructure<Ticket>> cancelTicket(
	            @RequestParam int ticketId) {

	        return cs.cancelTicket(ticketId);
	    }

//	    cancellation detailss
	    @GetMapping("/customer/ticket/cancellation/details")
	    public ResponseEntity<ResponseStructure<Ticket>> getCancellationDetails(
	            @RequestParam int ticketId) {

	        return cs.getCancellationDetails(ticketId);
	    }
	    
//	    refund 
	    @GetMapping("/customer/ticket/refund/status")
	    public ResponseEntity<ResponseStructure<String>> getRefundStatus(
	            @RequestParam int ticketId) {

	        return cs.getRefundStatus(ticketId);
	    }
}
