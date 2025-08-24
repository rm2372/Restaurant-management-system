package com.epam.edai.run8.team14.dto.Location;


import lombok.AllArgsConstructor;

import lombok.Data;

@Data

@AllArgsConstructor

public class SortDTO {

    private String nullHandling;

    private boolean ignoreCase;

    private String property;

    private boolean ascending;

    private String direction;

}

