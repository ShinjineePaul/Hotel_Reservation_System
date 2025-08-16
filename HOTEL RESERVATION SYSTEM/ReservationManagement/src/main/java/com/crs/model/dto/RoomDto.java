package com.crs.model.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto {

    private Integer roomId;
    private String roomType;
    private BigDecimal pricePerNight;
    private String status;
    private Integer hotelId;
    private String roomImgUrl;
} 
