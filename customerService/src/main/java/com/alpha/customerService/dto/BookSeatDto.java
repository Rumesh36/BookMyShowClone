package com.alpha.customerService.dto;

import java.util.List;

import org.hibernate.validator.constraints.Length;

public class BookSeatDto {

	private long customerid;
    private long showid;
    
    @Length(min = 2 , max = 3 , message = "enter the valid seats number ")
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
