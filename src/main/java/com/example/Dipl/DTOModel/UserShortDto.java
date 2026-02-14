package com.example.Dipl.DTOModel;
// UserShortDto.java
import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor
public class UserShortDto {
    private Integer id;
    private String name;
    private String surname;
    private String email;
    private Integer age;
    private String phone;
}
