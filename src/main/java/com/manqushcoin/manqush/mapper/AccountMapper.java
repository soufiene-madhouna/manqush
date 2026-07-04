package com.manqushcoin.manqush.mapper;

import com.manqushcoin.manqush.dto.response.AccountResponse;
import com.manqushcoin.manqush.entity.Account;

import java.util.List;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AccountMapper {

	 @Mapping(target = "userId", source = "user.id")
	    @Mapping(target = "username", source = "user.username")
	    @Mapping(target = "createdAt", source = "createdAt")
	    @Mapping(target = "balance", source = "balance")
	    @Mapping(target = "frozenAmount", source = "frozenAmount")
	    @Mapping(target = "lastTransaction", source = "lastTransaction")
	    @Mapping(target = "number", source = "number")
	    AccountResponse toResponse(Account account);

	    // ✅ Convertit une liste d'entités → liste de DTOs
	    List<AccountResponse> toResponseList(List<Account> accounts);
}