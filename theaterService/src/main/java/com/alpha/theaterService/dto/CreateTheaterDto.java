
package com.alpha.theaterService.dto;

import org.hibernate.validator.constraints.Length;

import com.alpha.theaterService.entity.Adress;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateTheaterDto {

	@Length(min=2,max=30 , message = "Theater name must be between 2 and 30")
    private String name;
	
	@NotBlank(message = "description is required")
    private String description;
	
	@Length(min=2,max=30,message = "length of city must be betwwen 2 and 30")
    private String city;

	@Min(value = 1000000000L,message = "phone must contain 10 digits")
	@Max(value = 9999999999L,message = "phone must contain 10 digits")
    private long contactNum;
	
	@NotBlank(message = "mail is required")
	@Email(message = "enter valid email")
    private String mailid;
	
	@NotNull(message = "must have at least one screen")
	@Positive(message = "screen no must be positive")
    private Integer totalscreens;
	
	@NotNull(message = "address is required")
    private Adress address;

    public CreateTheaterDto() {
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

    public long getContactNum() {
        return contactNum;
    }

    public void setContactNum(long contactNum) {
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

    public Adress getAddress() {
        return address;
    }

    public void setAddress(Adress address) {
        this.address = address;
    }


}
