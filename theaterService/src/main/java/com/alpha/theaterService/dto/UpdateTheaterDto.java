package com.alpha.theaterService.dto;
import org.hibernate.validator.constraints.Length;

import com.alpha.theaterService.entity.Adress;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class UpdateTheaterDto {

	@Length(min=2,max=30,message = "Name length must be between 2 and 30")
    private String name;
	
    private String description;
    
    @Length(min=2,max=30,message = "length of city must be betwwen 2 and 30")
    private String city;
    
    @Min(value = 1000000000L,message = "phone must contain 10 digits")
	@Max(value = 9999999999L,message = "phone must contain 10 digits")
    private Long contactNum;
    
	@Email(message = "enter valid email")
    private String mailid;
    
    @Positive(message = "Total screens must be greater than zero")
    private Integer totalscreens;
    
    @Pattern(regexp = "ACTIVE|INACTIVE", message = "Status must be ACTIVE or INACTIVE")
    private String status;
    
    @Valid
    private Adress address;

    public UpdateTheaterDto() {
        super();
    }

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Long getContactNum() {
		return contactNum;
	}

	public void setContactNum(Long contactNum) {
		this.contactNum = contactNum;
	}

	public String getMailid() {
		return mailid;
	}

	public void setMailid(String mailid) {
		this.mailid = mailid;
	}

	public Integer getTotalscreens() {
		return totalscreens;
	}

	public void setTotalscreens(Integer totalscreens) {
		this.totalscreens = totalscreens;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Adress getAddress() {
		return address;
	}

	public void setAddress(Adress address) {
		this.address = address;
	}

    }