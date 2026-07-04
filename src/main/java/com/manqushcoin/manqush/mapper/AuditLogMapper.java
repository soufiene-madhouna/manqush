package com.manqushcoin.manqush.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.manqushcoin.manqush.dto.request.AuditLogRequest;
import com.manqushcoin.manqush.entity.AuditLog;
import com.manqushcoin.manqush.entity.User;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

	@Mapping(target="id", ignore=true)
	@Mapping(target="timestamp", expression="java(new java.util.Date())")
    @Mapping(target = "user", source = "user")  // lie directement User passé en paramètre
	@Mapping(target = "complianceStatus", expression = "java(\"APPROVED\")")
	AuditLog toEntity(AuditLogRequest request, User user);
}