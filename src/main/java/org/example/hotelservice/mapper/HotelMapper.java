package org.example.hotelservice.mapper;

import org.example.hotelservice.dto.*;
import org.example.hotelservice.entity.Address;
import org.example.hotelservice.entity.ArrivalTime;
import org.example.hotelservice.entity.Contacts;
import org.example.hotelservice.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HotelMapper {

    @Mapping(target = "address", expression = "java(formatAddress(hotel.getAddress()))")
    @Mapping(target = "phone", source = "contacts.phone")
    HotelSummaryDto toSummaryDto(Hotel hotel);

    @Mapping(target = "address", source = "address")
    @Mapping(target = "contacts", source = "contacts")
    @Mapping(target = "arrivalTime", source = "arrivalTime")
    HotelDetailDto toDetailDto(Hotel hotel);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "amenities", ignore = true)
    Hotel toEntity(CreateHotelRequest request);

    @Mapping(target = "address", expression = "java(formatAddressForResponse(hotel.getAddress()))")
    @Mapping(target = "phone", source = "contacts.phone")
    CreateHotelResponse toCreateResponse(Hotel hotel);

    Address toAddressEntity(AddressDto addressDTO);
    Contacts toContactsEntity(ContactsDto contactsDTO);
    ArrivalTime toArrivalTimeEntity(ArrivalTimeDto arrivalTimeDTO);

    default String formatAddress(Address address) {
        if (address == null) return null;
        return String.format("%s %s, %s, %s, %s",
                address.getHouseNumber(),
                address.getStreet(),
                address.getCity(),
                address.getCountry(),
                address.getPostCode()
        );
    }

    default String formatAddressForResponse(Address address) {
        return formatAddress(address);
    }
}
