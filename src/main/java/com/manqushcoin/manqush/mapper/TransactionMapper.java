package com.manqushcoin.manqush.mapper;
import com.manqushcoin.manqush.dto.request.TransactionRequest;
import com.manqushcoin.manqush.dto.response.TransactionResponse;
import com.manqushcoin.manqush.entity.Transaction;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

	@Mapping(target = "fromAccountId", source = "fromAccount.id")
    @Mapping(target = "toAccountId", source = "toAccount.id")
    TransactionResponse toResponse(Transaction transaction);

    // ✅ Liste d'entités → Liste de DTOs
    List<TransactionResponse> toResponseList(List<Transaction> transactions);

    // DTO → Entity (partielle, car les comptes seront liés manuellement dans le service)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fromAccount", ignore = true)
    @Mapping(target = "toAccount", ignore = true)
    @Mapping(target = "status", expression = "java(com.manqushcoin.manqush.entity.EtatTransaction.PENDING)")
    @Mapping(target = "createdAt", expression = "java(new java.util.Date())")
    @Mapping(target = "transactionHash", expression = "java(java.util.UUID.randomUUID().toString())")
    Transaction toEntity(TransactionRequest request);
}