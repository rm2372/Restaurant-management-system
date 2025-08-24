package com.epam.edai.run8.team14.controller;

import com.epam.edai.run8.team14.dto.Location.LocationDTO;
import com.epam.edai.run8.team14.dto.Location.PageFeedbackDTO;
import com.epam.edai.run8.team14.dto.Location.SpecialDishDTO;
import com.epam.edai.run8.team14.dto.Location.ShortLocationResponse;
import com.epam.edai.run8.team14.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(
        origins = "*",
        allowedHeaders = {
                "Content-Type",
                "X-Amz-Date",
                "Authorization",
                "X-Api-Key",
                "X-Amz-Security-Token"
        },
        methods = {
                RequestMethod.GET,
                RequestMethod.PUT,
                RequestMethod.POST,
                RequestMethod.DELETE,
                RequestMethod.OPTIONS
        }
)
@RequestMapping("/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    /**
     * GET API to fetch all tables for a given location ID.
     *
     * @param id The location ID.
     * @return List of table IDs for the location.
     */
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<String>> getTablesByLocationId(@PathVariable String id) {
        List<String> tables = locationService.getTablesByLocationId(id);

        // If no tables are found, return 204 No Content
        if (tables.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(tables);
    }

   // @PreAuthorize("hasAuthority('Customer')")
    @GetMapping("/select-options")
    public ResponseEntity<List<ShortLocationResponse>> getShortLocations() {
        try {
            // Fetch short locations
            List<ShortLocationResponse> locationResponses = locationService.getShortLocations();

            // Return 200 OK with locations in the response body
            return ResponseEntity.ok(locationResponses);

        } catch (IllegalArgumentException ex) {
            // Handle domain-specific validation failures
            return ResponseEntity.badRequest().body(null); // HTTP 400 Bad Request

        } catch (Exception ex) {
            // Handle general exceptions (e.g., database not found, null pointer)
            return ResponseEntity.internalServerError().build(); // HTTP 500 Internal Server Error
        }
    }



    @GetMapping

    public ResponseEntity<List<LocationDTO>> getAll() {


        List<LocationDTO> list = locationService.getAllLocations();

        if (list.isEmpty()) {

            return ResponseEntity.noContent().build();

        }

        return ResponseEntity.ok(list);

    }

    @GetMapping("/{id}/speciality-dishes")

    public ResponseEntity<?> getSpecialityDishes(@PathVariable String id) {

        try {

            List<SpecialDishDTO> list = locationService.getSpecialityDishes(id);

            if (list.isEmpty()) {

                return ResponseEntity.noContent().build();

            }

            return ResponseEntity.ok(list);

        } catch (ResponseStatusException ex) {

            // This is thrown by your service when loc == null

            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {

                return ResponseEntity

                        .status(HttpStatus.NOT_FOUND)

                        .body(Map.of("message", "Location doesn't exist with id: " + id));

            }

            // Let other statuses bubble up (or handle similarly)

            throw ex;

        }

    }

    @GetMapping("/{id}/feedbacks")
    public ResponseEntity<?> getFeedbacks(
            @PathVariable String id,
            @RequestParam String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "rating,asc") String sort
    ) {
        try {
            // Validate 'type' for allowed values
            List<String> validTypes = List.of("service", "cuisine");
            if (!validTypes.contains(type.toLowerCase())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid type. Allowed values: service, cuisine");
            }

            PageFeedbackDTO resp = locationService.getPagedFeedbacks(id, page, size, type, sort);

            if (resp.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(resp);
        } catch (ResponseStatusException ex) {
            return ResponseEntity
                    .status(ex.getStatusCode())
                    .body(Map.of("message", ex.getReason()));
        }
    }


}