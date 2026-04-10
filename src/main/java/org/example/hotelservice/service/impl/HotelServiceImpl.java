package org.example.hotelservice.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelservice.dto.CreateHotelRequest;
import org.example.hotelservice.dto.CreateHotelResponse;
import org.example.hotelservice.dto.HotelDetailDto;
import org.example.hotelservice.dto.HotelSummaryDto;
import org.example.hotelservice.entity.Hotel;
import org.example.hotelservice.mapper.HotelMapper;
import org.example.hotelservice.repository.HotelRepository;
import org.example.hotelservice.service.HotelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> getAllHotels() {
        log.info("process getting all hotels begin");
        List<HotelSummaryDto> list = hotelRepository.findAll().stream()
                .map(hotelMapper::toSummaryDto)
                .toList();
        log.info("process getting all hotels end");
        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDetailDto getHotelById(Long id) {
        log.info("process getting hotel by id begin");
        if (id == null) {
            throw new IllegalArgumentException("id can't be null");
        }
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Hotel not found with id " + id));
        log.info("process getting hotel by id end");
        return hotelMapper.toDetailDto(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> searchHotels(String name, String brand, String city, String country, String amenity) {
        log.info("process searching hotels begin");
        List<HotelSummaryDto> list = hotelRepository.searchHotels(name, brand, city, country, amenity)
                .stream()
                .map(hotelMapper::toSummaryDto)
                .toList();
        log.info("process searching hotels end");
        return list;
    }

    @Override
    @Transactional
    public CreateHotelResponse createHotel(CreateHotelRequest request) {
        log.info("process creating hotel begin");
        Hotel hotel = hotelMapper.toEntity(request);
        hotel.setAddress(hotelMapper.toAddressEntity(request.address()));
        hotel.setContacts(hotelMapper.toContactsEntity(request.contacts()));
        hotel.setArrivalTime(hotelMapper.toArrivalTimeEntity(request.arrivalTime()));
        Hotel savedHotel = hotelRepository.save(hotel);
        log.info("process creating hotel end");
        return hotelMapper.toCreateResponse(savedHotel);
    }

    @Override
    @Transactional
    public void addAmenities(Long id, List<String> amenities) {
        log.info("process adding amenities begin");
        if (id == null) {
            throw new IllegalArgumentException("id can't be null");
        }
        if (amenities == null || amenities.isEmpty()) {
            throw new IllegalArgumentException("Amenities can't be null or empty");
        }
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id " + id));
        hotel.getAmenities().addAll(amenities);
        hotelRepository.save(hotel);
        log.info("process adding amenities end");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {
        log.info("process getting histogram begin");
        if (param == null) {
            throw new IllegalArgumentException("param can't be null");
        }
        List<Object[]> results;
        switch (param.toLowerCase()) {
            case "city":
                results = hotelRepository.countByCity();
                break;
            case "country":
                results = hotelRepository.countByCountry();
                break;
            case "brand":
                results = hotelRepository.countByBrand();
                break;
            case "amenities":
                results = hotelRepository.countByAmenities();
                break;
            default:
                throw new IllegalArgumentException("Invalid parameter: " + param);
        }
        return results.stream()
                .collect(Collectors.toMap(
                        k -> k[0].toString(),
                        v -> (Long) v[1],
                        (v1, v2) -> v1
                ));
    }
}
