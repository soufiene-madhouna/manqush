package com.manqushcoin.manqush.mapper;



import com.manqushcoin.manqush.dto.request.UserRequest;
import com.manqushcoin.manqush.dto.response.UserResponse;
import com.manqushcoin.manqush.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
	  // map UserRequest → UserModel
    @Mapping(target = "id",  ignore = true)
    @Mapping(target = "kycStatus",  ignore = true)
    @Mapping(target = "password", source = "password")
    @Mapping(target = "active", expression = "java(true)")
    @Mapping(target = "createdAt", expression = "java(new java.util.Date())")
    User toUserModel(UserRequest request);

    // map UserModel → UserRequest
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "active", source = "active")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "kycStatus", source = "kycStatus")
    UserResponse toUserRequest(User userModel);
}