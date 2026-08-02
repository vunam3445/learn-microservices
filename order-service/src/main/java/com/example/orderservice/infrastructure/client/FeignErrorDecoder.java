package com.example.orderservice.infrastructure.client;

import com.example.orderservice.domain.exception.InsufficientStockException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 400 || response.status() == 409) {
            return new InsufficientStockException("Sản phẩm hết hàng");
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
