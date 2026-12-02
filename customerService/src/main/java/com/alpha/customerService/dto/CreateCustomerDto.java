package com.alpha.customerService.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class CreateCustomerDto {

	
    private String name;

    @Min(value = 1000000000L,message = "Phone no must be of 10 digits ")
    @Max(value = 9999999999L ,message = "Phone no must be of 10 digits ")
    private Long phone;
    
    @Email(message = "@gmail.com is missing")
    private String mail;
    
    @Min(value = 10,message = "Age must be greater or equal to 10 ")
    @Max(value = 70,message = "Age must be less or equal to 70 ")
    private int age;
    private String gender;

    public CreateCustomerDto() {
        super();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}