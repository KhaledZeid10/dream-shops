package com.dailycodework.dreamshops.dto;

import com.dailycodework.dreamshops.entity.Product;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class CartItemDto {
    private Long itemId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private ProductDto product;
}