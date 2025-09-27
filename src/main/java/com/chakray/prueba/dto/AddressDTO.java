package com.chakray.prueba.dto;

public class AddressDTO {

    private Long id;              
    private String name;          
    private String street;        
    private String city;          
    private String state;         
    private String postalCode;    
    private String country;       
    private String countryCode;   
    private Long userId;          

    public AddressDTO() {}

    public AddressDTO(Long id, String name, String street, String city, String state,
                      String postalCode, String country, String countryCode, Long userId) {
        this.id = id;
        this.name = name;
        this.street = street;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.countryCode = countryCode;
        this.userId = userId;
    }

    // Getters y Setters para poder acceder y modificar los campos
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

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
