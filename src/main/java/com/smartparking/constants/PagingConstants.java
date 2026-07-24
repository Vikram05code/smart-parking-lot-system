package com.smartparking.constants;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PagingConstants {

    private PagingConstants() {
    }

    public static final Pageable FIRST_RESULT =
            PageRequest.of(0, 1);
}