package org.example.hotelservice.service;

import org.example.hotelservice.dto.CreateHotelRequest;
import org.example.hotelservice.dto.CreateHotelResponse;
import org.example.hotelservice.dto.HotelDetailDto;
import org.example.hotelservice.dto.HotelSummaryDto;

import java.util.List;
import java.util.Map;

public interface HotelService {
    List<HotelSummaryDto> getAllHotels();
    HotelDetailDto getHotelById(Long id);
    List<HotelSummaryDto> searchHotels(String name, String brand, String city, String country, String amenity);
    CreateHotelResponse createHotel(CreateHotelRequest request);
    void addAmenities(Long id, List<String> amenities);
    Map<String, Long> getHistogram(String param);
}
