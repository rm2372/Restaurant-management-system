package com.epam.edai.run8.team14.dto.Location;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PageableDTO {
    private boolean paged;
    private int pageNumber;
    private long offset;
    private int pageSize;
    private boolean unpaged;
    private List<SortDTO> sort;
}