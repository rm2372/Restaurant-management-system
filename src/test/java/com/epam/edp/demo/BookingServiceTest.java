package com.epam.edp.demo;



import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;
import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;
import com.epam.edai.run8.team14.exception.CustomExceptions.ResourceNotFoundException;

import com.epam.edai.run8.team14.exception.CustomExceptions.SlotAlreadyReservedException;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.model.Waiter;

import com.epam.edai.run8.team14.repository.LocationRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.repository.ResTableRepository;


import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;
import com.epam.edai.run8.team14.service.booking.BookingService;
import com.epam.edai.run8.team14.utils.TimeSlotUtil;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.MockedStatic;

import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;

import java.util.ArrayList;

import java.util.Arrays;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyString;

import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class BookingServiceTest {

    @Mock

    private ReservationRepository reservationRepository;

    @Mock

    private LocationRepository locationRepository;

    @Mock

    private ResTableRepository resTableRepository;

    @Mock

    private WaiterServiceForEdit waiterServiceForEdit;

    @InjectMocks

    private BookingService bookingService;

    private BookingServiceRequest validRequest;

    private Waiter mockWaiter;

    private String testUserEmail;

    private LocalTime currentTime;

    @BeforeEach

    public void setup() {

        // Setup test data

        testUserEmail = "test@example.com";

        currentTime = LocalTime.of(12, 0); // 12:00 PM

        validRequest = new BookingServiceRequest();

        validRequest.setLocationId("loc123");

        validRequest.setTableNumber("table1");

        validRequest.setGuestsNumber("4");

        validRequest.setDate("2023-10-15");

        validRequest.setTimeFrom("10:00");

        validRequest.setTimeTo("12:00");  // This should cover slots 1 and 2

        validRequest.setPreOrder(Arrays.asList("Item1", "Item2"));

        mockWaiter = new Waiter();

        mockWaiter.setEmailId("waiter@example.com");

        mockWaiter.setReservationIds(new ArrayList<>());

    }

    @Test

    public void testCreateBookingByCustomer_Success() {

        // Arrange

        try (MockedStatic<TimeSlotUtil> mockedTimeSlotUtil = mockStatic(TimeSlotUtil.class)) {

            // Mock static methods

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForStartTime("10:00")).thenReturn("slot1");

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForEndTime("12:00")).thenReturn("slot2");

            mockedTimeSlotUtil.when(TimeSlotUtil::getISTTime).thenReturn(currentTime);

            // Mock waiter service

            when(waiterServiceForEdit.findLeastBusyWaiter(anyString(), anyString(), anyString()))

                    .thenReturn(mockWaiter);

            doNothing().when(waiterServiceForEdit).updateWaiterReservations(any(Waiter.class), anyString());

            // Mock repository responses

            when(reservationRepository.findById(anyString())).thenReturn(null);

            // Act

            List<BookingServiceResponse> responses = bookingService.createBookingByCustomer(validRequest, testUserEmail);

            // Assert

            assertEquals(2, responses.size());  // Should create two reservations for slot1 and slot2

            // Verify repository interactions

            ArgumentCaptor<Reservation> reservationCaptor = ArgumentCaptor.forClass(Reservation.class);

            verify(reservationRepository, times(2)).save(reservationCaptor.capture());

            List<Reservation> savedReservations = reservationCaptor.getAllValues();

            assertEquals(2, savedReservations.size());

            // Check first reservation

            Reservation firstReservation = savedReservations.get(0);

            assertEquals("2023-10-15loc123table1slot1", firstReservation.getId());

            assertEquals(testUserEmail, firstReservation.getUserId());

            assertEquals("Reserved", firstReservation.getStatus());

            assertEquals("slot1", firstReservation.getTimeSlot());

            assertEquals(mockWaiter.getEmailId(), firstReservation.getWaiterId());

            assertEquals(4, firstReservation.getNoOfGuests());

            assertEquals(2, firstReservation.getPreOrder().size());

            // Check second reservation

            Reservation secondReservation = savedReservations.get(1);

            assertEquals("2023-10-15loc123table1slot2", secondReservation.getId());

            assertEquals("slot2", secondReservation.getTimeSlot());

            // Verify waiter update interactions

            verify(waiterServiceForEdit, times(2)).updateWaiterReservations(eq(mockWaiter), anyString());

        }

    }

    @Test

    public void testCreateBookingByCustomer_WithEmptyPreOrderList() {

        // Arrange

        validRequest.setPreOrder(null); // Set preOrder to null

        try (MockedStatic<TimeSlotUtil> mockedTimeSlotUtil = mockStatic(TimeSlotUtil.class)) {

            // Mock static methods

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForStartTime("10:00")).thenReturn("slot1");

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForEndTime("12:00")).thenReturn("slot2");

            mockedTimeSlotUtil.when(TimeSlotUtil::getISTTime).thenReturn(currentTime);

            // Mock waiter service

            when(waiterServiceForEdit.findLeastBusyWaiter(anyString(), anyString(), anyString()))

                    .thenReturn(mockWaiter);

            doNothing().when(waiterServiceForEdit).updateWaiterReservations(any(Waiter.class), anyString());

            // Mock repository responses

            when(reservationRepository.findById(anyString())).thenReturn(null);

            // Act

            List<BookingServiceResponse> responses = bookingService.createBookingByCustomer(validRequest, testUserEmail);

            // Assert

            assertEquals(2, responses.size());

            // Verify reservation saved with empty preOrder list

            ArgumentCaptor<Reservation> reservationCaptor = ArgumentCaptor.forClass(Reservation.class);

            verify(reservationRepository, times(2)).save(reservationCaptor.capture());

            List<Reservation> savedReservations = reservationCaptor.getAllValues();

            assertTrue(savedReservations.get(0).getPreOrder().isEmpty());

        }

    }



    @Test

    public void testCreateBookingByCustomer_NoWaiterAvailable() {

        // Arrange

        try (MockedStatic<TimeSlotUtil> mockedTimeSlotUtil = mockStatic(TimeSlotUtil.class)) {

            // Mock static methods

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForStartTime("10:00")).thenReturn("slot1");

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForEndTime("12:00")).thenReturn("slot2");

            // No need to mock getISTTime() as we don't reach that code path

            // Mock waiter service to return null (no waiters available)

            when(waiterServiceForEdit.findLeastBusyWaiter(anyString(), anyString(), anyString()))

                    .thenReturn(null);

            // Act & Assert

            ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->

                    bookingService.createBookingByCustomer(validRequest, testUserEmail)

            );

            assertTrue(exception.getMessage().contains("No waiter available"));

            // Verify no reservations were saved

            verify(reservationRepository, never()).save(any(Reservation.class));

        }

    }




    @Test

    public void testCreateBookingByCustomer_PreOrderWithNullAndEmptyItems() {

        // Arrange

        // Set preOrder with mix of valid, null, and empty items

        validRequest.setPreOrder(Arrays.asList("Item1", null, "", "  ", "Item2"));

        try (MockedStatic<TimeSlotUtil> mockedTimeSlotUtil = mockStatic(TimeSlotUtil.class)) {

            // Mock static methods

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForStartTime("10:00")).thenReturn("slot1");

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForEndTime("12:00")).thenReturn("slot2");

            mockedTimeSlotUtil.when(TimeSlotUtil::getISTTime).thenReturn(currentTime);

            // Mock waiter service

            when(waiterServiceForEdit.findLeastBusyWaiter(anyString(), anyString(), anyString()))

                    .thenReturn(mockWaiter);

            doNothing().when(waiterServiceForEdit).updateWaiterReservations(any(Waiter.class), anyString());

            // Mock repository responses

            when(reservationRepository.findById(anyString())).thenReturn(null);

            // Act

            List<BookingServiceResponse> responses = bookingService.createBookingByCustomer(validRequest, testUserEmail);

            // Assert

            assertEquals(2, responses.size());

            // Verify clean preOrder list (only valid items)

            ArgumentCaptor<Reservation> reservationCaptor = ArgumentCaptor.forClass(Reservation.class);

            verify(reservationRepository, times(2)).save(reservationCaptor.capture());

            List<Reservation> savedReservations = reservationCaptor.getAllValues();

            assertEquals(2, savedReservations.get(0).getPreOrder().size());

            assertEquals("Item1", savedReservations.get(0).getPreOrder().get(0));

            assertEquals("Item2", savedReservations.get(0).getPreOrder().get(1));

        }

    }

    @Test

    public void testCreateBookingByCustomer_MultipleSlots() {

        // Arrange

        // Modify request to span 3 slots

        validRequest.setTimeFrom("10:00");  // slot1

        validRequest.setTimeTo("14:00");    // slot3

        try (MockedStatic<TimeSlotUtil> mockedTimeSlotUtil = mockStatic(TimeSlotUtil.class)) {

            // Mock static methods

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForStartTime("10:00")).thenReturn("slot1");

            mockedTimeSlotUtil.when(() -> TimeSlotUtil.getSlotForEndTime("14:00")).thenReturn("slot3");

            mockedTimeSlotUtil.when(TimeSlotUtil::getISTTime).thenReturn(currentTime);

            // Mock waiter service

            when(waiterServiceForEdit.findLeastBusyWaiter(anyString(), anyString(), anyString()))

                    .thenReturn(mockWaiter);

            doNothing().when(waiterServiceForEdit).updateWaiterReservations(any(Waiter.class), anyString());

            // Mock repository responses

            when(reservationRepository.findById(anyString())).thenReturn(null);

            // Act

            List<BookingServiceResponse> responses = bookingService.createBookingByCustomer(validRequest, testUserEmail);

            // Assert

            assertEquals(3, responses.size());  // Should create three reservations for slots 1, 2, and 3

            // Verify repository interactions

            verify(reservationRepository, times(3)).save(any(Reservation.class));

            // Verify waiter update interactions

            verify(waiterServiceForEdit, times(3)).updateWaiterReservations(eq(mockWaiter), anyString());

        }

    }

}


