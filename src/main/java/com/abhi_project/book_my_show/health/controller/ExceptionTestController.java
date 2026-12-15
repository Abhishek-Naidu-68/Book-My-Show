
package com.abhi_project.book_my_show.health.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/test/exceptions")
public class ExceptionTestController {

    @GetMapping("/not-found")
    public void testNotFound() {
        throw new ResourceNotFoundException(
                "Movie not found with id: 101");
    }

    @GetMapping("/conflict")
    public void testConflict() {
        throw new ResourceConflictException(
                "Seat A10 is already booked");
    }

    @GetMapping("/internal-error")
    public void testInternalError() {
        throw new RuntimeException(
                "Simulated internal server error");
    }
}
