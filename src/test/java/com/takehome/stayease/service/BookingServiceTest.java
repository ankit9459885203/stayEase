
package com.takehome.stayease.service;

import com.takehome.stayease.dto.BookingRequestDto;
import com.takehome.stayease.dto.BookingResponseDto;
import com.takehome.stayease.entity.*;
import com.takehome.stayease.repository.BookingRepository;
import com.takehome.stayease.repository.HotelRepository;
import com.takehome.stayease.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookingServiceTest {

    private BookingRepository bookingRepo;
    private HotelRepository hotelRepo;
    private UserRepository userRepo;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingRepo = mock(BookingRepository.class);
        hotelRepo = mock(HotelRepository.class);
        userRepo = mock(UserRepository.class);
        bookingService = new BookingService(bookingRepo, hotelRepo, userRepo);
    }

    @Test
    void testCreateBookingSuccessfully() {
        Hotel hotel = new Hotel();
        hotel.setId(1L);
        hotel.setName("Test Hotel");
        hotel.setAvailableRooms(5);

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        BookingRequestDto dto = new BookingRequestDto();
        dto.setCheckInDate("2025-08-10");
        dto.setCheckOutDate("2025-08-12");

        when(hotelRepo.findById(1L)).thenReturn(Optional.of(hotel));
        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(bookingRepo.save(Mockito.any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponseDto response = bookingService.createBooking(1L, dto, "test@example.com");

        assertEquals("Test Hotel", response.getHotelName());
        assertEquals("2025-08-10", response.getCheckInDate());
        verify(hotelRepo).save(hotel);
        verify(bookingRepo).save(any());
    }
}
