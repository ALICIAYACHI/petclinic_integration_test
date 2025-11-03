package com.tecsup.petclinic.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * DTO para la entidad Pet.
 * Compatible con Lombok y Jackson.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetDTO {

    private Integer id;

    private String name;

    private int typeId;

    private int ownerId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date birthDate;
}
