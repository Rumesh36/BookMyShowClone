package com.alpha.customerService.dto;

import java.util.List;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class BookSeatDto {

    @NotNull(message ="customer id required")	
    @Positive(message = "Customer ID must be positive")
	private long customerid;
    @NotNull(message ="show id required")	
    @Positive(message = "show ID must be positive")
    private long showid;
    
    @NotEmpty(message = "Select at least one seat")
    private List<String>seat;
    
	public long getCustomerid() {
		return customerid;
	}
	public void setCustomerid(long customerid) {
		this.customerid = customerid;
	}
	public long getShowid() {
		return showid;
	}
	public void setShowid(long showid) {
		this.showid = showid;
	}
	public List<String> getSeat() {
		return seat;
	}
	public void setSeat(List<String> seat) {
		this.seat = seat;
	}
    
    
}
