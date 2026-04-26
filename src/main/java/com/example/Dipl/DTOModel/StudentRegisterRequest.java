package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StudentRegisterRequest {

    @NotBlank
    @Size(max = 30)
    private String usersName;

    @NotBlank
    @Size(max = 30)
    private String usersSurname;

    @Size(max = 40)
    private String usersMidlename;

    @NotNull
    @Min(12) @Max(120)
    private Integer usersAge;

    @NotBlank
    @Size(max = 20)
    @Pattern(
            regexp = "^[+]?\\d[\\d\\s()\\-]{9,}$",
            message = "Некорректный телефон"
    )
    private String usersPhone;

    @NotBlank
    @Email
    @Size(max = 50)
    private String email;

    @NotBlank
    @Size(min = 6, max = 72)
    private String password;

    @NotBlank
    @Size(min = 6, max = 72)
    private String passwordRepeat;

    @AssertTrue(message = "Необходимо согласиться с политикой конфиденциальности")
    private boolean privacyAccepted;
}
