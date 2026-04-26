
package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChangePasswordDto {

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
}