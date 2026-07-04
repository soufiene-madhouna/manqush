package com.manqushcoin.manqush.mapper;

import com.manqushcoin.manqush.dto.request.ReserveRequest;
import com.manqushcoin.manqush.entity.Reserve;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ReserveMapper {

    ReserveMapper INSTANCE = Mappers.getMapper(ReserveMapper.class);

    // DTO -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lastUpdated", expression = "java(new java.util.Date())")
    Reserve toEntity(ReserveRequest request);

    // Entity -> DTO
    ReserveRequest toResponse(Reserve reserve);
}
