package com.epam.edp.demo;


//import com.epam.edai.run8.team14.dto.ReservationHistoryResponse;
import com.epam.edai.run8.team14.dto.Booking.ReservationHistoryResponse;
import com.epam.edai.run8.team14.model.Location;
import com.epam.edai.run8.team14.model.Reservation;
import com.epam.edai.run8.team14.model.Waiter;
import com.epam.edai.run8.team14.repository.LocationRepository;
import com.epam.edai.run8.team14.repository.ReservationRepository;
import com.epam.edai.run8.team14.repository.WaiterRepository;
import com.epam.edai.run8.team14.service.ReservationService;
//import com.epam.edai.run8.team14.service.WaiterServiceForEdit;
import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private WaiterRepository waiterRepository;

    @Mock
    private WaiterServiceForEdit waiterServiceForEdit;

    @InjectMocks
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize Mocks
    }

    @Test
    void testGetReservationsByUserId_WhenReservationsExist() {
        // Arrange
        String userId = "test@example.com";

        // Mock reservations
        List<Reservation> mockReservations = new ArrayList<>();
        mockReservations.add(Reservation.builder()
                .id("1")
                .userId(userId)
                .status("Reserved")
                .locationAddress("Loc1")
                .tableId("Table1")
                .date("2023-10-01")
                .timeSlot("slot1")
                .preOrder(Arrays.asList("Item1", "Item2"))
                .noOfGuests(2)
                .build());

        // Mock location and waiter
        Location mockLocation = new Location();
        mockLocation.setId("Loc1");
        mockLocation.setAddress("123 Main Street");
        mockLocation.setTables(Arrays.asList("Table1", "Table2"));

        Waiter mockWaiter = Waiter.builder()
                .emailId("waiter1@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        // Mock repository interactions
        when(locationRepository.findById("Loc1")).thenReturn(mockLocation);
        when(waiterRepository.findById(anyString())).thenReturn(Optional.of(mockWaiter));
        when(reservationRepository.findAll()).thenReturn(mockReservations);

        // Act
        List<ReservationHistoryResponse> response = reservationService.getReservationsByUserId(userId);

        // Assert
        assertNotNull(response); // Response should not be null
        assertEquals(1, response.size()); // Check response size
        assertEquals("123 Main Street", response.get(0).getLocationAddress()); // Validate location address
        assertEquals("Reserved", response.get(0).getStatus());
        verify(reservationRepository, times(1)).findAll(); // Verify repository call
        verify(locationRepository, times(1)).findById("Loc1");
    }

    @Test
    void testCancelReservation_Success() {
        // Arrange
        String reservationId = "1";
        String userId = "test@example.com";

        Reservation mockReservation = Reservation.builder()
                .id(reservationId)
                .userId(userId)
                .status("Reserved")
                .locationAddress("Loc1")
                .tableId("Table1")
                .date("2023-10-01")
                .timeSlot("slot1")
                .preOrder(Arrays.asList("Item1"))
                .noOfGuests(2)
                .build();

        when(reservationRepository.findById(reservationId)).thenReturn(mockReservation);

        // Act
        boolean result = reservationService.cancelReservation(reservationId, userId);

        // Assert
        assertTrue(result); // Ensure result is true
        assertEquals("Cancelled", mockReservation.getStatus()); // Validate new status
        verify(reservationRepository, times(1)).save(mockReservation); // Ensure save call
    }
}

