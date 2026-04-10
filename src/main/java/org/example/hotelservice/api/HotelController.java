package org.example.hotelservice.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hotelservice.dto.CreateHotelRequest;
import org.example.hotelservice.dto.CreateHotelResponse;
import org.example.hotelservice.dto.HotelDetailDto;
import org.example.hotelservice.dto.HotelSummaryDto;
import org.example.hotelservice.service.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping
@Tag(name = "Hotel Management", description = "Endpoints for managing hotels")
public class HotelController {
    private final HotelService hotelService;

    @GetMapping("/hotels")
    @Operation(summary = "Get all hotels", description = "Returns list of all hotels with summary" +
            "in formation")
    public List<HotelSummaryDto> getAllHotels() {
        return hotelService.getAllHotels();
    }

    @GetMapping("/hotels/{id}")
    @Operation(summary = "Get hotel by ID", description = "Returns detailed information about a specific hotel")
    public HotelDetailDto getHotelById(@PathVariable Long id) {
        return hotelService.getHotelById(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels", description = "Search hotels by name, brand, city, country or amenities")
    public List<HotelSummaryDto> searchHotels(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String amenities) {
        return hotelService.searchHotels(name, brand, city, country, amenities);
    }

    @PostMapping("/hotels")
    @Operation(summary = "Create new hotel", description = "Create a new hotel")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateHotelResponse createHotel(@RequestBody @Valid CreateHotelRequest createHotelRequest) {
        return hotelService.createHotel(createHotelRequest);
    }

    @PostMapping("/hotels/{id}/amenities")
    @Operation(summary = "Add amenities to hotel", description = "Adds a list of amenities to a specific hotel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addAmenitiesToHotel(@PathVariable Long id, @RequestBody List<String> amenities) {
        hotelService.addAmenities(id, amenities);
    }

    @GetMapping("/histogram/{param}")
    @Operation(summary = "Get histogram", description = "Returns count of hotels grouped by specified parameter" +
            "(brand, city, country, amenities")
    public Map<String, Long> getHistogram(@PathVariable String param) {
        return hotelService.getHistogram(param);
    }
}