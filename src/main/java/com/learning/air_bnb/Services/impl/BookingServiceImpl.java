package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Advice.Exceptions.ResourceNotFoundException;
import com.learning.air_bnb.Advice.Exceptions.UnAuthorizedException;
import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.BookingRequestDTO;
import com.learning.air_bnb.DTOs.GuestDTO;
import com.learning.air_bnb.DTOs.HotelReportDTO;
import com.learning.air_bnb.Entities.*;
import com.learning.air_bnb.Entities.Enums.BookingStatus;
import com.learning.air_bnb.Entities.Enums.Role;
import com.learning.air_bnb.Repositories.*;
import com.learning.air_bnb.Services.BookingService;
import com.learning.air_bnb.Services.CheckoutService;
import com.learning.air_bnb.Services.CurrentUserService;
import com.learning.air_bnb.Strategy.PricingService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final GuestRepository guestRepository;
    private final CurrentUserService currentUserService;
    private final CheckoutService checkoutService;
    private final PricingService pricingService;

    @Value("${frontend.url}")
    private  String frontendUrl;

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

        inventoryRepository.initBooking(room.getRoomId(), bookingRequestDTO.getCheckInDate(), bookingRequestDTO.getCheckOutDate(), bookingRequestDTO.getRoomCount());

        User user= currentUserService.getCurrentUser();

        BigDecimal oneRoomPrice=pricingService.calculateTotalPrice(availableInventories,bookingRequestDTO.getRoomCount());
        BigDecimal totalPrice=oneRoomPrice.multiply(BigDecimal.valueOf(bookingRequestDTO.getRoomCount()));
        Booking booking=Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequestDTO.getCheckInDate())
                .checkOutDate(bookingRequestDTO.getCheckOutDate())
                .user(user)
                .roomCount(bookingRequestDTO.getRoomCount())
                .amount(totalPrice)
                .build();

        booking=bookingRepository.save(booking);
        return modelMapper.map(booking,BookingDTO.class);
    }


    @Override
    @Transactional
    public BookingDTO addGuests(List<GuestDTO> guests, Long bookingId) {

        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking with id "+bookingId+" not found")
        );

        User user= currentUserService.getCurrentUser();

        if (!Objects.equals(
                booking.getUser().getUserId(),
                user.getUserId())) {

            throw new UnAuthorizedException(
                    "Booking doesn't belong to this User"
            );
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


    @Override
    @Transactional
    public String initiatePayment(Long bookingId) {
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking with id "+bookingId+" not found")
        );

        User user= currentUserService.getCurrentUser();

        if (!Objects.equals(
                booking.getUser().getUserId(),
                user.getUserId())) {

            throw new UnAuthorizedException(
                    "Booking doesn't belong to this User"
            );
        }
        if(isBookingExpired(booking)){
            throw new IllegalStateException("Booking is expired");
        }

        String sessionURl=checkoutService.getChekOutSession(booking,frontendUrl+"/payments/success",frontendUrl+"/payments/failure");
        booking.setBookingStatus(BookingStatus.PAYMENT_PENDING);
        bookingRepository.save(booking);
        return sessionURl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {

        if ("checkout.session.completed".equals(event.getType())) {

            Session     session = (Session) event
                    .getDataObjectDeserializer()
                    .getObject()
                    .orElse(null);

            if (session == null) {
                return;
            }

            if (!"paid".equals(session.getPaymentStatus())) {
                return;
            }

            String sessionId = session.getId();

            Booking booking = bookingRepository
                    .findByPaymentSessionId(sessionId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Booking not found for SessionID: " + sessionId
                            ));

            booking.setBookingStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            inventoryRepository.findAndLockReservedInventory(
                    booking.getRoom().getRoomId(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomCount()
            );

            inventoryRepository.confirmBooking(
                    booking.getRoom().getRoomId(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomCount()
            );
        }
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking with id "+bookingId+" not found")
        );

        User user= currentUserService.getCurrentUser();

        if (!Objects.equals(
                booking.getUser().getUserId(),
                user.getUserId())) {

            throw new UnAuthorizedException(
                    "Booking doesn't belong to this User"
            );
        }
        if(booking.getBookingStatus()!=BookingStatus.CONFIRMED){
            throw new IllegalStateException("Booking with booking ID: "+bookingId+" is not confirmed yet..!");
        }

        //booking.setBookingStatus(BookingStatus.CANCELLED);
       // bookingRepository.save(booking);

        inventoryRepository.findAndLockReservedInventory(
                booking.getRoom().getRoomId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount()
        );

        inventoryRepository.cancelBooking(
                booking.getRoom().getRoomId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount()
        );

        //handle refund
        try {
            Session session = Session.retrieve(
                    booking.getPaymentSessionId()
            );

            String paymentIntentId = session.getPaymentIntent();

            if (paymentIntentId == null) {
                throw new IllegalStateException("PaymentIntent not found");
            }

            RefundCreateParams refundParams =
                    RefundCreateParams.builder()
                            .setPaymentIntent(paymentIntentId)
                            .setReason(
                                    RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER
                            )
                            .build();

            Refund refund = Refund.create(refundParams);



            // Update booking only after Stripe accepts the refund request.
            booking.setBookingStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);

        } catch (StripeException e) {
            throw new RuntimeException("Refund processing failed", e);
        }


    }

    @Override
    public String getBookingStatus(Long bookingId) {
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking with id "+bookingId+" not found")
        );

        User user= currentUserService.getCurrentUser();

        if (!Objects.equals(
                booking.getUser().getUserId(),
                user.getUserId())) {

            throw new UnAuthorizedException(
                    "Booking doesn't belong to this User"
            );
        }

        return booking.getBookingStatus().name();
    }

    @Override
    public List<BookingDTO> getAllBookingsByHotelId(long id) {
        User  user=currentUserService.getCurrentUser();
        Hotel hotel=hotelRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Hotel Not Found with id: "+id));

        if(!hotel.getOwner().equals(user)){
            throw new AccessDeniedException("Current user is not owner of Hotel");
        }

        List<Booking> bookings=bookingRepository.findByHotel(hotel);

        return bookings.stream()
                .map(booking->
                        modelMapper.map(booking,BookingDTO.class))
                .toList();
    }


    @Override
    public HotelReportDTO getHotelReport(long id, LocalDate startDate, LocalDate endDate) {

        User  user=currentUserService.getCurrentUser();
        Hotel hotel=hotelRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Hotel Not Found with id: "+id));

        if(!hotel.getOwner().equals(user)){
            throw new AccessDeniedException("Current user is not owner of Hotel");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings=bookingRepository.findByHotelAndCreatedAtBetween(hotel,startDateTime,endDateTime);

        Long totalConfirmedBooking=bookings
                .stream()
                .filter(booking->booking.getBookingStatus()==BookingStatus.CONFIRMED)
                .count();

        BigDecimal totalRevenueOfConfirmedBookings=bookings
                .stream()
                .filter(booking->booking.getBookingStatus()==BookingStatus.CONFIRMED)
                .map(Booking::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgRevenue= totalConfirmedBooking==0?BigDecimal.ZERO:totalRevenueOfConfirmedBookings.divide(BigDecimal.valueOf(totalConfirmedBooking), 2, BigDecimal.ROUND_HALF_UP);


        return new HotelReportDTO(totalConfirmedBooking,totalRevenueOfConfirmedBookings,avgRevenue);
    }


    @Override
    public List<BookingDTO> getMyBookings() {
        User user=currentUserService.getCurrentUser();

        List<Booking> bookings=bookingRepository.findByUser(user);

        return bookings
                .stream()
                .map((element) -> modelMapper.map(element, BookingDTO.class)).toList();

    }

    public boolean isBookingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }


}
