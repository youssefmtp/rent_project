package com.bfb.rental.infrastructures.bdd.clients.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "clients", uniqueConstraints =
        @UniqueConstraint(columnNames = {"name", "first_name", "date_of_birth"}))
@Getter @Setter @NoArgsConstructor
public class ClientEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column(nullable = false, unique = true)
    private String licenseNumber;
    @Column(nullable = false)
    private String adresse;
}
