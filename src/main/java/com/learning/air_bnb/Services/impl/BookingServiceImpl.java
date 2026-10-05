package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Advice.Exceptions.ResourceNotFoundException;
import com.learning.air_bnb.Advice.Exceptions.UnAuthorizedException;
import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.BookingRequestDTO;
import com.learning.air_bnb.DTOs.GuestDTO;
import com.learning.air_bnb.Entities.*;
import com.learning.air_bnb.Entities.Enums.BookingStatus;
import com.learning.air_bnb.Entities.Enums.Role;
import com.learning.air_bnb.Repositories.*;
import com.learning.air_bnb.Services.BookingService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final GuestRepository guestRepository;

    @Override
    @Transactional
    public BookingDTO initialiseBooking(BookingRequestDTO bookingRequestDTO) {
        Hotel hotel=hotelRepository.findById(
                bookingRequestDTO.getHotelId())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Hotel with id "+bookingRequestDTO.getHotelId()+" not found"));

        Room room=roomRepository.findById(
                        bookingRequestDTO.getRoomId())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Room with id "+bookingRequestDTO.getRoomId()+" not found"));

        List<Inventory> availableInventories=inventoryRepository.findAndLockAvailableInventory(
                                                    bookingRequestDTO.getRoomId(),
                                                    bookingRequestDTO.getCheckInDate(),
                                                    bookingRequestDTO.getCheckOutDate(),
                                                    bookingRequestDTO.getRoomCount()
                                            );

        long dayCount= ChronoUnit.DAYS.between(bookingRequestDTO.getCheckInDate(), bookingRequestDTO.getCheckOutDate())+1;

        if(availableInventories.size()!=dayCount){
            throw new IllegalStateException("Room is not available anymore");
        }

        // TODO: update the bookedCount of inventories

        for(Inventory inventory:availableInventories){
            inventory.setReservedCount(inventory.getReservedCount()+bookingRequestDTO.getRoomCount());
        }

        inventoryRepository.saveAll(availableInventories);


        //TODO: create booking
        //TODO: replace this dummy user

        User user=getCurrentUser();


        //TODO: calculate dynamic pricing

        Booking booking=Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequestDTO.getCheckInDate())
                .checkOutDate(bookingRequestDTO.getCheckOutDate())
                .user(user)
                .roomCount(bookingRequestDTO.getRoomCount())
                .amount(BigDecimal.TEN)
                .build();

        booking=bookingRepository.save(booking);
        return modelMapper.map(booking,BookingDTO.class);
    }

    @Override
    public BookingDTO addGuests(List<GuestDTO> guests, Long bookingId) {

        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking with id "+bookingId+" not found")
        );

        User user=getCurrentUser();

        if(!user.equals(booking.getUser())){
            throw new UnAuthorizedException("Booking doesn't belong to this User with id: "+bookingId);
        }
        if(isBookingExpired(booking)){
            throw new IllegalStateException("Booking is expired");
        }
        if(booking.getBookingStatus()!=BookingStatus.RESERVED){
            throw new IllegalStateException("Booking status is not reserved, can't add guests");
        }

        for(GuestDTO guestDTO:guests){
            Guest guest=modelMapper.map(guestDTO,Guest.class);
            guest.setUser(user);
            guest=guestRepository.save(guest);
            booking.getGuests().add(guest);
        }

        booking.setBookingStatus(BookingStatus.GUEST_ADDED);
        booking=bookingRepository.save(booking);
        return modelMapper.map(booking,BookingDTO.class);
    }

    public boolean isBookingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }

    public User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}
