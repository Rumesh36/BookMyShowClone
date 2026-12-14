package com.alpha.theaterService.exception;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.theaterService.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(TheaterAlreadyExistWithContactException.class)
	public ResponseEntity<ResponseStructure<String>> handleTheaterAlreadyExistWithContactException(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.CONFLICT.value());
		rs.setMessage("Theater is Already Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.CONFLICT);
	}
	@ExceptionHandler(TheaterNotExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleTheaterNotExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("Theater is not  Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
//	movies
	
	@ExceptionHandler(MovieAlreadyExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleMovieAlreadyExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.CONFLICT.value());
		rs.setMessage("Movie already  Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(MovieNotExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleMovieNotExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("Movie is not  Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(ShowAlreadyExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleShowAlreadyExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.CONFLICT.value());
		rs.setMessage("Show already  Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(ShowNotExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleShowNotExist(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("show is not  Exist...");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(SeatNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleSeatNotFpun(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("seat is not found");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(SeatNotAvailableException.class)
	public ResponseEntity<ResponseStructure<String>> handleSeatNotAvailable(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("seat is not available");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	
	@ExceptionHandler(FailedToaddMediaException.class)
	public ResponseEntity<ResponseStructure<String>> handleMediaException(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.BAD_REQUEST.value());
		rs.setMessage("failed to add media");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.BAD_REQUEST);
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
	
//	image compression
	 @ExceptionHandler(ImageCompressionException.class)
	    public ResponseEntity<Map<String, String>> handleImageCompressionException(
	            ImageCompressionException ex) {

	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(Map.of("error", ex.getMessage()));
	    }
	 
	 @ExceptionHandler(SupabaseStorageException.class)
	    public ResponseEntity<Map<String, String>> handleStorageException(
	            SupabaseStorageException ex) {

	        return ResponseEntity
	                .status(HttpStatus.BAD_GATEWAY)
	                .body(Map.of(
	                        "error", "Storage Service Error",
	                        "message", "Unable to upload image. Please try again later."
	                ));
	    }

}
