package com.example.Dipl.DTOModel;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class PsyDocUploadDto {
    @NotNull(message = "Выберите тип документа")
    private Integer docTypeId;

    @NotNull(message = "Прикрепите файл")
    private MultipartFile file;

    // getters/setters
    public Integer getDocTypeId() { return docTypeId; }
    public void setDocTypeId(Integer docTypeId) { this.docTypeId = docTypeId; }

    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
}
