package com.restaurent.advice;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.restaurent.dto.CustomErrorResponse;
import com.restaurent.dto.GlobalErrorCode;
import com.restaurent.exception.OrderNotFoundException;

@RestControllerAdvice
public class RestaurantServiceGlobalExceptionHandler {
	
	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<?> handleOrderNotFound(OrderNotFoundException ex){
		CustomErrorResponse errorResponse= CustomErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .errorCode(GlobalErrorCode.ERROR_ORDER_NOT_FOUND)
                .errorMessage(ex.getMessage())
                .build();
		
		return ResponseEntity.internalServerError().body(errorResponse);
	}

}
