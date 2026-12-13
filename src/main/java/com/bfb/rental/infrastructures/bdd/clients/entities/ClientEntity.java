package com.bfb.rental.infrastructures.bdd.clients.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "clients", uniqueConstraints =
        @UniqueConstraint(columnNames = {"last_name", "first_name", "birth_date"}))
@Getter @Setter @NoArgsConstructor
public class ClientEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false, unique = true)
    private String licenseNumber;
    @Column(nullable = false)
    private String adress;
}
