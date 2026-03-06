package com.papertrade.dto;
import com.papertrade.domain.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data public class OrderRequest {
    @NotBlank  private
