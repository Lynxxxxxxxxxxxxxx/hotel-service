package org.example.hotelservice.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.hotelservice.dto.*;
import org.example.hotelservice.entity.Address;
import org.example.hotelservice.entity.ArrivalTime;
import org.example.hotelservice.entity.Contacts;
import org.example.hotelservice.entity.Hotel;
import org.example.hotelservice.mapper.HotelMapper;
import org.example.hotelservice.repository.HotelRepository;
import org.example.hotelservice.service.impl.HotelServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private HotelServiceImpl hotelService;

    private Hotel testHotel;
    private HotelSummaryDto testSummaryDto;
    private HotelDetailDto testDetailDto;
    private CreateHotelRequest testCreateRequest;
    private CreateHotelResponse testCreateResponse;

    @BeforeEach
    void setUp() {
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Test Hotel");
        testHotel.setDescription("Test Description");
        testHotel.setBrand("Test Brand");

        Address address = new Address();
        address.setHouseNumber("1");
        address.setStreet("Test St");
        address.setCity("Test City");
        address.setCountry("Test Country");
        address.setPostCode("12345");
        testHotel.setAddress(address);

        Contacts contacts = new Contacts();
        contacts.setPhone("+1234567890");
        contacts.setEmail("test@test.com");
        testHotel.setContacts(contacts);

        ArrivalTime arrivalTime = new ArrivalTime();
        arrivalTime.setCheckIn(LocalTime.of(14,10));
        arrivalTime.setCheckOut(LocalTime.of(12,10));
        testHotel.setArrivalTime(arrivalTime);

        Set<String> amenities = new HashSet<>();
        amenities.add("Free WiFi");
        amenities.add("Parking");
        testHotel.setAmenities(amenities);

        testSummaryDto = new HotelSummaryDto(
                1L,
                "Test Hotel",
                "Test Description",
                "1 Test St, Test City, Test Country, 12345",
                "+1234567890"
        );

        AddressDto addressDto = new AddressDto(
                "1",
                "Test St",
                "Test City",
                "Test Country",
                "12345"
        );

        ContactsDto contactsDto = new ContactsDto(
                "+1234567890",
                "test@test.com"
        );

        ArrivalTimeDto arrivalTimeDto = new ArrivalTimeDto(
                LocalTime.of(14,10),
                LocalTime.of(12,10)
        );

        Set<String> amenitiesSet = new HashSet<>(Arrays.asList("Free WiFi", "Parking"));

        testDetailDto = new HotelDetailDto(
                1L,
                "Test Hotel",
                "Test Description",
                "Test Brand",
                addressDto,
                contactsDto,
                arrivalTimeDto,
                amenitiesSet
        );

        testCreateRequest = new CreateHotelRequest(
                "Test Hotel",
                "Test Description",
                "Test Brand",
                addressDto,
                contactsDto,
                arrivalTimeDto
        );

        testCreateResponse = new CreateHotelResponse(
                1L,
                "Test Hotel",
                "Test Description",
                "1 Test St, Test City, Test Country, 12345",
                "+1234567890"
        );
    }

    @Test
    void getAllHotels_ShouldReturnListOfHotels() {
        List<Hotel> hotels = Arrays.asList(testHotel);
        when(hotelRepository.findAll()).thenReturn(hotels);
        when(hotelMapper.toSummaryDto(any(Hotel.class))).thenReturn(testSummaryDto);
        List<HotelSummaryDto> result = hotelService.getAllHotels();
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).name()).isEqualTo("Test Hotel");
        assertThat(result.get(0).phone()).isEqualTo("+1234567890");
        verify(hotelRepository, times(1)).findAll();
        verify(hotelMapper, times(1)).toSummaryDto(any(Hotel.class));
    }

    @Test
    void getAllHotels_ShouldReturnEmptyList_WhenNoHotels() {
        when(hotelRepository.findAll()).thenReturn(Collections.emptyList());
        List<HotelSummaryDto> result = hotelService.getAllHotels();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(hotelRepository, times(1)).findAll();
        verify(hotelMapper, never()).toSummaryDto(any(Hotel.class));
    }

    @Test
    void getHotelById_ShouldReturnHotel_WhenIdExists() {
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(hotelMapper.toDetailDto(any(Hotel.class))).thenReturn(testDetailDto);
        HotelDetailDto result = hotelService.getHotelById(1L);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Test Hotel");
        assertThat(result.brand()).isEqualTo("Test Brand");
        assertThat(result.address().city()).isEqualTo("Test City");
        verify(hotelRepository, times(1)).findById(1L);
        verify(hotelMapper, times(1)).toDetailDto(any(Hotel.class));
    }

    @Test
    void getHotelById_ShouldThrowException_WhenIdIsNull() {
        assertThatThrownBy(() -> hotelService.getHotelById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("id can't be null");
        verify(hotelRepository, never()).findById(any());
    }

    @Test
    void getHotelById_ShouldThrowException_WhenIdNotFound() {
        when(hotelRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> hotelService.getHotelById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Hotel not found with id 999");
        verify(hotelRepository, times(1)).findById(999L);
        verify(hotelMapper, never()).toDetailDto(any());
    }

    @Test
    void searchHotels_ShouldReturnFilteredHotels() {
        List<Hotel> hotels = Arrays.asList(testHotel);
        when(hotelRepository.searchHotels("Test", null, null, null, null)).thenReturn(hotels);
        when(hotelMapper.toSummaryDto(any(Hotel.class))).thenReturn(testSummaryDto);
        List<HotelSummaryDto> result = hotelService.searchHotels("Test", null, null, null, null);
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Test Hotel");
        verify(hotelRepository, times(1)).searchHotels("Test", null, null, null, null);
    }

    @Test
    void searchHotels_ShouldReturnEmptyList_WhenNoMatches() {
        when(hotelRepository.searchHotels("Nonexistent", null, null, null, null))
                .thenReturn(Collections.emptyList());

        List<HotelSummaryDto> result = hotelService.searchHotels("Nonexistent", null, null, null, null);
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    void searchHotels_ShouldSearchByAllParameters() {
        List<Hotel> hotels = Arrays.asList(testHotel);
        when(hotelRepository.searchHotels("Test", "Test Brand", "Test City", "Test Country", "WiFi"))
                .thenReturn(hotels);
        when(hotelMapper.toSummaryDto(any(Hotel.class))).thenReturn(testSummaryDto);
        List<HotelSummaryDto> result = hotelService.searchHotels("Test", "Test Brand", "Test City", "Test Country", "WiFi");
        assertThat(result).isNotEmpty();
        verify(hotelRepository, times(1)).searchHotels("Test", "Test Brand", "Test City", "Test Country", "WiFi");
    }

    @Test
    void createHotel_ShouldCreateAndReturnHotel() {
        Hotel hotelToSave = new Hotel();
        when(hotelMapper.toEntity(testCreateRequest)).thenReturn(hotelToSave);
        when(hotelMapper.toAddressEntity(any(AddressDto.class))).thenReturn(new Address());
        when(hotelMapper.toContactsEntity(any(ContactsDto.class))).thenReturn(new Contacts());
        when(hotelMapper.toArrivalTimeEntity(any(ArrivalTimeDto.class))).thenReturn(new ArrivalTime());
        when(hotelRepository.save(any(Hotel.class))).thenReturn(testHotel);
        when(hotelMapper.toCreateResponse(any(Hotel.class))).thenReturn(testCreateResponse);
        CreateHotelResponse result = hotelService.createHotel(testCreateRequest);
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Test Hotel");
        assertThat(result.phone()).isEqualTo("+1234567890");
        verify(hotelRepository, times(1)).save(any(Hotel.class));
        verify(hotelMapper, times(1)).toEntity(testCreateRequest);
        verify(hotelMapper, times(1)).toAddressEntity(any(AddressDto.class));
        verify(hotelMapper, times(1)).toContactsEntity(any(ContactsDto.class));
        verify(hotelMapper, times(1)).toArrivalTimeEntity(any(ArrivalTimeDto.class));
    }

    @Test
    void addAmenities_ShouldAddAmenitiesToHotel() {
        List<String> newAmenities = Arrays.asList("Pool", "Spa");
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        hotelService.addAmenities(1L, newAmenities);
        assertThat(testHotel.getAmenities()).contains("Pool", "Spa");
        assertThat(testHotel.getAmenities()).hasSize(4);
        verify(hotelRepository, times(1)).findById(1L);
        verify(hotelRepository, times(1)).save(testHotel);
    }

    @Test
    void addAmenities_ShouldAddDuplicateAmenities_OnlyOnce() {
        List<String> newAmenities = Arrays.asList("Free WiFi", "Pool");
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        hotelService.addAmenities(1L, newAmenities);
        assertThat(testHotel.getAmenities()).contains("Free WiFi", "Pool");
        assertThat(testHotel.getAmenities()).hasSize(3);
        verify(hotelRepository, times(1)).save(testHotel);
    }

    @Test
    void addAmenities_ShouldThrowException_WhenIdIsNull() {
        List<String> amenities = Arrays.asList("Pool");
        assertThatThrownBy(() -> hotelService.addAmenities(null, amenities))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("id can't be null");

        verify(hotelRepository, never()).findById(any());
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void addAmenities_ShouldThrowException_WhenAmenitiesIsNull() {
        assertThatThrownBy(() -> hotelService.addAmenities(1L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amenities can't be null or empty");

        verify(hotelRepository, never()).findById(any());
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void addAmenities_ShouldThrowException_WhenAmenitiesIsEmpty() {
        assertThatThrownBy(() -> hotelService.addAmenities(1L, Collections.emptyList()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amenities can't be null or empty");

        verify(hotelRepository, never()).findById(any());
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void addAmenities_ShouldThrowException_WhenHotelNotFound() {
        List<String> amenities = Arrays.asList("Pool");
        when(hotelRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> hotelService.addAmenities(999L, amenities))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Hotel not found with id 999");
        verify(hotelRepository, times(1)).findById(999L);
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void getHistogram_ShouldReturnCityHistogram() {
        List<Object[]> results = Arrays.asList(
                new Object[]{"Minsk", 5L},
                new Object[]{"Moscow", 3L},
                new Object[]{"Warsaw", 2L}
        );
        when(hotelRepository.countByCity()).thenReturn(results);
        Map<String, Long> result = hotelService.getHistogram("city");
        assertThat(result).hasSize(3);
        assertThat(result.get("Minsk")).isEqualTo(5L);
        assertThat(result.get("Moscow")).isEqualTo(3L);
        assertThat(result.get("Warsaw")).isEqualTo(2L);

        verify(hotelRepository, times(1)).countByCity();
    }

    @Test
    void getHistogram_ShouldReturnBrandHistogram() {
        List<Object[]> results = Arrays.asList(
                new Object[]{"Hilton", 10L},
                new Object[]{"Marriott", 7L},
                new Object[]{"Radisson", 3L}
        );
        when(hotelRepository.countByBrand()).thenReturn(results);
        Map<String, Long> result = hotelService.getHistogram("brand");
        assertThat(result).hasSize(3);
        assertThat(result.get("Hilton")).isEqualTo(10L);
        assertThat(result.get("Marriott")).isEqualTo(7L);
        assertThat(result.get("Radisson")).isEqualTo(3L);

        verify(hotelRepository, times(1)).countByBrand();
    }

    @Test
    void getHistogram_ShouldReturnCountryHistogram() {
        List<Object[]> results = Arrays.asList(
                new Object[]{"Belarus", 5L},
                new Object[]{"Russia", 4L},
                new Object[]{"Poland", 2L}
        );
        when(hotelRepository.countByCountry()).thenReturn(results);
        Map<String, Long> result = hotelService.getHistogram("country");
        assertThat(result).hasSize(3);
        assertThat(result.get("Belarus")).isEqualTo(5L);
        assertThat(result.get("Russia")).isEqualTo(4L);
        assertThat(result.get("Poland")).isEqualTo(2L);
        verify(hotelRepository, times(1)).countByCountry();
    }

    @Test
    void getHistogram_ShouldReturnAmenitiesHistogram() {
        // given
        List<Object[]> results = Arrays.asList(
                new Object[]{"Free WiFi", 15L},
                new Object[]{"Parking", 10L},
                new Object[]{"Pool", 5L},
                new Object[]{"Spa", 3L}
        );
        when(hotelRepository.countByAmenities()).thenReturn(results);
        Map<String, Long> result = hotelService.getHistogram("amenities");
        assertThat(result).hasSize(4);
        assertThat(result.get("Free WiFi")).isEqualTo(15L);
        assertThat(result.get("Parking")).isEqualTo(10L);
        assertThat(result.get("Pool")).isEqualTo(5L);
        assertThat(result.get("Spa")).isEqualTo(3L);

        verify(hotelRepository, times(1)).countByAmenities();
    }

    @Test
    void getHistogram_ShouldThrowException_WhenParamIsNull() {
        assertThatThrownBy(() -> hotelService.getHistogram(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("param can't be null");
        verify(hotelRepository, never()).countByCity();
        verify(hotelRepository, never()).countByBrand();
        verify(hotelRepository, never()).countByCountry();
        verify(hotelRepository, never()).countByAmenities();
    }

    @Test
    void getHistogram_ShouldThrowException_WhenParamIsInvalid() {
        assertThatThrownBy(() -> hotelService.getHistogram("invalid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid parameter: invalid");

        verify(hotelRepository, never()).countByCity();
        verify(hotelRepository, never()).countByBrand();
        verify(hotelRepository, never()).countByCountry();
        verify(hotelRepository, never()).countByAmenities();
    }

    @Test
    void getHistogram_ShouldThrowException_WhenParamIsEmpty() {
        assertThatThrownBy(() -> hotelService.getHistogram(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid parameter: ");
        verify(hotelRepository, never()).countByCity();
    }

    @Test
    void getHistogram_ShouldHandleEmptyResults() {
        when(hotelRepository.countByCity()).thenReturn(Collections.emptyList());
        Map<String, Long> result = hotelService.getHistogram("city");
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(hotelRepository, times(1)).countByCity();
    }

    @Test
    void getHistogram_ShouldHandleCaseInsensitiveParam() {
        List<Object[]> results = new ArrayList<>();
        results.add(new Object[]{"Free WiFi", 15L});
        results.add(new Object[]{"Parking", 10L});
        results.add(new Object[]{"Pool", 5L});
        when(hotelRepository.countByAmenities()).thenReturn(results);
        Map<String, Long> result = hotelService.getHistogram("amenities");
        assertThat(result).hasSize(3);
        assertThat(result.get("Free WiFi")).isEqualTo(15L);
        assertThat(result.get("Parking")).isEqualTo(10L);
        assertThat(result.get("Pool")).isEqualTo(5L);

        verify(hotelRepository, times(1)).countByAmenities();
    }
}