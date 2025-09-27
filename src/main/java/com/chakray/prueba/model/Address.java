package com.chakray.prueba.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "ADDRESSES")
@SequenceGenerator(name = "addr_seq", sequenceName = "ADDRESS_SEQ", allocationSize = 1)
public class Address implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "addr_seq")
    private Long id;

    @NotBlank(message = "El nombre de la dirección es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "La calle es obligatoria")
    @Size(max = 200, message = "La calle no puede superar 200 caracteres")
    @Column(name = "STREET", nullable = false, length = 200)
    private String street;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100, message = "La ciudad no puede superar 100 caracteres")
    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 100, message = "El estado no puede superar 100 caracteres")
    @Column(name = "STATE", nullable = false, length = 100)
    private String state;

    @NotBlank(message = "El código postal es obligatorio")
    @Size(max = 20, message = "El código postal no puede superar 20 caracteres")
    @Column(name = "POSTAL_CODE", nullable = false, length = 20)
    private String postalCode;

    @NotBlank(message = "El país es obligatorio")
    @Size(max = 100, message = "El país no puede superar 100 caracteres")
    @Column(name = "COUNTRY", nullable = false, length = 100)
    private String country;

    @NotBlank(message = "El código de país es obligatorio")
    @Size(max = 10, message = "El código de país no puede superar 10 caracteres")
    @Column(name = "COUNTRY_CODE", nullable = false, length = 10)
    private String countryCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    public Address() {}

    public Address(String name, String street, String city, String state, String postalCode, String country, String countryCode, User user) {
        this.name = name;
        this.street = street;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.countryCode = countryCode;
        setUser(user);
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }

    public User getUser() { return user; }
    public void setUser(User user) {
        if (this.user != null && this.user != user) {
            this.user.getAddresses().remove(this);
        }
        this.user = user;
        if (user != null && !user.getAddresses().contains(this)) {
            user.getAddresses().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address)) return false;
        Address address = (Address) o;
        return id != null && id.equals(address.getId());
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Address{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", street='" + street + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", country='" + country + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", userId=" + (user != null ? user.getId() : null) +
                '}';
    }
}
