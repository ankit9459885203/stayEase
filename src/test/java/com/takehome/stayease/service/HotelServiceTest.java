package com.takehome.stayease.service;

import com.takehome.stayease.dto.HotelRequestDto;
import com.takehome.stayease.entity.Hotel;
import com.takehome.stayease.entity.User;
import com.takehome.stayease.repository.HotelRepository;
import com.takehome.stayease.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class HotelServiceTest {

    private HotelRepository hotelRepo;
    private UserRepository userRepo;
    private HotelService hotelService;

    @BeforeEach
    void setUp() {
        hotelRepo = mock(HotelRepository.class);
        userRepo = mock(UserRepository.class);
        hotelService = new HotelService(hotelRepo, userRepo);
    }

    @Test
    void testCreateHotelWithManager() {
        HotelRequestDto dto = new HotelRequestDto();
        dto.setName("Test Hotel");
        dto.setLocation("City A");
        dto.setDescription("Nice place");
        dto.setTotalRooms(10);
        dto.setAvailableRooms(10);
        dto.setManagerId(100L);

        User manager = new User();
        manager.setId(100L);

        when(userRepo.findById(100L)).thenReturn(Optional.of(manager));
        when(hotelRepo.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Hotel result = hotelService.createHotel(dto);

        assertEquals("Test Hotel", result.getName());
        assertEquals(10, result.getAvailableRooms());
        assertEquals(manager, result.getManager());
    }
}
