package models;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private int id;

    @NotNull
    @Size(min = 2)
    private String orderNumber;
    private String bookId;
    private String customerId;

    @Valid
    private List<OrderRow> orderRows;
}
