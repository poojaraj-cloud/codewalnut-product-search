package com.codewalnut.product_search.dto;

public record ApiErrorResponse(int status, String error, String message) {
}
