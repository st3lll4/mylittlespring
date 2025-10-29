package models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRow {
    private int id;
    private int orderId;
    private String itemName;

    @NotNull
    @Min(1)
    private int quantity;
    @NotNull
    @Min(1)
    private double price;
}
