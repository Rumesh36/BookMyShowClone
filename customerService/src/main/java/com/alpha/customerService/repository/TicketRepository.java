package com.alpha.customerService.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alpha.customerService.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket,Integer>{

	List<Ticket> findByCustomerId(long custId);

	List<Ticket> findByCustomerIdAndDateGreaterThanEqual(long customerId, LocalDate now);

}
