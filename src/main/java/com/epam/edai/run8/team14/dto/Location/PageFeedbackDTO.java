package com.epam.edai.run8.team14.dto.Location;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;

import lombok.Data;

import java.util.List;

@Data

@AllArgsConstructor

@JsonPropertyOrder({

        "number",

        "size",

        "last",

        "numberOfElements",

        "totalPages",

        "pageable",

        "sort",

        "first",

        "content",

        "totalElements",

        "empty"

})

public class PageFeedbackDTO {

    private int number;

    private int size;

    private boolean last;

    private int numberOfElements;

    private int totalPages;

    private PageableDTO pageable;

    private List<SortDTO> sort;

    private boolean first;

    private List<FeedbackDTO> content;

    private long totalElements;

    private boolean empty;

}


