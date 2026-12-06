package com.alpha.customerService.exception;

import java.util.HashMap;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import com.alpha.customerService.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(CustomerAlreadyExistException.class)
	public ResponseEntity<ResponseStructure<String>>handleCustomerAlreadyExist(CustomerAlreadyExistException ex){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.CONFLICT.value());
		rs.setMessage(ex.getMessage());
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler( CustomerNotExistException .class)
	public ResponseEntity<ResponseStructure<String>>handleCustomerNotExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("Customer is Not Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(ShowNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleShowNotFound(
            ShowNotFoundException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage(ex.getMessage());
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(SeatNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleSeatNotFound(
            SeatNotFoundException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage(ex.getMessage());
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(SeatNotAvailableException.class)
    public ResponseEntity<ResponseStructure<String>> handleSeatNotAvailable(
            SeatNotAvailableException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();
        
        response.setStatuscode(HttpStatus.CONFLICT.value());
        response.setMessage(ex.getMessage());
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleTicketNotFound(
            TicketNotFoundException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage(ex.getMessage());
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(PaymentFailedException.class)
    public ResponseEntity<ResponseStructure<String>> handlePaymenetFailed() {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage("payment failed");
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(NoLockedSeatsFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleLockedSeats() {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage("No locked seats found ");
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseStructure<HashMap<String,String>> handleMethodArgumentNotvalidException(MethodArgumentNotValidException ex){
    	
    	ResponseStructure<HashMap<String,String>> rs = new ResponseStructure<HashMap<String,String>>();
    	rs.setStatuscode(HttpStatus.BAD_REQUEST.value());
    	rs.setMessage("DATA VALIDATION FALED, ERROR COUNT : "+ ex.getErrorCount());
    	
    	HashMap<String,String> map = new HashMap<String, String>();
    	List<ObjectError> objectErrors = ex.getAllErrors();
    	
    	for (ObjectError objectError : objectErrors) {
			FieldError fieldError = (FieldError) objectError;
			map.put(fieldError.getField(), objectError.getDefaultMessage());
		}
    	rs.setData(map);
    	return rs;
     }
    
//    theaters
    @ExceptionHandler(MovieNotExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleMovieNotExist(  MovieNotExistException ex){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage(ex.getMessage());
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
    
//    it handles the exception if data not present in theater sev
    
    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ResponseStructure<String>> handleDownstreamNotFound(
            HttpClientErrorException.NotFound ex) {

        ResponseStructure<String> rs = new ResponseStructure<>();

        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage(ex.getResponseBodyAs(ResponseStructure.class).getMessage());
        rs.setData("");

        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }
}
