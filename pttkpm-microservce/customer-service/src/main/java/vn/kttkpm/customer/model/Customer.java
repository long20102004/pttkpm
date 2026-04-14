package vn.kttkpm.customer.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class Customer {
    public enum Role {USER, ADMIN}

    private int id;
    private String fullName;
    private String phone;
    private Role role = Role.USER;
    private Instant createdAt;

    public Customer(int id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }
}

