package com.epam.edai.run8.team14.service;


import com.epam.edai.run8.team14.dto.Location.*;
import com.epam.edai.run8.team14.dto.Location.ShortLocationResponse;
import com.epam.edai.run8.team14.model.Feedback;
import com.epam.edai.run8.team14.model.Location;
import com.epam.edai.run8.team14.repository.DishRepository;
import com.epam.edai.run8.team14.repository.FeedbackRepository;
import com.epam.edai.run8.team14.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;
    private final DishRepository dishRepository;
    private final FeedbackRepository feedbackRepository;

    /**
     * Fetches all table IDs for a specified location by its ID.
     *
     * @param locationId The ID of the location.
     * @return List of table IDs for the location.
     */
    public List<String> getTablesByLocationId(String locationId) {
        // Fetch location by ID from the repository
        Location location = locationRepository.findById(locationId);

        // If the location doesn't exist, return an empty list
        if (location == null) {
            return List.of();
        }

        // Return the list of tables
        return location.getTables();
    }

    public List<ShortLocationResponse> getShortLocations() {

        return locationRepository.findAll().stream()

                .map(ShortLocationResponse::toShortLocationResponse)  // This is a transformation method in `ShortLocationResponse`

                .collect(Collectors.toList());

    }

    /**

     * Saves a `Location` entity to the DynamoDB table.

     *

     * @param location Location entity to save

     */

    public void saveLocation(Location location) {

        locationRepository.save(location);

    }

    /**

     * Retrieves a `Location` entity by its ID.

     *

     * @param id ID of the location to retrieve

     * @return Optional containing the `Location` entity, or `empty` if not found

     */

    public Optional<Location> findLocationById(String id) {

        return Optional.ofNullable(locationRepository.findById(id));

    }

    /**

     * Deletes a `Location` entity by its ID.

     *

     * @param id ID of the location to delete

     */

    public void deleteLocationById(String id) {

        locationRepository.deleteById(id);

    }

    /**

     * Checks if a `Location` exists by its ID.

     *

     * @param id ID of the location

     * @return `true` if the location exists, otherwise `false`

     */

    public boolean locationExistsById(String id) {

        return locationRepository.existsById(id);

    }




    public List<LocationDTO> getAllLocations() {

        return locationRepository.findAll().stream()

                .map(LocationDTO::new)

                .collect(Collectors.toList());

    }

    public List<SpecialDishDTO> getSpecialityDishes(String locationId) {

        Location loc = locationRepository.findById(locationId);

        if (loc == null) {

            throw new ResponseStatusException(NOT_FOUND,

                    "Location not found with id: " + locationId);

        }

        return loc.getSpecialDishes().stream()

                .map(dishId -> {

                    var dish = dishRepository.getDish(dishId);

                    if (dish == null) {

                        // skip missing ones, or you could throw

                        return null;

                    }

                    return new SpecialDishDTO(

                            dish.getName(),

                            dish.getPrice(),

                            dish.getWeight(),

                            dish.getImageUrl()

                    );

                })

                .filter(dto -> dto != null)

                .collect(Collectors.toList());

    }

    public PageFeedbackDTO getPagedFeedbacks(String locationId,

                                             int page, int size,

                                             String type, String sortCriteria) {

        // 1) Validate existence

        Location loc = locationRepository.findById(locationId);

        if (loc == null) {

            throw new ResponseStatusException(NOT_FOUND,

                    "Location doesn't exist with id: " + locationId);

        }

        // 2) Fetch & filter by type

        List<Feedback> all = feedbackRepository.findByLocationId(locationId).stream()

                .filter(fb -> fb.getType().equalsIgnoreCase(type))

                .collect(Collectors.toList());

        // 3) Sort

        String[] parts = sortCriteria.split(",");

        boolean asc = parts[1].equalsIgnoreCase("asc");

        if (parts[0].equalsIgnoreCase("rating")) {

            all.sort(Comparator.comparingDouble(Feedback::getRate));

            if (!asc) Collections.reverse(all);

        } else if (parts[0].equalsIgnoreCase("date")) {

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

            all.sort((a,b) -> {

                LocalDateTime d1 = LocalDateTime.parse(a.getDate(), fmt);

                LocalDateTime d2 = LocalDateTime.parse(b.getDate(), fmt);

                return asc ? d1.compareTo(d2) : d2.compareTo(d1);

            });

        }

        // 4) Page

        int totalElements = all.size();

        int totalPages = (int) Math.ceil(totalElements / (double) size);

        int from = page * size;

        if (from >= totalElements) {

            return new PageFeedbackDTO(

                    page, size, true, 0, totalPages,

                    new PageableDTO(true, page, from, size, false, buildSortDTO(parts)),

                    buildSortDTO(parts),

                    true, Collections.emptyList(),

                    totalElements, true

            );

        }

        int to = Math.min(from + size, totalElements);

        List<Feedback> paged = all.subList(from, to);

        // 5) Map to DTO

        List<FeedbackDTO> content = paged.stream()

                .map(f -> new FeedbackDTO(

                        f.getId(),

                        String.valueOf(f.getRate()),

                        f.getComment(),

                        f.getUserName(),

                        f.getUserAvatarUrl(),

                        f.getDate(),

                        f.getType(),

                        f.getLocationId()

                ))

                .collect(Collectors.toList());

        // 6) Build and return

        return new PageFeedbackDTO(

                page, size, page >= totalPages - 1, content.size(), totalPages,

                new PageableDTO(true, page, from, size, false, buildSortDTO(parts)),

                buildSortDTO(parts),

                page == 0, content,

                totalElements, content.isEmpty()

        );

    }

    private List<SortDTO> buildSortDTO(String[] parts) {

        return List.of(new SortDTO(

                "NONE", true, parts[0], parts[1].equalsIgnoreCase("asc"), parts[1]

        ));

    }


}

