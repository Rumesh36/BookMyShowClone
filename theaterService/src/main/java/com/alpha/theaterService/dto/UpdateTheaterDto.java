package com.alpha.theaterService.dto;
import com.alpha.theaterService.entity.Adress;

public class UpdateTheaterDto {

    private String name;
    private String description;
    private String city;
    private Long contactNum;
    private String mailid;
    private Integer totalscreens;
    private String status;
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